package com.evandev.hold_your_horses.mixin.client;

import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Shadow
    protected abstract void sendIsSprintingIfNeeded();

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;jumpableVehicle()Lnet/minecraft/world/entity/PlayerRideableJumping;"))
    private PlayerRideableJumping hold_your_horses$rearInsteadOfCharging(PlayerRideableJumping mount) {
        if (!(mount instanceof AbstractHorse horse) || !HorseMotion.rearsOnCommand(horse)) return mount;
        return HorseMotion.of(horse).wouldRear(horse, (LocalPlayer) (Object) this) ? null : mount;
    }

    @ModifyReturnValue(method = "vehicleCanSprint", at = @At("RETURN"))
    private boolean hold_your_horses$driverGallops(boolean original, Entity vehicle) {
        return original || vehicle instanceof HitchedVehicle hitched && hitched.canSprint() && hitched.isDriver((Entity) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hold_your_horses$tellServerDriverGallops(CallbackInfo ci) {
        if (((Entity) (Object) this).getVehicle() instanceof HitchedVehicle) sendIsSprintingIfNeeded();
    }
}
