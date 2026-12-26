package com.evandev.hold_your_horses.mixin;

import com.evandev.hold_your_horses.horse.HorseGait;
import com.evandev.hold_your_horses.horse.HorseMotion;
import com.evandev.hold_your_horses.horse.HorseMotionHolder;
import com.evandev.hold_your_horses.horse.RiderInput;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleHitch;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorse.class)
public class AbstractHorseMixin implements HorseMotionHolder {
    @Shadow
    protected boolean getFlag(int flag) {
        throw new AssertionError();
    }

    @Unique
    private final HorseMotion hold_your_horses$motion = new HorseMotion();
    @Unique
    private final HorseGait hold_your_horses$gait = new HorseGait();
    @Unique
    private final VehicleHitch hold_your_horses$hitch = new VehicleHitch();

    @Override
    public HorseMotion hold_your_horses$motion() {
        return hold_your_horses$motion;
    }

    @Override
    public HorseGait hold_your_horses$gait() {
        return hold_your_horses$gait;
    }

    @Override
    public VehicleHitch hold_your_horses$hitch() {
        return hold_your_horses$hitch;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hold_your_horses$afterTick(CallbackInfo ci) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!horse.level().isClientSide() || horse.isControlledByLocalInstance()) hold_your_horses$tickRear(horse);
        if (horse.level().isClientSide()) hold_your_horses$gait.tick(horse);
        HitchedVehicle vehicle = VehicleHitch.vehicleOf(horse);
        if (vehicle != null) vehicle.onPullerTicked(horse);
    }

    @Unique
    private void hold_your_horses$tickRear(AbstractHorse horse) {
        boolean before = hold_your_horses$motion.isRearing();
        Player rider = HorseMotion.rearsOnCommand(horse) && horse.getControllingPassenger() instanceof Player player ? player : null;
        hold_your_horses$motion.tickRear(horse, rider);
        boolean rearing = hold_your_horses$motion.isRearing();
        if (rearing == before || horse.level().isClientSide()) return;
        HorseMotion.stand(horse, rearing);
        SoundEvent sound = horse.getAmbientStandSound();
        if (rearing && sound != null) horse.playSound(sound);
    }

    @ModifyReturnValue(method = "isStanding", at = @At("RETURN"))
    private boolean hold_your_horses$rearOnlyWhenAsked(boolean standing) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!HorseMotion.rearsOnCommand(horse) || !(horse.getControllingPassenger() instanceof Player rider)) return standing;
        return horse.level().isClientSide() && !rider.isLocalPlayer() ? getFlag(32) : hold_your_horses$motion.isRearing();
    }

    @WrapMethod(method = "standIfPossible")
    private void hold_your_horses$jumpWithoutRearing(Operation<Void> original) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!HorseMotion.rearsOnCommand(horse) || !(horse.getControllingPassenger() instanceof Player)) original.call();
    }

    @WrapOperation(method = "getPassengerAttachmentPoint", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 hold_your_horses$keepSeatOnBack(Vec3 seat, Vec3 shift, Operation<Vec3> original) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!HorseMotion.rearsOnCommand(horse)) return original.call(seat, shift);
        return original.call(seat, HorseMotion.rearedSeatShift(seat.y, horse.getStandAnim(1.0F)).yRot(-horse.getYRot() * Mth.DEG_TO_RAD));
    }

    @WrapOperation(method = "tickRidden", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;getRiddenRotation(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/phys/Vec2;"))
    private Vec2 hold_your_horses$turnGradually(AbstractHorse horse, LivingEntity rider, Operation<Vec2> original) {
        Vec2 wanted = original.call(horse, rider);
        boolean local = horse.isControlledByLocalInstance();
        if (local) hold_your_horses$motion.updatePace(horse, RiderInput.strafe(rider), RiderInput.forward(rider), rider.isSprinting());
        if (!HorseMotion.steersWithKeys(horse)) return wanted;
        return new Vec2(0.0F, local ? hold_your_horses$motion.steer(horse.getYRot(), RiderInput.strafe(rider)) : horse.getYRot());
    }

    @ModifyReturnValue(method = "getRiddenInput", at = @At("RETURN"))
    private Vec3 hold_your_horses$moveWhereFacing(Vec3 input, Player rider) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        boolean steered = HorseMotion.steersWithKeys(horse);
        if (input.equals(Vec3.ZERO) || !steered && !HorseMotion.hasPaces(horse)) return input;
        double sideways = steered ? 0.0 : input.x;
        return new Vec3(sideways, 0.0, HorseMotion.thrust(horse, RiderInput.forward(rider)));
    }

    @ModifyReturnValue(method = "getRiddenSpeed", at = @At("RETURN"))
    private float hold_your_horses$pace(float speed) {
        return HorseMotion.hasPaces((AbstractHorse) (Object) this) ? speed * hold_your_horses$motion.pace() : speed;
    }

    @WrapMethod(method = "doPlayerRide")
    private void hold_your_horses$faceForwardWhenMounted(Player player, Operation<Void> original) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        hold_your_horses$motion.stop();
        if (HorseMotion.steersWithKeys(horse)) player.setYRot(horse.getYRot());
        original.call(player);
    }

    @Inject(method = "positionRider", at = @At("TAIL"))
    private void hold_your_horses$carryRiderView(Entity passenger, Entity.MoveFunction callback, CallbackInfo ci) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!HorseMotion.steersWithKeys(horse)) return;
        float turned = passenger == horse.getControllingPassenger() ? hold_your_horses$motion.takeCarriedTurn() : 0.0F;
        HorseMotion.carryView(passenger, turned, horse.yBodyRot);
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;isVehicle()Z"))
    private boolean hold_your_horses$drivenHorsesDoNotGraze(boolean ridden) {
        if (ridden) return true;
        HitchedVehicle vehicle = VehicleHitch.vehicleOf((AbstractHorse) (Object) this);
        return vehicle != null && vehicle.hasDriver();
    }

    @ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;isVehicle()Z"))
    private boolean hold_your_horses$gallopSoundOnlyAtGallop(boolean ridden) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!ridden || !HorseMotion.hasPaces(horse)) return ridden;
        return horse.getControllingPassenger() instanceof Player rider && rider.isSprinting();
    }
}
