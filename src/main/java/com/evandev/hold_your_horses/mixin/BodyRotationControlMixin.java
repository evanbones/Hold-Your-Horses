package com.evandev.hold_your_horses.mixin;

import com.evandev.hold_your_horses.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BodyRotationControl.class)
public abstract class BodyRotationControlMixin {
    @Shadow
    @Final
    private Mob mob;

    @Shadow
    protected abstract boolean isMoving();

    @WrapMethod(method = "clientTick")
    private void hold_your_horses$horsesStandStill(Operation<Void> original) {
        if (isMoving() || !HorseMotion.bodyFollowsGradually(mob)) {
            original.call();
            return;
        }
        mob.yBodyRot = Mth.approachDegrees(mob.yBodyRot + 0.0F, mob.getYRot(), HorseMotion.IDLE_TURN_SPEED);
        mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.yBodyRot, mob.getMaxHeadYRot());
    }
}
