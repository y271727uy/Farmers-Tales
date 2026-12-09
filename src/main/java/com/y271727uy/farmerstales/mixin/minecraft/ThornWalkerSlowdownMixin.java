package com.y271727uy.farmerstales.mixin.minecraft;

import com.y271727uy.farmerstales.gameplay.enchanted.ThornWalker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Thorny plants call makeStuckInBlock to slow entities; Thorn Walker boots skip it. */
@Mixin(Entity.class)
public abstract class ThornWalkerSlowdownMixin {
    @Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true)
    private void farmerstales$thornWalkerNoSlowdown(BlockState state, Vec3 motionMultiplier, CallbackInfo ci) {
        if ((Object) this instanceof LivingEntity living
                && ThornWalker.isThornyPlant(state)
                && ThornWalker.hasThornWalker(living)) {
            ci.cancel();
        }
    }
}
