package com.evandev.hold_your_horses.mixin.client;

//? if >=26.1 {
/*import com.evandev.hold_your_horses.client.horse.HorseTilt;
import com.evandev.hold_your_horses.client.horse.HorseTiltHolder;
import com.evandev.hold_your_horses.horse.HorseGait;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractEquineModel.class)
public class HorseModelMixin {
    @Shadow
    @Final
    protected ModelPart body;
    @Shadow
    @Final
    protected ModelPart headParts;
    @Shadow
    @Final
    protected ModelPart rightHindLeg;
    @Shadow
    @Final
    protected ModelPart leftHindLeg;
    @Shadow
    @Final
    protected ModelPart rightFrontLeg;
    @Shadow
    @Final
    protected ModelPart leftFrontLeg;
    @Shadow
    @Final
    private ModelPart tail;
    @Unique
    private boolean hold_your_horses$legsOnBody;

    @Inject(method = "<init>(Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;)V", at = @At("TAIL"))
    private void hold_your_horses$rememberNesting(CallbackInfo ci) {
        hold_your_horses$legsOnBody = true;
    }

    @ModifyExpressionValue(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/EquineRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/EquineRenderState;walkAnimationSpeed:F", opcode = Opcodes.GETFIELD))
    private float hold_your_horses$dropVanillaSwing(float speed, @Local(argsOnly = true) EquineRenderState state) {
        HorseTilt tilt = ((HorseTiltHolder) state).hold_your_horses$horse();
        return tilt != null ? speed * tilt.pose().vanillaSwing() : speed;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/EquineRenderState;)V", at = @At("TAIL"))
    private void hold_your_horses$poseGait(EquineRenderState state, CallbackInfo ci) {
        HorseTilt tilt = ((HorseTiltHolder) state).hold_your_horses$horse();
        if (tilt == null) return;
        HorseGait.Pose pose = tilt.pose();
        float size = state.isBaby ? 0.5F : 1.0F;
        float weight = 1.0F - state.standAnimation;
        float lift = pose.bodyLift() * weight * size;
        float pitch = state.isBaby ? 0.0F : pose.bodyPitch() * weight;
        float carried = hold_your_horses$legsOnBody ? 0.0F : lift;
        float frontLift = carried - Math.min(0.0F, 15.0F * pitch);

        hold_your_horses$poseLeg(leftHindLeg, pose, HorseGait.LEFT_HIND, weight, size, carried);
        hold_your_horses$poseLeg(rightHindLeg, pose, HorseGait.RIGHT_HIND, weight, size, carried);
        hold_your_horses$poseLeg(leftFrontLeg, pose, HorseGait.LEFT_FRONT, weight, size, frontLift);
        hold_your_horses$poseLeg(rightFrontLeg, pose, HorseGait.RIGHT_FRONT, weight, size, frontLift);

        float neck = weight * (1.0F - state.eatAnimation);
        body.xRot += pitch;
        body.y -= lift;
        headParts.y += 17.0F * pitch - carried;
        headParts.xRot += pose.neckPitch() * neck;
        headParts.yRot += pose.neckYaw() * neck;
        float stream = pose.tailStream();
        tail.xRot += stream * 0.75F;
        tail.y += stream * size;
        tail.z += stream * 2.0F * size;
        tail.yRot += pose.tailSway();
    }

    @Unique
    private static void hold_your_horses$poseLeg(ModelPart leg, HorseGait.Pose pose, int index, float weight, float size, float lift) {
        leg.zRot = pose.legSpread(index) * weight;
        leg.xRot += pose.legSwing(index) * weight;
        leg.y -= pose.legLift(index) * weight * size + lift;
    }
}
*///?} else {
import com.evandev.hold_your_horses.horse.HorseGait;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HorseModel.class)
public class HorseModelMixin {
    @Shadow
    @Final
    protected ModelPart body;
    @Shadow
    @Final
    protected ModelPart headParts;
    @Shadow
    @Final
    private ModelPart rightHindLeg;
    @Shadow
    @Final
    private ModelPart leftHindLeg;
    @Shadow
    @Final
    private ModelPart rightFrontLeg;
    @Shadow
    @Final
    private ModelPart leftFrontLeg;
    @Shadow
    @Final
    private ModelPart rightHindBabyLeg;
    @Shadow
    @Final
    private ModelPart leftHindBabyLeg;
    @Shadow
    @Final
    private ModelPart rightFrontBabyLeg;
    @Shadow
    @Final
    private ModelPart leftFrontBabyLeg;
    @Shadow
    @Final
    private ModelPart tail;
    @Unique
    private float hold_your_horses$bodyLift;
    @Unique
    private float hold_your_horses$hindLegY;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void hold_your_horses$rememberHindLegs(ModelPart root, CallbackInfo ci) {
        hold_your_horses$hindLegY = leftHindLeg.y;
    }

    @ModifyVariable(method = "prepareMobModel(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;FFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float hold_your_horses$dropVanillaSwing(float swing, AbstractHorse horse, float limbSwing, float limbSwingAmount, float partialTick) {
        return HorseGait.isEnabled(horse) ? swing * HorseGait.of(horse).pose(partialTick).vanillaSwing() : swing;
    }

    @Inject(method = "prepareMobModel(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;FFF)V", at = @At("TAIL"))
    private void hold_your_horses$poseGait(AbstractHorse horse, float limbSwing, float limbSwingAmount, float partialTick, CallbackInfo ci) {
        boolean enabled = HorseGait.isEnabled(horse) && horse.isAlive();
        HorseGait.Pose pose = enabled ? HorseGait.of(horse).pose(partialTick) : null;
        float weight = enabled ? 1.0F - horse.getStandAnim(partialTick) : 0.0F;
        float lift = enabled ? pose.bodyLift() * weight : 0.0F;
        float pitch = enabled ? pose.bodyPitch() * weight : 0.0F;
        float frontLift = lift - Math.min(0.0F, 15.0F * pitch);

        leftHindLeg.y = hold_your_horses$hindLegY;
        rightHindLeg.y = hold_your_horses$hindLegY;
        leftHindBabyLeg.y = hold_your_horses$hindLegY;
        rightHindBabyLeg.y = hold_your_horses$hindLegY;
        hold_your_horses$poseLeg(leftHindLeg, leftHindBabyLeg, pose, HorseGait.LEFT_HIND, weight, lift);
        hold_your_horses$poseLeg(rightHindLeg, rightHindBabyLeg, pose, HorseGait.RIGHT_HIND, weight, lift);
        hold_your_horses$poseLeg(leftFrontLeg, leftFrontBabyLeg, pose, HorseGait.LEFT_FRONT, weight, frontLift);
        hold_your_horses$poseLeg(rightFrontLeg, rightFrontBabyLeg, pose, HorseGait.RIGHT_FRONT, weight, frontLift);
        hold_your_horses$bodyLift = lift;
        if (!enabled) return;

        float neck = weight * (1.0F - horse.getEatAnim(partialTick));
        body.xRot += pitch;
        headParts.y += 17.0F * pitch - lift;
        headParts.xRot += pose.neckPitch() * neck;
        headParts.yRot += pose.neckYaw() * neck;
        float stream = pose.tailStream();
        tail.xRot += stream * 0.75F;
        tail.y += stream;
        tail.z += stream * 2.0F;
        tail.yRot += pose.tailSway();
    }

    @Unique
    private static void hold_your_horses$poseLeg(ModelPart leg, ModelPart babyLeg, HorseGait.Pose pose, int index, float weight, float lift) {
        leg.zRot = pose == null ? 0.0F : pose.legSpread(index) * weight;
        babyLeg.zRot = leg.zRot;
        if (pose == null) return;
        leg.xRot += pose.legSwing(index) * weight;
        leg.y -= pose.legLift(index) * weight + lift;
        babyLeg.xRot = leg.xRot;
        babyLeg.y = leg.y;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;FFFFF)V", at = @At("TAIL"))
    private void hold_your_horses$liftBody(AbstractHorse horse, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, CallbackInfo ci) {
        body.y -= hold_your_horses$bodyLift;
    }
}
//?}
