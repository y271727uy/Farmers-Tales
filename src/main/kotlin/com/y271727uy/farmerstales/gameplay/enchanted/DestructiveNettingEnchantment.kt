package com.y271727uy.farmerstales.gameplay.enchanted

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.enchantment.Enchantment

/**
 * Trade-off for the fishing net: +[ROE_CHANCE_BONUS] roe chance, but the harvested aquatic plant
 * is destroyed [BREAK_CHANCE] of the time.
 */
class DestructiveNettingEnchantment : Enchantment(
    Rarity.UNCOMMON,
    EfficientNettingEnchantment.FISHING_NET,
    arrayOf(EquipmentSlot.MAINHAND),
) {
    override fun getMinCost(level: Int): Int = 10

    override fun getMaxCost(level: Int): Int = 50

    companion object {
        const val ROE_CHANCE_BONUS = 0.10f
        const val BREAK_CHANCE = 0.80f
    }
}
