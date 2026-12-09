package com.y271727uy.farmerstales.all

import com.y271727uy.farmerstales.FTMod
import com.y271727uy.farmerstales.gameplay.enchanted.CurseOfTheSeaEnchantment
import com.y271727uy.farmerstales.gameplay.enchanted.DestructiveNettingEnchantment
import com.y271727uy.farmerstales.gameplay.enchanted.EfficientNettingEnchantment
import com.y271727uy.farmerstales.gameplay.enchanted.FarmlandProtectionEnchantment
import com.y271727uy.farmerstales.gameplay.enchanted.FishKingCatcherEnchantment
import com.y271727uy.farmerstales.gameplay.enchanted.FishingPaceEnchantment
import com.y271727uy.farmerstales.gameplay.enchanted.FocusedFishingEnchantment
import com.y271727uy.farmerstales.gameplay.enchanted.ThornWalkerEnchantment
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object ModEnchantments {
    private val enchantments = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, FTMod.MODID)

    @JvmField
    val FARMLAND_PROTECTION: RegistryObject<Enchantment> =
        enchantments.register("farmland_protection") { FarmlandProtectionEnchantment() }

    @JvmField
    val THORN_WALKER: RegistryObject<Enchantment> =
        enchantments.register("thorn_walker") { ThornWalkerEnchantment() }

    @JvmField
    val EFFICIENT_NETTING: RegistryObject<Enchantment> =
        enchantments.register("efficient_netting") { EfficientNettingEnchantment() }

    @JvmField
    val DESTRUCTIVE_NETTING: RegistryObject<Enchantment> =
        enchantments.register("destructive_netting") { DestructiveNettingEnchantment() }

    @JvmField
    val FISHING_FRENZY: RegistryObject<Enchantment> =
        enchantments.register("fishing_frenzy") { FishingPaceEnchantment(curse = false) }

    @JvmField
    val FISH_KING_CATCHER: RegistryObject<Enchantment> =
        enchantments.register("fish_king_catcher") { FishKingCatcherEnchantment() }

    @JvmField
    val FOCUSED_FISHING: RegistryObject<Enchantment> =
        enchantments.register("focused_fishing") { FocusedFishingEnchantment() }

    @JvmField
    val CURSE_OF_SALTY_BAIT: RegistryObject<Enchantment> =
        enchantments.register("curse_of_salty_bait") { FishingPaceEnchantment(curse = true) }

    @JvmField
    val CURSE_OF_THE_SEA: RegistryObject<Enchantment> =
        enchantments.register("curse_of_the_sea") { CurseOfTheSeaEnchantment() }

    fun register(bus: IEventBus) {
        enchantments.register(bus)
    }
}
