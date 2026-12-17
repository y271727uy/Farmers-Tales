package com.y271727uy.farmerstales.mixin.sereneseasons;

import com.y271727uy.farmerstales.gameplay.special_event.seasonal.SeasonalEvent;
import com.y271727uy.farmerstales.gameplay.special_event.seasonal.SeasonalEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "sereneseasons.init.ModFertility", remap = false)
public abstract class WarmCurrentMixin {
    // Natural growth and bonemeal both consult this seasonal check.
    @Inject(method = "isCropFertile", at = @At("HEAD"), cancellable = true)
    private static void farmerstales$allowWarmCurrentGrowth(String crop, Level level, BlockPos pos,
                                                            CallbackInfoReturnable<Boolean> cir) {
        if (level instanceof ServerLevel server && SeasonalEvents.isActive(server, SeasonalEvent.WARM_CURRENT)) {
            cir.setReturnValue(true);
        }
    }
}
