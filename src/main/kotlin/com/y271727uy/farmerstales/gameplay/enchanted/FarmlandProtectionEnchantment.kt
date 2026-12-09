package com.y271727uy.farmerstales.gameplay.enchanted

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentCategory

class FarmlandProtectionEnchantment : Enchantment(
    Rarity.UNCOMMON,
    EnchantmentCategory.ARMOR_FEET,
    arrayOf(EquipmentSlot.FEET),
) {
    override fun getMaxLevel(): Int = 1

    override fun getMinCost(level: Int): Int = 5

    override fun getMaxCost(level: Int): Int = getMinCost(level) + 20
}
