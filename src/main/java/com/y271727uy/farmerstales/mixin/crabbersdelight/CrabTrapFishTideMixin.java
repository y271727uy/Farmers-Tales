package com.y271727uy.farmerstales.mixin.crabbersdelight;

import com.y271727uy.farmerstales.gameplay.special_event.seasonal.SeasonalEvents;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Doubles Crabber's Delight crab trap catches on Fish Tide.
 *
 * <p>The trap shrinks its bait once per inserted loot stack, so the catch is doubled by growing each
 * stack instead of adding copies: bait use stays the same as on a normal day.
 */
@Pseudo
@Mixin(targets = "alabaster.crabbersdelight.common.block.entity.CrabTrapBlockEntity", remap = false)
public abstract class CrabTrapFishTideMixin {
    @ModifyArg(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lalabaster/crabbersdelight/common/block/entity/inventory/CrabTrapItemHandler;addItemsAndShrinkBait(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Ljava/util/List;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/util/RandomSource;)V"
            ),
            index = 2,
            require = 0
    )
    private static List<ItemStack> farmerstales$fishTideCatch(Level level, BlockPos pos, List<ItemStack> loot,
                                                             ItemStack bait, RandomSource random) {
        if (!(level instanceof ServerLevel serverLevel)) return loot;
        int multiplier = SeasonalEvents.crabTrapMultiplier(serverLevel);
        if (multiplier <= 1) return loot;
        for (ItemStack stack : loot) {
            if (!stack.isEmpty()) stack.setCount(stack.getCount() * multiplier);
        }
        return loot;
    }
}
