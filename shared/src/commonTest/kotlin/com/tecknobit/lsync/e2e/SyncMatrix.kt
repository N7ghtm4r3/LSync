package com.tecknobit.lsync.e2e

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class SyncTree(val files: Map<String, String>, val directories: Set<String>)

data class SyncMatrixCase(
    val id: String,
    val contents: Map<String, ByteArray>,
    val source: SyncTree,
    val destination: SyncTree,
    val expected: SyncTree,
    val overwrite: Boolean,
    val deleteStale: Boolean,
    val counts: Map<String, Int>,
    val sameModifiedTime: Boolean,
) {
    override fun toString() = "$id / overwrite=$overwrite / deleteStale=$deleteStale"
}

internal fun decodeSyncMatrix(text: String): List<SyncMatrixCase> {
    val matrix = Json.parseToJsonElement(text).jsonObject
    require(matrix.getValue("version").jsonPrimitive.int == 1)
    val contents = matrix.getValue("contents").jsonObject.mapValues { (_, value) ->
        val content = value.jsonObject
        val bytes = if ("hex" in content) {
            content.getValue("hex").jsonPrimitive.content.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        } else content.getValue("text").jsonPrimitive.content.encodeToByteArray()
        val repeat = content["repeat"]?.jsonPrimitive?.int ?: 1
        require(repeat > 0 && bytes.size.toLong() * repeat <= 8 * 1024 * 1024)
        ByteArray(bytes.size * repeat) { bytes[it % bytes.size] }
    }
    val scenarios = matrix.getValue("scenarios").jsonArray.map { it.jsonObject }
    require(scenarios.size == 16) { "The synchronization matrix must contain all 16 scenarios" }
    require(scenarios.map { it.getValue("id") }.distinct().size == scenarios.size)
    return scenarios.flatMap { scenario ->
        val expectations = scenario.getValue("expectations").jsonArray.map { it.jsonObject }
        require(expectations.size == 4)
        require(expectations.map {
            it.getValue("overwrite").jsonPrimitive.boolean to it.getValue("deleteStale").jsonPrimitive.boolean
        }.toSet().size == 4)
        expectations.map { expectation ->
            val counts = expectation.getValue("counts").jsonObject.mapValues { it.value.jsonPrimitive.int }
            require(counts.keys == setOf("added", "removed", "overwritten", "ignored"))
            require(counts.values.all { it >= 0 })
            SyncMatrixCase(
                id = scenario.getValue("id").jsonPrimitive.content,
                contents = contents,
                source = scenario.getValue("source").jsonObject.tree(contents),
                destination = scenario.getValue("destination").jsonObject.tree(contents),
                expected = expectation.getValue("destination").jsonObject.tree(contents),
                overwrite = expectation.getValue("overwrite").jsonPrimitive.boolean,
                deleteStale = expectation.getValue("deleteStale").jsonPrimitive.boolean,
                counts = counts,
                sameModifiedTime = scenario["sameModifiedTime"]?.jsonPrimitive?.boolean ?: false,
            )
        }
    }
}

private fun JsonObject.tree(contents: Map<String, ByteArray>): SyncTree {
    val files = getValue("files").jsonObject.mapValues { it.value.jsonPrimitive.content }
    val directories = this["directories"]?.jsonArray?.map { it.jsonPrimitive.content }?.toSet().orEmpty()
    (files.keys + directories).forEach { path ->
        require(path.isNotEmpty() && path.split('/').none { it.isEmpty() || it == "." || it == ".." }) {
            "Matrix paths must be relative: $path"
        }
    }
    require(contents.keys.containsAll(files.values)) { "Unknown matrix content reference" }
    return SyncTree(files, directories)
}
