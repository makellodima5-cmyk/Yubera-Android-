package com.yubera.app.features.player

import com.yubera.app.core.database.entity.AnimeProgressEntity

/**
 * Seasons are represented as separate catalog title cards. Keep a previously
 * known positive season number when the user changes episode within that title,
 * but never infer a season when the source did not provide one.
 */
internal fun retainKnownPlayerSeasonNumber(previous: AnimeProgressEntity?): Int? =
    previous?.seasonNumber?.takeIf { it > 0 }
