package com.evandev.hold_your_horses.client.horse;

import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.horse.HorseGait;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public record HorseTilt(HorseGait.Pose pose, double balance) {
    private static final float MAX_LEAN = 6.0F;
    private static final float REAR_ANGLE = 45.0F;
    private static final float RIDER_CROUCH = 12.0F;
    private static final double BALANCE_HEIGHT = 0.7;

    @Nullable
    public static HorseTilt of(AbstractHorse horse, float partialTick) {
        if (!horse.isAlive() || !HorseGait.isEnabled(horse)) return null;
        return new HorseTilt(HorseGait.of(horse).pose(partialTick), horse.getBbHeight() * BALANCE_HEIGHT);
    }

    public void apply(PoseStack poseStack) {
        if (pose.lean() != 0.0F) poseStack.mulPose(Axis.ZP.rotationDegrees(-pose.lean() * MAX_LEAN));
        if (Math.abs(pose.tilt()) < 0.01F) return;
        poseStack.translate(0.0, balance, 0.0);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tilt()));
        poseStack.translate(0.0, -balance, 0.0);
    }

    public record Rider(@Nullable HorseTilt horse, Vec3 offset, double lift, double seat, float facing, float tilt) {

        @Nullable
        public static Rider of(LivingEntity rider, float partialTick) {
            double seat = rider.getAttachments().get(EntityAttachment.VEHICLE, 0, 0.0F).y;
            if (rider.getVehicle() instanceof HitchedVehicle vehicle) {
                float facing = 180.0F - Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot());
                return new Rider(null, Vec3.ZERO, 0.0, seat, facing, Mth.lerp(partialTick, vehicle.tiltO, vehicle.tilt));
            }
            if (!(rider.getVehicle() instanceof AbstractHorse horse)) return null;
            HorseTilt horseTilt = HorseTilt.of(horse, partialTick);
            if (horseTilt == null) return null;
            float rear = horse.getStandAnim(partialTick);
            Vec3 offset = horse.getPosition(partialTick).subtract(rider.getPosition(partialTick));
            float facing = 180.0F - Mth.rotLerp(partialTick, horse.yBodyRotO, horse.yBodyRot);
            double lift = horseTilt.pose.bodyLift() * (1.0F - rear) * horse.getScale() / 16.0F;
            return new Rider(horseTilt, offset, lift, seat, facing, rear * (REAR_ANGLE - RIDER_CROUCH));
        }

        public void apply(PoseStack poseStack) {
            if (horse != null) {
                poseStack.translate(offset.x, offset.y, offset.z);
                poseStack.mulPose(Axis.YP.rotationDegrees(facing));
                horse.apply(poseStack);
                poseStack.translate(0.0, lift, 0.0);
                poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
                poseStack.translate(-offset.x, -offset.y, -offset.z);
            }
            if (Math.abs(tilt) < 0.01F) return;
            poseStack.translate(0.0, seat, 0.0);
            poseStack.mulPose(Axis.YP.rotationDegrees(facing));
            poseStack.mulPose(Axis.XP.rotationDegrees(tilt));
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
            poseStack.translate(0.0, -seat, 0.0);
        }
    }
}
