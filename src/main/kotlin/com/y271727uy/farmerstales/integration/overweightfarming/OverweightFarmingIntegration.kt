package com.y271727uy.farmerstales.integration.overweightfarming

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.orcinus.overweightfarming.util.OverweightGrowthManager

/**
 * Overweight Farming's own growth entry point. Only reached through `IntegrationManager`
 * after the mod is confirmed loaded, so its classes are never touched otherwise.
 */
object OverweightFarmingIntegration {
    fun supports(level: ServerLevel, crop: Block): Boolean =
        OverweightGrowthManager(level.random).overweightMap.containsKey(crop)

    /**
     * Lets Overweight Farming grow its giant crop from [cropState], which must already be placed at [pos].
     * Its obstacle check and per-type placement (stem, sprout) apply unchanged.
     * Returns whether the crop at [pos] was actually replaced.
     */
    fun grow(level: ServerLevel, pos: BlockPos, cropState: BlockState): Boolean {
        val manager = OverweightGrowthManager(level.random)
        if (!manager.overweightMap.containsKey(cropState.block)) return false
        manager.growOverweightCrops(level, pos, cropState, level.random)
        return !level.getBlockState(pos).`is`(cropState.block)
    }
}
