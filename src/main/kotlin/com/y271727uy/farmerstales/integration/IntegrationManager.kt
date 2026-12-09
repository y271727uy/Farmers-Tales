package com.y271727uy.farmerstales.integration

import com.y271727uy.farmerstales.FTMod
import com.y271727uy.farmerstales.integration.crafttweaker.CraftTweakerIntegration
import com.y271727uy.farmerstales.integration.jade.JadeIntegration
import com.y271727uy.farmerstales.integration.forestry.ForestryIntegration
import com.y271727uy.farmerstales.integration.jei.JeiIntegration
import com.y271727uy.farmerstales.integration.kubejs.KubeJsIntegration
import com.y271727uy.farmerstales.integration.overweightfarming.OverweightFarmingIntegration
import com.y271727uy.farmerstales.integration.sereneseasons.SereneSeasonsIntegration
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraftforge.fml.ModList

data class SeasonCalendarDate(
    val hour: Int,
    val minute: Int,
    val monthIndex: Int,
    val dayOfMonth: Int,
    val year: Long,
    val daysInMonth: Int,
    val dayDuration: Int,
)

object IntegrationManager {
    const val JADE = "jade"
    const val JEI = "jei"
    const val SERENE_SEASONS = "sereneseasons"
    const val KUBEJS = "kubejs"
    const val CRAFTTWEAKER = "crafttweaker"
    const val FORESTRY = "forestry"
    const val OVERWEIGHT_FARMING = "overweight_farming"

    fun init() {
        if (isLoaded(JADE)) {
            JadeIntegration.init()
        }
        if (isLoaded(JEI)) {
            JeiIntegration.init()
        }
        if (isLoaded(SERENE_SEASONS)) {
            SereneSeasonsIntegration.init()
        }
        if (isLoaded(KUBEJS)) {
            KubeJsIntegration.init()
        }
        if (isLoaded(CRAFTTWEAKER)) {
            CraftTweakerIntegration.init()
        }
        if (isLoaded(FORESTRY)) {
            ForestryIntegration.init()
        }
    }

    fun currentSeasonName(level: Level): String? {
        if (!isLoaded(SERENE_SEASONS)) {
            return null
        }
        return SereneSeasonsIntegration.currentSeasonName(level)
    }

    fun currentSeasonId(level: Level?, @Suppress("UNUSED_PARAMETER") pos: net.minecraft.core.BlockPos?): String? {
        return level?.let(::currentSeasonName)
    }

    fun usesTropicalSeasons(level: Level, pos: net.minecraft.core.BlockPos): Boolean =
        isSereneSeasonsLoaded() && SereneSeasonsIntegration.usesTropicalSeasons(level, pos)

    fun rainSeasonBoosts(level: Level): Pair<Boolean, Boolean> =
        if (isSereneSeasonsLoaded()) SereneSeasonsIntegration.rainSeasonBoosts(level) else false to false

    fun isFruitInSeason(level: Level, pos: BlockPos, state: BlockState): Boolean =
        !isSereneSeasonsLoaded() || SereneSeasonsIntegration.isFruitInSeason(level, pos, state)

    /** Whether Overweight Farming has a giant form for [crop]; always false without the mod. */
    fun supportsGiantCrop(level: ServerLevel, crop: Block): Boolean =
        ModList.get().isLoaded(OVERWEIGHT_FARMING) && OverweightFarmingIntegration.supports(level, crop)

    /** Grows Overweight Farming's giant crop from the [cropState] placed at [pos]; true when it grew. */
    fun growGiantCrop(level: ServerLevel, pos: BlockPos, cropState: BlockState): Boolean =
        ModList.get().isLoaded(OVERWEIGHT_FARMING) && OverweightFarmingIntegration.grow(level, pos, cropState)

    fun isSereneSeasonsLoaded(): Boolean {
        return ModList.get().isLoaded(SERENE_SEASONS)
    }

    fun calendarAt(level: Level, gameTimeOffset: Long): SeasonCalendarDate? {
        if (!isSereneSeasonsLoaded()) {
            return null
        }
        return SereneSeasonsIntegration.calendarAt(level, gameTimeOffset)
    }

    private fun isLoaded(modId: String): Boolean {
        val loaded = ModList.get().isLoaded(modId)
        if (loaded) {
            FTMod.LOGGER.debug("Integration mod loaded: {}", modId)
        }
        return loaded
    }
}
