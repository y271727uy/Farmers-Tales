package com.y271727uy.farmerstales.gameplay.enchanted

import com.y271727uy.farmerstales.all.items.FishingNetItem
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentCategory

/** Raises the fishing net's roe chance by [ROE_CHANCE_PER_LEVEL] per level. */
class EfficientNettingEnchantment : Enchantment(
    Rarity.UNCOMMON,
    FISHING_NET,
    arrayOf(EquipmentSlot.MAINHAND),
) {
    override fun getMaxLevel(): Int = 5

    override fun getMinCost(level: Int): Int = 1 + (level - 1) * 10

    override fun getMaxCost(level: Int): Int = getMinCost(level) + 50

    companion object {
        const val ROE_CHANCE_PER_LEVEL = 0.02f

        @JvmField
        val FISHING_NET: EnchantmentCategory = EnchantmentCategory.create("FARMERSTALES_FISHING_NET") { it is FishingNetItem }
    }
}
