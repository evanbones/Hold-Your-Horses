package com.evandev.hold_your_horses.mixin.client;

import com.evandev.hold_your_horses.client.horse.HorseTilt;
//? if >=26.1
//import com.evandev.hold_your_horses.client.horse.HorseTiltHolder;
import com.evandev.hold_your_horses.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
//? if >=26.1 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    //? if >=26.1 {
    /*@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void hold_your_horses$extractTilt(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        HorseTilt horse = entity instanceof AbstractHorse mount ? HorseTilt.of(mount, partialTick) : null;
        ((HorseTiltHolder) state).hold_your_horses$set(horse, HorseTilt.Rider.of(entity, partialTick));
    }

    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void hold_your_horses$tiltHorse(LivingEntityRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
        HorseTilt tilt = ((HorseTiltHolder) state).hold_your_horses$horse();
        if (tilt != null) tilt.apply(poseStack);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void hold_your_horses$tiltRider(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        HorseTilt.Rider tilt = ((HorseTiltHolder) state).hold_your_horses$rider();
        if (tilt != null) tilt.apply(poseStack);
    }

    @ModifyExpressionValue(method = "solveBodyRot", at = @At(value = "CONSTANT", args = "floatValue=0.2F"))
    private static float hold_your_horses$keepRiderAstride(float twist, @Local(argsOnly = true) LivingEntity rider) {
        return HorseMotion.steersWithKeys(rider.getVehicle()) ? 0.0F : twist;
    }
    *///?} else {
    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void hold_your_horses$tiltHorse(LivingEntity entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale, CallbackInfo ci) {
        HorseTilt tilt = entity instanceof AbstractHorse horse ? HorseTilt.of(horse, partialTick) : null;
        if (tilt != null) tilt.apply(poseStack);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void hold_your_horses$tiltRider(LivingEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        HorseTilt.Rider tilt = HorseTilt.Rider.of(entity, partialTick);
        if (tilt != null) tilt.apply(poseStack);
    }

    @ModifyExpressionValue(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "CONSTANT", args = "floatValue=0.2F"))
    private float hold_your_horses$keepRiderAstride(float twist, @Local(argsOnly = true) LivingEntity rider) {
        return HorseMotion.steersWithKeys(rider.getVehicle()) ? 0.0F : twist;
    }
    //?}
}
