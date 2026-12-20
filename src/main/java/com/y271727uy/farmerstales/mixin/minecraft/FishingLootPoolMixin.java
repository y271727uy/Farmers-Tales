package com.y271727uy.farmerstales.mixin.minecraft;

import com.llamalad7.mixinextras.sugar.Local;
import com.y271727uy.farmerstales.gameplay.season_fishing.SeasonFishingLoot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;
import java.util.function.Consumer;

@Mixin(LootPool.class)
abstract class FishingLootPoolMixin {
    // All conditions have run. Intercept before vanilla's single-entry shortcut.
    @Inject(method = "addRandomItem", at = @At(value = "INVOKE",
            target = "Ljava/util/List;size()I", ordinal = 0, remap = false), cancellable = true)
    private void farmerstales$choose(Consumer<ItemStack> output, LootContext context, CallbackInfo ci,
                                     @Local List<LootPoolEntry> candidates) {
        if (SeasonFishingLoot.choose(context, candidates, output)) ci.cancel();
    }
}
