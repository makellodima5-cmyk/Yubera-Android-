package com.yubera.app.features.profile

object CollectionFormPolicy {
    const val MAX_TITLE_LENGTH = 50

    fun normalizeTitle(raw: String): String = raw.trim()

    fun validationError(raw: String): String? {
        val title = normalizeTitle(raw)
        return when {
            title.isBlank() -> "Введите название подборки."
            title.length > MAX_TITLE_LENGTH -> "Название не должно превышать $MAX_TITLE_LENGTH символов."
            else -> null
        }
    }
}
