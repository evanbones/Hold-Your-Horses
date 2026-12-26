package com.evandev.hold_your_horses.mixin;

import com.evandev.hold_your_horses.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MoveControl.class)
public class MoveControlMixin {
    @Shadow
    @Final
    protected Mob mob;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/control/MoveControl;rotlerp(FFF)F"))
    private float hold_your_horses$horsesTurnGradually(MoveControl control, float from, float to, float limit, Operation<Float> original) {
        return original.call(control, from, to, HorseMotion.wandersCalmly(mob) ? Math.min(limit, HorseMotion.WALK_TURN_SPEED) : limit);
    }
}
