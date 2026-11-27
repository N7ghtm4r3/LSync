package com.tecknobit.lsync.e2e

import com.tecknobit.lsycn.LSyncConfig
import com.tecknobit.lsync.constants.DELETE_STALE_FILES_KEY
import com.tecknobit.lsync.constants.OVERWRITE_FILES_KEY
import io.github.aryapreetam.parikshan.protocol.Command
import io.github.aryapreetam.parikshan.protocol.ProtocolJson
import io.github.aryapreetam.parikshan.protocol.Response
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.sql.DriverManager
import java.util.concurrent.TimeUnit
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

/** Prepares selected SAF folders before sync; changes preferences/database only while the app is stopped. */
internal class AndroidMatrixDevice : SyncMatrixDevice {
    private val serial = requireNotNull(System.getProperty("parikshan.android.serial"))
    private val appId = "com.tecknobit.lsync"
    private val root = Files.createTempDirectory("lsync-matrix-android-").toFile()
    private val folders = mutableSetOf<File>()
    private val namespace = LSyncConfig.LOCAL_STORAGE_PATH.also { require(it.matches(Regex("lsync-matrix-[A-Za-z0-9_-]+"))) }
    private val preferencesPath = "shared_prefs/$namespace.xml"
    private val originalPreferences = root.resolve("preferences-original.xml")
    private var preferencesCaptured = false
    private var stopped = false

    override fun selectPreferences(overwrite: Boolean, deleteStale: Boolean) {
        stopApplication()
        if (exists(preferencesPath)) read(preferencesPath, originalPreferences)
        preferencesCaptured = true
        val builder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val document = if (originalPreferences.exists()) builder.parse(originalPreferences)
            else builder.newDocument().apply { appendChild(createElement("map")) }
        mapOf(OVERWRITE_FILES_KEY to overwrite, DELETE_STALE_FILES_KEY to deleteStale).forEach { (key, value) ->
            val entries = document.documentElement.childNodes
            for (index in entries.length - 1 downTo 0) {
                val node = entries.item(index)
                if (node.attributes?.getNamedItem("name")?.nodeValue == key) document.documentElement.removeChild(node)
            }
            document.documentElement.appendChild(document.createElement("string").apply {
                setAttribute("name", key)
                textContent = value.toString()
            })
        }
        val updated = root.resolve("preferences.xml")
        TransformerFactory.newInstance().newTransformer().transform(DOMSource(document), StreamResult(updated))
        adb("shell", "run-as", appId, "mkdir", "-p", "shared_prefs")
        write(updated, preferencesPath)
        val verified = root.resolve("preferences-verified.xml")
        read(preferencesPath, verified)
        check(updated.readBytes().contentEquals(verified.readBytes()))
        startApplication()
    }

    override fun selectedFolder(hostFolder: File): File = root.resolve(hostFolder.name).also {
        require(it.name.matches(Regex("lsync-matrix-[A-Za-z0-9_-]+")))
        folders.add(it)
    }

    override fun selectedPath(folder: File) = "content://$appId.parikshan.fileprovider/tree/${folder.name}"

    override fun completeStaging(hostFolder: File, selectedFolder: File) {
        check(selectedFolder in folders && selectedFolder.name == hostFolder.name)
        check(hostFolder.isDirectory)
        val sandbox = "cache/parikshan_fixtures"
        val selectedPath = "$sandbox/${selectedFolder.name}"
        // Parikshan 0.0.13 splits directory names at spaces during adb shell mkdir.
        // Seed the exact initial tree after picker selection, before any synchronization.
        // Archive entries carry names verbatim, without shell interpretation.
        val archive = root.resolve("staging.tar")
        try {
            run(listOf("tar", "--no-xattrs", "-cf", archive.path, "-C", hostFolder.parent, hostFolder.name))
            adb("shell", "run-as", appId, "test", "-d", selectedPath)
            adb("shell", "run-as", appId, "rm", "-rf", selectedPath)
            // exec-in can return before extraction finishes; shell -T waits for the remote exit
            // and preserves the binary stream without a pseudo-terminal.
            run(listOf("adb", "-s", serial, "shell", "-T", "run-as", appId, "tar", "-xf", "-", "-C", sandbox), input = archive)
        } finally {
            check(!archive.exists() || archive.delete())
        }
    }

    override fun refreshFolder(folder: File) {
        check(folder in folders)
        check(folder.deleteRecursively())
        archive("cache/parikshan_fixtures", folder.name, root)
    }

    override fun setModifiedTime(folder: File, path: String, time: Long) {
        check(folder in folders)
        adb("shell", "run-as", appId, "touch", "-m", "-d", "@${time / 1000}", quote("cache/parikshan_fixtures/${folder.name}/$path"))
        val modified = adb("shell", "run-as", appId, "stat", "-c", "%Y", quote("cache/parikshan_fixtures/${folder.name}/$path")).trim().toLong()
        check(modified * 1000 == time)
    }

    override fun database() = root.resolve("database/lsync.db")

    override fun <T> withDatabase(write: Boolean, block: (File) -> T): T {
        // Preserve SQLite's journal/WAL with the database, including any recovery state.
        if (write) stopApplication()
        val snapshot = database().parentFile
        check(snapshot.deleteRecursively())
        check(snapshot.mkdirs())
        if (exists("databases/lsync.db")) {
            val pid = if (!stopped) adb("shell", "pidof", appId).trim() else ""
            require(pid.isEmpty() || pid.matches(Regex("[0-9]+")))
            if (pid.isNotEmpty()) adb("shell", "run-as", appId, "kill", "-STOP", pid)
            try {
                archive(".", "databases", snapshot)
                snapshot.resolve("databases").listFiles().orEmpty().filter { it.name.startsWith("lsync.db") }.forEach {
                    check(it.renameTo(snapshot.resolve(it.name)))
                }
            } finally {
                if (pid.isNotEmpty()) adb("shell", "run-as", appId, "kill", "-CONT", pid)
            }
        }
        val result = block(database())
        if (write && database().exists()) {
            DriverManager.getConnection("jdbc:sqlite:${database().absolutePath}").use { connection ->
                connection.createStatement().use { it.execute("PRAGMA wal_checkpoint(TRUNCATE)"); it.execute("PRAGMA journal_mode = DELETE") }
            }
            write(database(), "databases/lsync.db")
            adb("shell", "run-as", appId, "rm", "-f", "databases/lsync.db-wal", "databases/lsync.db-shm", "databases/lsync.db-journal")
        }
        return result
    }

    override fun close() {
        if (!root.exists()) return
        try {
            stopApplication()
            if (preferencesCaptured) {
                if (originalPreferences.exists()) write(originalPreferences, preferencesPath)
                else adb("shell", "run-as", appId, "rm", "-f", preferencesPath)
                adb("shell", "run-as", appId, "rm", "-f", "$preferencesPath.bak")
            }
            folders.forEach { folder ->
                adb("shell", "run-as", appId, "rm", "-rf", "cache/parikshan_fixtures/${folder.name}")
                adb("shell", "rm", "-rf", "/data/local/tmp/parikshan_fixtures/${folder.name}", "/sdcard/Download/parikshan_fixtures/${folder.name}")
            }
        } finally {
            try { startApplication() } finally { check(root.deleteRecursively()) }
        }
    }

    private fun stopApplication() {
        if (!stopped) {
            adb("shell", "am", "force-stop", appId)
            stopped = true
        }
    }

    @OptIn(io.github.aryapreetam.parikshan.InternalParikshanApi::class)
    private fun startApplication() {
        if (!stopped) return
        val port = requireNotNull(System.getProperty("parikshan.port"))
        val token = requireNotNull(System.getProperty("parikshan.token"))
        // Restart the installed official instrumentation runner, with this run's existing session.
        val process = ProcessBuilder("adb", "-s", serial, "shell", "am", "instrument", "-w",
            "-e", "class", "io.github.aryapreetam.parikshan.ParikshanAndroidRunner",
            "-e", "parikshan_token", token, "-e", "parikshan_port", port,
            "$appId.test/androidx.test.runner.AndroidJUnitRunner")
            .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start()
        try {
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30)
            while (System.nanoTime() < deadline) {
                check(process.isAlive) { "Android matrix instrumentation exited before readiness" }
                val ready = runCatching {
                    val connection = URI("http://127.0.0.1:$port/").toURL().openConnection() as HttpURLConnection
                    try {
                        connection.requestMethod = "POST"
                        connection.setRequestProperty("Content-Type", "application/json")
                        connection.connectTimeout = 1000
                        connection.readTimeout = 1000
                        connection.doOutput = true
                        val ping = Command.Ping(id = "matrix-readiness").apply { this.token = token }
                        connection.outputStream.use { it.write(ProtocolJson.encodeCommand(ping).toByteArray()) }
                        ProtocolJson.decodeResponse(connection.inputStream.bufferedReader().use { it.readText() }) is Response.Ok
                    } finally { connection.disconnect() }
                }.getOrDefault(false)
                if (ready) { stopped = false; return }
                Thread.sleep(100)
            }
            error("Android matrix instrumentation did not become ready")
        } finally {
            if (stopped) {
                process.destroyForcibly()
                adb("shell", "am", "force-stop", appId)
            }
        }
    }

    private fun archive(parent: String, name: String, destination: File) {
        val archive = root.resolve("snapshot.tar")
        // Keep stderr separate from the archive and propagate remote failures before extracting it.
        run(listOf("adb", "-s", serial, "shell", "-T", "run-as", appId, "tar", "-cf", "-", "-C", parent, name), output = archive)
        run(listOf("tar", "-xf", archive.path, "-C", destination.path))
        check(archive.delete())
    }

    private fun exists(path: String) = adb("shell", "run-as", appId, "sh", "-c", quote("if [ -f '$path' ]; then echo yes; fi")).trim() == "yes"
    private fun read(path: String, destination: File) = run(listOf("adb", "-s", serial, "shell", "-T", "run-as", appId, "cat", path), output = destination)
    private fun write(source: File, path: String) {
        val temporary = "$path.${root.name}.tmp"
        try {
            run(listOf("adb", "-s", serial, "shell", "run-as", appId, "sh", "-c", quote("cat > '$temporary'")), input = source)
            adb("shell", "run-as", appId, "mv", temporary, path)
        } finally {
            adb("shell", "run-as", appId, "rm", "-f", temporary)
        }
    }
    private fun adb(vararg args: String) = run(listOf("adb", "-s", serial, *args))
    private fun quote(value: String) = "'" + value.replace("'", "'\"'\"'") + "'"

    private fun run(args: List<String>, input: File? = null, output: File? = null): String {
        val stdout = output ?: root.resolve("command.out")
        val stderr = root.resolve("command.err")
        val builder = ProcessBuilder(args).redirectOutput(stdout).redirectError(stderr)
        // macOS tar must not synthesize AppleDouble (._*) files in fixture snapshots.
        builder.environment()["COPYFILE_DISABLE"] = "1"
        if (input != null) builder.redirectInput(input)
        val process = builder.start()
        try {
            if (input == null) process.outputStream.close()
            check(process.waitFor(30, TimeUnit.SECONDS)) { "Android fixture command timed out: ${args.take(5)}" }
            check(process.exitValue() == 0) { "Android fixture command failed: ${args.take(5)}: ${stderr.readText()}" }
            return if (output == null) stdout.readText() else ""
        } finally { if (process.isAlive) process.destroyForcibly() }
    }
}
