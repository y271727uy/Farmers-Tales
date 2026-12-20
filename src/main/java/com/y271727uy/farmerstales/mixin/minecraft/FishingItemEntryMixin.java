package com.y271727uy.farmerstales.mixin.minecraft;

import com.llamalad7.mixinextras.sugar.Local;
import com.y271727uy.farmerstales.gameplay.season_fishing.FishingEntry;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LootPoolSingletonContainer.class)
abstract class FishingItemEntryMixin {
    @ModifyArg(method = "expand", at = @At(value = "INVOKE",
            target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V", remap = false), index = 0)
    private Object farmerstales$identify(Object entry, @Local(argsOnly = true) LootContext context) {
        return this instanceof FishingLootItemAccessor direct
                ? FishingEntry.identify(entry, direct.farmerstales$getItem(), context) : entry;
    }
}
