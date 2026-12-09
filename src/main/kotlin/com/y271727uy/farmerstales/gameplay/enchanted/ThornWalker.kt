package com.y271727uy.farmerstales.gameplay.enchanted

import com.y271727uy.farmerstales.FTMod
import com.y271727uy.farmerstales.all.ModEnchantments
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraftforge.common.IPlantable
import net.minecraftforge.event.entity.living.LivingAttackEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

/**
 * Thorn Walker boots: thorny plants (sweet berry bushes and any similar bush, vanilla or modded)
 * neither slow the wearer down nor hurt them.
 *
 * A "thorny plant" is any [BushBlock]/[IPlantable] or a block in `farmerstales:thorn_walker_passable`.
 * Cobwebs and powder snow are not plants, so they keep slowing the wearer.
 */
@Mod.EventBusSubscriber(modid = FTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
@Suppress("unused")
object ThornWalker {
    @JvmField
    val PASSABLE_BLOCKS: TagKey<net.minecraft.world.level.block.Block> =
        BlockTags.create(ResourceLocation(FTMod.MODID, "thorn_walker_passable"))

    /** Damage types ignored while the wearer stands inside a thorny plant. */
    @JvmField
    val IMMUNE_DAMAGE: TagKey<DamageType> =
        TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation(FTMod.MODID, "thorn_walker_immune"))

    @JvmStatic
    fun hasThornWalker(entity: LivingEntity): Boolean =
        EnchantmentHelper.getEnchantmentLevel(ModEnchantments.THORN_WALKER.get(), entity) > 0

    @JvmStatic
    fun isThornyPlant(state: BlockState): Boolean {
        val block = state.block
        return state.`is`(PASSABLE_BLOCKS) || block is BushBlock || block is IPlantable
    }

    private fun isInsideThornyPlant(entity: LivingEntity): Boolean {
        val box = entity.boundingBox.deflate(1.0E-7)
        val level = entity.level()
        return BlockPos.betweenClosedStream(box).anyMatch { isThornyPlant(level.getBlockState(it)) }
    }

    @JvmStatic
    @SubscribeEvent
    fun onLivingAttack(event: LivingAttackEvent) {
        val source = event.source
        if (source.entity != null || source.directEntity != null || !source.`is`(IMMUNE_DAMAGE)) return
        val living = event.entity
        if (hasThornWalker(living) && isInsideThornyPlant(living)) {
            event.isCanceled = true
        }
    }
}
