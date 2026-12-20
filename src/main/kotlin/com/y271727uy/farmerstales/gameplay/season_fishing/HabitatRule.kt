package com.y271727uy.farmerstales.gameplay.season_fishing

import com.google.gson.JsonObject

/** Only stable identifiers are kept between casts, never a world or a biome holder. */
data class FishingSpot(val dimension: String, val biome: String, val habitat: String)

data class HabitatRule(
    val items: Set<String>, val dimensions: Set<String>, val habitats: Set<String>, val biomes: Set<String>
) {
    fun matches(spot: FishingSpot, biomeTags: Set<String>): Boolean =
        spot.dimension in dimensions && spot.habitat in habitats &&
            (biomes.isEmpty() || spot.biome in biomes || biomes.any { it in biomeTags })

    companion object {
        private val id = Regex("[a-z0-9_.-]+:[a-z0-9_./-]+")
        private val waters = setOf("ocean", "river", "inland", "lava")

        @JvmStatic
        fun parse(json: JsonObject): HabitatRule {
            fun values(key: String, tags: Boolean = false): Set<String> {
                val entries = requireNotNull(json.get(key)) { "Missing $key" }.asJsonArray
                require(entries.size() > 0) { "Empty $key" }
                return entries.mapTo(mutableSetOf()) { entry ->
                    require(entry.asJsonPrimitive.isString) { "Expected a string in $key" }
                    val value = entry.asString
                    val valid = if (key == "habitats") value in waters else
                        id.matches(if (tags) value.removePrefix("#") else value)
                    require(valid) { "Invalid $key value: $value" }
                    value
                }
            }
            return HabitatRule(values("items", true), values("dimensions"), values("habitats"),
                if (json.has("biomes")) values("biomes", true) else emptySet())
        }
    }
}

class FishingGround<T>(val spot: FishingSpot, val configured: Set<T>, val allowed: Set<T>) {
    fun canRepeat(previous: FishingSpot, item: T): Boolean =
        previous == spot && (item !in configured || item in allowed)

    companion object {
        fun <T> resolve(spot: FishingSpot, biomeTags: Set<String>, rules: List<HabitatRule>,
                        expand: (String) -> Iterable<T>): FishingGround<T> {
            val configured = mutableSetOf<T>()
            val allowed = mutableSetOf<T>()
            for (rule in rules) {
                val matches = rule.matches(spot, biomeTags)
                for (selector in rule.items) {
                    val items = expand(selector)
                    configured.addAll(items)
                    if (matches) allowed.addAll(items)
                }
            }
            return FishingGround(spot, configured, allowed)
        }
    }
}
