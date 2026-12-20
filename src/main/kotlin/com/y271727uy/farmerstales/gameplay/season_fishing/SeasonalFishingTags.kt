package com.y271727uy.farmerstales.gameplay.season_fishing

import com.y271727uy.farmerstales.FTMod
import com.y271727uy.farmerstales.integration.sereneseasons.SeasonSupport.SeasonWindow
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item

object SeasonalFishingTags {
    private val activeSeasonTags = linkedMapOf(
        SeasonWindow.SPRING to itemTag(FTMod.MODID, "active_seasons/spring"),
        SeasonWindow.SUMMER to itemTag(FTMod.MODID, "active_seasons/summer"),
        SeasonWindow.AUTUMN to itemTag(FTMod.MODID, "active_seasons/autumn"),
        SeasonWindow.WINTER to itemTag(FTMod.MODID, "active_seasons/winter")
    )
    private val catchSeasonTags = linkedMapOf(
        SeasonWindow.SPRING to itemTag("sereneseasons", "spring_fish"),
        SeasonWindow.SUMMER to itemTag("sereneseasons", "summer_fish"),
        SeasonWindow.AUTUMN to itemTag("sereneseasons", "autumn_fish"),
        SeasonWindow.WINTER to itemTag("sereneseasons", "winter_fish")
    )

    fun activeSeasons(item: Item): List<SeasonWindow> =
        if (catchSeasons(item).isNotEmpty()) emptyList() else taggedSeasons(item, activeSeasonTags)

    fun catchSeasons(item: Item): List<SeasonWindow> = SpecialFishingRules
        .describe(BuiltInRegistries.ITEM.getKey(item))?.seasons?.toList() ?: taggedSeasons(item, catchSeasonTags)

    fun rule(item: Item): FishingSeasonRule<SeasonWindow>? {
        val special = SpecialFishingRules.describe(BuiltInRegistries.ITEM.getKey(item))
        val required = special?.seasons?.toList() ?: taggedSeasons(item, catchSeasonTags)
        if (required.isNotEmpty()) return FishingSeasonRule(
            required, true, special?.baseWeight, yearRound = required.size == catchSeasonTags.size
        )
        val active = taggedSeasons(item, activeSeasonTags)
        return if (active.isEmpty()) null else FishingSeasonRule(active, false, null)
    }

    private fun itemTag(namespace: String, path: String): TagKey<Item> =
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(namespace, path))

    private fun taggedSeasons(item: Item, tags: Map<SeasonWindow, TagKey<Item>>): List<SeasonWindow> = tags
        .filter { (_, tag) -> item.builtInRegistryHolder().`is`(tag) }.keys.toList()
}
