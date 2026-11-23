package com.tecknobit.lsync.e2e

import com.tecknobit.kmprefs.KMPrefs
import com.tecknobit.lsycn.LSyncConfig
import com.tecknobit.lsync.constants.DELETE_STALE_FILES_KEY
import com.tecknobit.lsync.constants.OVERWRITE_FILES_KEY
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.prefs.Preferences
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

/** External fixture storage. UI actions and picker selection remain owned by Parikshan. */
internal interface SyncMatrixDevice : AutoCloseable {
    fun selectPreferences(overwrite: Boolean, deleteStale: Boolean)
    fun selectedFolder(hostFolder: File): File
    fun selectedPath(folder: File): String = folder.path
    fun completeStaging(hostFolder: File, selectedFolder: File) = Unit
    fun refreshFolder(folder: File) = Unit
    fun setModifiedTime(folder: File, path: String, time: Long) {
        val file = folder.resolve(path)
        check(file.setLastModified(time) && file.lastModified() == time)
    }
    fun database(): File
    fun <T> withDatabase(write: Boolean = false, block: (File) -> T): T = block(database())
}

internal fun matrixDevice(): SyncMatrixDevice {
    check(LSyncConfig.LOCAL_STORAGE_PATH.startsWith("lsync-matrix-")) {
        "Use an isolated -PlocalStoragePath=lsync-matrix-<run>"
    }
    return when (val target = System.getProperty("parikshan.target")) {
        "desktop" -> DesktopMatrixDevice()
        "ios" -> IosMatrixDevice()
        "android" -> AndroidMatrixDevice()
        "wasm", "web" -> error("Web matrix fixture adapter is not ready: browser filesystem staging and preference setup require driver support")
        else -> error("Unsupported matrix target: $target")
    }
}

private class DesktopMatrixDevice : SyncMatrixDevice {
    private val preferences = KMPrefs(LSyncConfig.LOCAL_STORAGE_PATH)
    private val previousOverwrite = preferences.retrieve<Boolean>(OVERWRITE_FILES_KEY)
    private val previousDelete = preferences.retrieve<Boolean>(DELETE_STALE_FILES_KEY)

    override fun selectPreferences(overwrite: Boolean, deleteStale: Boolean) {
        preferences.store(OVERWRITE_FILES_KEY, overwrite)
        preferences.store(DELETE_STALE_FILES_KEY, deleteStale)
        flush()
    }

    override fun selectedFolder(hostFolder: File) = hostFolder
    override fun database() = File("lsync.db")
    override fun close() {
        preferences.store(OVERWRITE_FILES_KEY, previousOverwrite)
        preferences.store(DELETE_STALE_FILES_KEY, previousDelete)
        flush()
    }
    private fun flush() = Preferences.userRoot().node(LSyncConfig.LOCAL_STORAGE_PATH).flush()
}

private class IosMatrixDevice : SyncMatrixDevice {
    private val udid = requireNotNull(System.getProperty("parikshan.ios.udid"))
    private val bundleId = requireNotNull(System.getProperty("parikshan.ios.bundleId"))
    private val container = File(command("xcrun", "simctl", "get_app_container", udid, bundleId, "data").second.trim())
    private val domain = container.resolve("Library/Preferences/${LSyncConfig.LOCAL_STORAGE_PATH}").path
    private val appDomain = container.resolve("Library/Preferences/$bundleId").path
    private val previousLanguages = command("/usr/bin/plutil", "-extract", "AppleLanguages", "json", "-o", "-", "$appDomain.plist", allowFailure = true)
        .let { (exit, value) -> if (exit == 0) Json.parseToJsonElement(value).jsonArray.map { it.jsonPrimitive.content } else null }
    private val previous = listOf(OVERWRITE_FILES_KEY, DELETE_STALE_FILES_KEY).associateWith { key ->
        val (exit, value) = defaults("read", domain, key, allowFailure = true)
        if (exit == 0) value.trim() else null
    }
    private val stagedFolders = mutableSetOf<File>()

    override fun selectPreferences(overwrite: Boolean, deleteStale: Boolean) {
        defaults("write", appDomain, "AppleLanguages", "-array", "en")
        defaults("write", domain, OVERWRITE_FILES_KEY, "-string", overwrite.toString())
        defaults("write", domain, DELETE_STALE_FILES_KEY, "-string", deleteStale.toString())
        check(defaults("read", domain, OVERWRITE_FILES_KEY).second.trim() == overwrite.toString())
        check(defaults("read", domain, DELETE_STALE_FILES_KEY).second.trim() == deleteStale.toString())
    }

    override fun selectedFolder(hostFolder: File): File = container.resolve("Documents/${hostFolder.name}")
        .canonicalFile.also { stagedFolders.add(it) }

    override fun database(): File = container.resolve("Library").walkTopDown()
        .filter { it.isFile && it.name == "lsync.db" }.toList().single()

    override fun close() {
        try {
            previous.forEach { (key, value) ->
                if (value == null) defaults("delete", domain, key, allowFailure = true)
                else defaults("write", domain, key, "-string", value)
            }
            if (previousLanguages == null) defaults("delete", appDomain, "AppleLanguages", allowFailure = true)
            else defaults("write", appDomain, "AppleLanguages", "-array", *previousLanguages.toTypedArray())
        } finally {
            stagedFolders.forEach { check(it.deleteRecursively()) }
        }
    }

    private fun defaults(vararg args: String, allowFailure: Boolean = false) =
        command("xcrun", "simctl", "spawn", udid, "defaults", *args, allowFailure = allowFailure)
}

private fun command(vararg args: String, allowFailure: Boolean = false): Pair<Int, String> {
    val output = File.createTempFile("lsync-matrix-command-", ".log")
    try {
        val process = ProcessBuilder(*args).redirectErrorStream(true).redirectOutput(output).start()
        try {
            check(process.waitFor(30, TimeUnit.SECONDS)) { "Fixture command timed out: ${args.take(3)}" }
            val text = output.readText()
            check(allowFailure || process.exitValue() == 0) { "Fixture command failed: ${args.take(3)}: $text" }
            return process.exitValue() to text
        } finally {
            if (process.isAlive) process.destroyForcibly()
        }
    } finally {
        output.delete()
    }
}
