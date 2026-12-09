package com.y271727uy.farmerstales.gameplay.enchanted

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentCategory

class FishingPaceEnchantment(private val curse: Boolean) : Enchantment(
    Rarity.RARE,
    EnchantmentCategory.FISHING_ROD,
    arrayOf(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND),
) {
    override fun isCurse(): Boolean = curse

    override fun isTreasureOnly(): Boolean = curse

    override fun getMinCost(level: Int): Int = 15

    override fun getMaxCost(level: Int): Int = 45

    override fun checkCompatibility(other: Enchantment): Boolean =
        super.checkCompatibility(other) && other !is FishingPaceEnchantment
}
