package com.y271727uy.farmerstales.gameplay.enchanted

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentCategory
import net.minecraft.world.item.enchantment.Enchantments

class CurseOfTheSeaEnchantment : Enchantment(
    Rarity.RARE,
    EnchantmentCategory.FISHING_ROD,
    arrayOf(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND),
) {
    override fun getMaxLevel(): Int = 3

    override fun isCurse(): Boolean = true

    override fun isTreasureOnly(): Boolean = true

    override fun checkCompatibility(other: Enchantment): Boolean =
        super.checkCompatibility(other) && other != Enchantments.FISHING_LUCK
}
