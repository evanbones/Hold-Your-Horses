package com.evandev.hold_your_horses.mixin.compat.servercore;

import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "me.wesley1808.servercore.common.activation_range.ActivationRange", remap = false)
public class ActivationRangeMixin {

    @ModifyReturnValue(method = "shouldTick", at = @At("RETURN"), require = 0)
    private static boolean hold_your_horses$tickOccupiedVehicles(boolean original, @Local(argsOnly = true) Entity entity) {
        return original || HitchedVehicle.isInUse(entity);
    }
}
