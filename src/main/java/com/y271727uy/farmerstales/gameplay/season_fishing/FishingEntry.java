package com.y271727uy.farmerstales.gameplay.season_fishing;

import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import java.util.function.Consumer;

/** Identifies an expanded candidate without generating a preview stack or running loot functions. */
public record FishingEntry(Item item, LootPoolEntry original) implements LootPoolEntry {
    public static Object identify(Object entry, Item item, LootContext context) {
        if (context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof FishingHook
                && context.hasParam(LootContextParams.TOOL) && entry instanceof LootPoolEntry candidate) {
            return new FishingEntry(item, candidate);
        }
        return entry;
    }

    @Override public int getWeight(float luck) { return original.getWeight(luck); }

    @Override public void createItemStack(Consumer<ItemStack> output, LootContext context) {
        original.createItemStack(output, context);
    }
}
