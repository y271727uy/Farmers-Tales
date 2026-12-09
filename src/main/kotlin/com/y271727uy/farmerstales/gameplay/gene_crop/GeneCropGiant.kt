package com.y271727uy.farmerstales.gameplay.gene_crop

import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.CropBlock

/**
 * A gene crop in a stand may burst into an Overweight Farming giant crop.
 * The roll happens once per crop cycle, when growth crosses the middle stage, and reads only the
 * expressed (active) yield allele, matching how temperature tolerance is expressed.
 */
object GeneCropGiant {
    private const val EPSILON = 0.001f

    /** Forestry yield allele value to per-cycle chance; below average never bursts. */
    private val CHANCES = listOf(
        0.40f to 0.08f, // highest
        0.35f to 0.05f, // higher
        0.30f to 0.03f, // high
        0.20f to 0.01f, // average
    )

    @JvmStatic
    fun chance(seed: ItemStack): Float {
        val yield = GeneCropGenome.yieldValue(seed) ?: return 0f
        return CHANCES.firstOrNull { (threshold, _) -> yield >= threshold - EPSILON }?.second ?: 0f
    }

    /** True once per cycle: when growth moves from below the middle stage to it or past it. */
    @JvmStatic
    fun crossesRollStage(crop: CropBlock, oldAge: Int, newAge: Int): Boolean {
        val stage = (crop.maxAge + 1) / 2
        return oldAge < stage && newAge >= stage
    }
}
