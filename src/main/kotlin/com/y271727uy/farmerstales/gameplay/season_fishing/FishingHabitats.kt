package com.y271727uy.farmerstales.gameplay.season_fishing

import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.y271727uy.farmerstales.FTMod
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
import net.minecraft.tags.BiomeTags
import net.minecraft.tags.FluidTags
import net.minecraft.tags.TagKey
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.Item

object FishingHabitats : SimpleJsonResourceReloadListener(GsonBuilder().create(), "season_fishing/habitats") {
    @Volatile private var rules: List<HabitatRule> = emptyList()

    override fun apply(entries: Map<ResourceLocation, JsonElement>, manager: ResourceManager, profiler: ProfilerFiller) {
        rules = entries.mapNotNull { (id, json) ->
            try {
                HabitatRule.parse(json.asJsonObject)
            } catch (e: Exception) {
                FTMod.LOGGER.error("Invalid fishing habitat {}", id, e)
                null
            }
        }
    }

    // Expand tags at catch time: reload listeners can run before tag binding.
    private fun expand(selector: String): List<Item> {
        val id = ResourceLocation.tryParse(selector.removePrefix("#")) ?: return emptyList()
        val registry = BuiltInRegistries.ITEM
        if (!selector.startsWith('#')) return listOfNotNull(registry.getOptional(id).orElse(null))
        return registry.getTag(TagKey.create(Registries.ITEM, id)).orElse(null)?.map { it.value() }.orEmpty()
    }

    @JvmStatic
    fun at(hook: FishingHook): FishingGround<Item>? {
        val level = hook.level()
        val pos = hook.blockPosition()
        val state = level.getBlockState(pos)
        val fluidPos = if (state.isAir && state.fluidState.isEmpty) pos.below() else pos
        val fluid = level.getFluidState(fluidPos)
        val biome = level.getBiome(fluidPos)
        val habitat = when {
            fluid.`is`(FluidTags.LAVA) -> "lava"
            !fluid.`is`(FluidTags.WATER) -> return null
            biome.`is`(BiomeTags.IS_OCEAN) -> "ocean"
            biome.`is`(BiomeTags.IS_RIVER) -> "river"
            else -> "inland"
        }
        val biomeId = biome.unwrapKey().orElse(null)?.location() ?: return null
        val spot = FishingSpot(level.dimension().location().toString(), biomeId.toString(), habitat)
        val tags = biome.tags().map { "#${it.location()}" }.toList().toSet()
        return FishingGround.resolve(spot, tags, rules, ::expand)
    }
}
