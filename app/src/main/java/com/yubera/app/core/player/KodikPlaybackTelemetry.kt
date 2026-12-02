package com.yubera.app.core.player

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

internal data class KodikPlaybackSnapshot(
    val positionMillis: Long,
    val durationMillis: Long,
    val ended: Boolean,
    val forceSave: Boolean = false,
    val started: Boolean = false
)

private val playbackTelemetryJson = Json

internal fun parseKodikPlaybackSnapshot(rawJson: String?): KodikPlaybackSnapshot? {
    val raw = rawJson?.trim()?.takeIf { it.isNotEmpty() && it != "null" } ?: return null
    val json = if (raw.startsWith("\"")) {
        runCatching { playbackTelemetryJson.decodeFromString<String>(raw) }.getOrNull() ?: return null
    } else raw
    val objectValue = runCatching {
        playbackTelemetryJson.parseToJsonElement(json) as? JsonObject
    }.getOrNull() ?: return null

    fun seconds(key: String): Double? = objectValue[key]?.let { element ->
        runCatching { element.jsonPrimitive.content.toDoubleOrNull() }
            .getOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
    }

    val position = seconds("time")
    val duration = seconds("duration")
    val ended = objectValue["ended"]?.let { element ->
        runCatching { element.jsonPrimitive.content.equals("true", ignoreCase = true) }.getOrDefault(false)
    } == true
    val forceSave = objectValue["forceSave"]?.let { element ->
        runCatching { element.jsonPrimitive.content.equals("true", ignoreCase = true) }.getOrDefault(false)
    } == true
    val started = objectValue["started"]?.let { element ->
        runCatching { element.jsonPrimitive.content.equals("true", ignoreCase = true) }.getOrDefault(false)
    } == true
    if (position == null && duration == null && objectValue["ended"] == null && objectValue["forceSave"] == null && objectValue["started"] == null) return null
    return KodikPlaybackSnapshot(
        positionMillis = ((position ?: 0.0) * 1_000.0).toLong(),
        durationMillis = ((duration ?: 0.0) * 1_000.0).toLong(),
        ended = ended,
        forceSave = forceSave,
        started = started || ended
    )
}
