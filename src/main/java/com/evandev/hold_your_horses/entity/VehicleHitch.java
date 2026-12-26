package com.evandev.hold_your_horses.entity;

import com.evandev.hold_your_horses.horse.HorseMotionHolder;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class VehicleHitch {
    @Nullable
    private HitchedVehicle vehicle;

    @Nullable
    public static HitchedVehicle vehicleOf(Entity puller) {
        if (!(puller instanceof HorseMotionHolder holder)) return null;
        VehicleHitch hitch = holder.hold_your_horses$hitch();
        if (hitch.vehicle != null && (hitch.vehicle.isRemoved() || hitch.vehicle.level() != puller.level())) hitch.vehicle = null;
        return hitch.vehicle;
    }

    public static void set(Entity puller, @Nullable HitchedVehicle vehicle) {
        if (puller instanceof HorseMotionHolder holder) holder.hold_your_horses$hitch().vehicle = vehicle;
    }
}
