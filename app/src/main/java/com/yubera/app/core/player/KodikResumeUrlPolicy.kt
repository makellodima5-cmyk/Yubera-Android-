package com.yubera.app.core.player

internal fun buildKodikResumeUrl(playerUrl: String, resumeAtMillis: Long): String {
    val fragment = playerUrl.substringAfter('#', "").takeIf { '#' in playerUrl }?.let { "#$it" }.orEmpty()
    val withoutFragment = playerUrl.substringBefore('#')
    val base = withoutFragment.substringBefore('?')
    val existing = withoutFragment.substringAfter('?', "").takeIf { '?' in withoutFragment }
        ?.split('&')?.filterNot { it.isBlank() || it.substringBefore('=') == "start_from" }
        .orEmpty()
    val query = existing.toMutableList()
    if (resumeAtMillis > 0L) query += "start_from=" + (resumeAtMillis / 1_000L)
    return base + query.takeIf { it.isNotEmpty() }?.joinToString(prefix = "?", separator = "&").orEmpty() + fragment
}
