package com.evandev.hold_your_horses.mixin.compat.notenoughanimations;

//? if <26.1 {
import com.evandev.hold_your_horses.config.ModConfig;
import com.evandev.hold_your_horses.horse.HorseGait;
import com.evandev.hold_your_horses.client.horse.ReinSway;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "dev.tr7zw.notenoughanimations.animations.fullbody.HorseAnimation", remap = false)
public class HorseAnimationMixin {

    @WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;cos(F)F", remap = true), require = 0)
    private float hold_your_horses$followGait(float angle, Operation<Float> original, @Local(argsOnly = true) AbstractClientPlayer rider, @Local HumanoidArm arm) {
        if (!(rider.getVehicle() instanceof AbstractHorse horse) || !HorseGait.isEnabled(horse) || !ModConfig.get().headMovement) return original.call(angle);
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        ReinSway.hold(arm, HorseGait.of(horse).pose(partialTick).reinSway());
        return 0.0F;
    }
}
//?}
