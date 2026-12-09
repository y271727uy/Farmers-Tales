package com.y271727uy.farmerstales.gameplay.gene_crop

import com.y271727uy.farmerstales.FTMod
import com.y271727uy.farmerstales.integration.IntegrationManager
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.saveddata.SavedData
import net.minecraftforge.event.level.BlockEvent
import net.minecraftforge.event.level.ExplosionEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.registries.ForgeRegistries

/**
 * Giant crops grown from a gene crop keep the planted seed, genome included, by position.
 * - Harvested into crops: the seed drops settle one self-pollinated generation, the stand rule
 *   for a harvest without a father.
 * - Broken into the giant block item: the item carries the seed unchanged and returns it to the
 *   world when placed again.
 */
@Mod.EventBusSubscriber(modid = FTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
object GiantCropGenes {
    /** Item tag key on the giant block item; holds the saved seed stack. */
    const val ITEM_KEY = "FarmersTalesGiantSeed"

    /** Called once the stand has burst and the giant crop stands at [pos]. */
    @JvmStatic
    fun store(level: ServerLevel, pos: BlockPos, seed: ItemStack) {
        if (GeneCropGenome.isIdentified(seed)) Store.get(level).put(pos, seed.copyWithCount(1))
    }

    /**
     * From `Block.playerDestroy`: the block is already gone, so [state] is the broken one.
     * Prepares the drops of this break; `playerDestroy`'s return clears them.
     */
    @JvmStatic
    fun prepareDrops(level: ServerLevel, pos: BlockPos, state: BlockState) {
        if (!isGiantBlock(state)) return
        val seed = Store.get(level).take(pos) ?: return
        GeneCropGenome.inherit(seed, null, level.random)?.let(GeneCropDrop::prepare)
        GeneCropDrop.preparePlant(seed)
    }

    /** The giant block item dropped by [GeneCropDrop.preparePlant] remembers the seed. */
    @JvmStatic
    fun tagBlockItem(stack: ItemStack, seed: ItemStack): ItemStack {
        val item = stack.item as? BlockItem ?: return stack
        if (!isGiantBlock(item.block.defaultBlockState())) return stack
        stack.getOrCreateTag().put(ITEM_KEY, seed.save(CompoundTag()))
        return stack
    }

    /** Forge restores the placed stack's count and tag before firing this event. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    @JvmStatic
    fun onPlace(event: BlockEvent.EntityPlaceEvent) {
        val level = event.level as? ServerLevel ?: return
        val player = event.entity as? Player ?: return
        val placed = event.placedBlock
        if (!isGiantBlock(placed)) return
        val stack = player.handSlots.firstOrNull {
            (it.item as? BlockItem)?.block == placed.block && it.tag?.contains(ITEM_KEY, Tag.TAG_COMPOUND.toInt()) == true
        } ?: return
        store(level, event.pos, ItemStack.of(stack.tag!!.getCompound(ITEM_KEY)))
    }

    /** Creative breaking skips playerDestroy, so its record is dropped here. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    @JvmStatic
    fun onBreak(event: BlockEvent.BreakEvent) {
        val level = event.level as? ServerLevel ?: return
        if (event.player.abilities.instabuild && isGiantBlock(event.state)) Store.get(level).take(event.pos)
    }

    @SubscribeEvent
    @JvmStatic
    fun onExplosion(event: ExplosionEvent.Detonate) {
        val level = event.level as? ServerLevel ?: return
        val store = Store.get(level)
        event.affectedBlocks.forEach { if (isGiantBlock(level.getBlockState(it))) store.take(it) }
    }

    private fun isGiantBlock(state: BlockState): Boolean =
        ForgeRegistries.BLOCKS.getKey(state.block)?.namespace == IntegrationManager.OVERWEIGHT_FARMING

    /** Per-dimension: each level has its own data storage, so positions need no dimension key. */
    private class Store : SavedData() {
        private val seeds = HashMap<Long, CompoundTag>()

        fun put(pos: BlockPos, seed: ItemStack) {
            seeds[pos.asLong()] = seed.save(CompoundTag())
            setDirty()
        }

        fun take(pos: BlockPos): ItemStack? {
            val tag = seeds.remove(pos.asLong()) ?: return null
            setDirty()
            return ItemStack.of(tag).takeUnless { it.isEmpty }
        }

        override fun save(tag: CompoundTag): CompoundTag {
            val list = ListTag()
            seeds.forEach { (pos, seed) ->
                list.add(CompoundTag().apply {
                    putLong("Pos", pos)
                    put("Seed", seed.copy())
                })
            }
            tag.put("Giants", list)
            return tag
        }

        companion object {
            private const val NAME = FTMod.MODID + "_giant_crop_genes"

            fun get(level: ServerLevel): Store = level.dataStorage.computeIfAbsent(::load, ::Store, NAME)

            private fun load(tag: CompoundTag): Store = Store().apply {
                tag.getList("Giants", Tag.TAG_COMPOUND.toInt()).forEach { element ->
                    val entry = element as CompoundTag
                    seeds[entry.getLong("Pos")] = entry.getCompound("Seed")
                }
            }
        }
    }
}
