package com.y271727uy.farmerstales.mixin.minecraft;

import com.llamalad7.mixinextras.sugar.Local;
import com.y271727uy.farmerstales.gameplay.season_fishing.FishingEntry;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TagEntry.class)
abstract class FishingTagEntryMixin {
    @ModifyArg(method = "expandTag", at = @At(value = "INVOKE",
            target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V", remap = false), index = 0)
    private Object farmerstales$identify(Object entry, @Local(argsOnly = true) LootContext context,
                                         @Local Holder<Item> item) {
        return FishingEntry.identify(entry, item.value(), context);
    }
}
