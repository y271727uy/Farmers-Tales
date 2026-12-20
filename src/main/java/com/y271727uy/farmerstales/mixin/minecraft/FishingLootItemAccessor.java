package com.y271727uy.farmerstales.mixin.minecraft;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LootItem.class)
public interface FishingLootItemAccessor {
    @Accessor("item") Item farmerstales$getItem();
}
