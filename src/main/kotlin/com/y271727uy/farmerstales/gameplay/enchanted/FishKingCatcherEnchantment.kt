package com.y271727uy.farmerstales.gameplay.enchanted

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentCategory

class FishKingCatcherEnchantment : Enchantment(
    Rarity.VERY_RARE,
    EnchantmentCategory.FISHING_ROD,
    arrayOf(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND),
) {
    override fun getMaxLevel(): Int = 3

    override fun isTreasureOnly(): Boolean = true

    override fun isTradeable(): Boolean = false

    override fun isDiscoverable(): Boolean = false
}
