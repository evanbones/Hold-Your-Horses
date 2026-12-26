package com.evandev.hold_your_horses.mixin;

import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {

    @ModifyReturnValue(method = "canSprint", at = @At("RETURN"))
    private boolean hold_your_horses$horsesGallop(boolean original) {
        return original || HorseMotion.hasPaces((Entity) (Object) this);
    }

    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void hold_your_horses$ridersDoNotPushPuller(Entity other, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (HitchedVehicle.isPulling(self, other) || HitchedVehicle.isPulling(other, self)) ci.cancel();
    }

    @Inject(method = "onPassengerTurned", at = @At("HEAD"))
    private void hold_your_horses$limitRiderView(Entity rider, CallbackInfo ci) {
        if ((Object) this instanceof AbstractHorse horse && HorseMotion.steersWithKeys(horse)) HorseMotion.limitView(rider, horse.yBodyRot);
    }
}
