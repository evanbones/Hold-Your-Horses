package com.evandev.hold_your_horses.mixin;

import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleHitch;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class MobMixin {

    @Inject(method = "serverAiStep", at = @At("TAIL"))
    private void hold_your_horses$steerFromVehicle(CallbackInfo ci) {
        if (!((Object) this instanceof AbstractHorse horse)) return;
        HitchedVehicle vehicle = VehicleHitch.vehicleOf(horse);
        if (vehicle != null) vehicle.steer(horse);
    }
}
