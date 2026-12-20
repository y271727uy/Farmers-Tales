package com.y271727uy.farmerstales.gameplay.season_fishing

data class FishingSeasonRule<S> @JvmOverloads constructor(
    val seasons: List<S>, val limited: Boolean, val overrideWeight: Double?, val yearRound: Boolean = false
) {
    fun inSeason(season: S?): Boolean = yearRound || (season != null && season in seasons)

    fun <T> adjust(entry: T, original: Double, season: S?, habitatAllowed: Boolean): WeightedFish<T>? {
        if (!habitatAllowed) return null
        val base = overrideWeight ?: original
        if (yearRound) return WeightedFish(entry, base, base)
        val active = inSeason(season)
        if (limited && !active) return null
        return WeightedFish(entry, base, base * if (active) 1.5 else 0.5)
    }
}

object FishingWeights {
    /** Any deficit after seasonal adjustment goes to junk (null). */
    @JvmStatic
    fun <T> pick(candidates: List<WeightedFish<T>>, random: Double): T? {
        val base = candidates.sumOf { it.baseWeight }
        val adjusted = candidates.sumOf { it.weight }
        var roll = random * maxOf(base, adjusted)
        for (fish in candidates) {
            roll -= fish.weight
            if (roll < 0.0) return fish.item
        }
        return null
    }
}

data class WeightedFish<T>(val item: T, val baseWeight: Double, val weight: Double)
