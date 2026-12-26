package com.evandev.hold_your_horses.api;

import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleHitch;
import com.evandev.hold_your_horses.horse.HorseMotion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.jetbrains.annotations.Nullable;

/**
 * Entry point for other mods that want to work with carts, wagons, plows and the horses pulling them.
 * <p>
 * Everything here is safe to call from either side unless its documentation says otherwise.
 */
public final class HoldYourHorsesApi {

    /**
     * Checks whether a horse could be hitched to a vehicle right now.
     *
     * @param horse the horse to check
     * @return {@code true} if the horse is in the {@code hold_your_horses:pulls_vehicles} entity tag, tamed, grown up,
     * alive and not already pulling something
     */
    public static boolean canPull(AbstractHorse horse) {
        return HitchedVehicle.canPull(horse);
    }

    /**
     * Gets the vehicle a horse is pulling.
     *
     * @param horse the horse to look up
     * @return the vehicle hitched to the horse, or {@code null} if it is not pulling one
     */
    @Nullable
    public static HitchedVehicle getVehicle(AbstractHorse horse) {
        return VehicleHitch.vehicleOf(horse);
    }

    /**
     * Gets the horse pulling a vehicle.
     *
     * @param vehicle the vehicle to look up
     * @return the horse the vehicle is hitched to, or {@code null} if it is parked or its horse is not loaded
     */
    @Nullable
    public static AbstractHorse getPuller(HitchedVehicle vehicle) {
        return vehicle.puller();
    }

    /**
     * Hitches a vehicle to a horse. Does nothing if the horse cannot pull or the vehicle is already hitched.
     * <p>
     * Only call this on the server.
     *
     * @param vehicle the vehicle to hitch
     * @param horse   the horse that should pull it
     * @return {@code true} if the vehicle is now hitched to the horse
     */
    public static boolean hitch(HitchedVehicle vehicle, AbstractHorse horse) {
        if (vehicle.isHitched() || !canPull(horse)) return false;
        vehicle.hitch(horse);
        return true;
    }

    /**
     * Unhitches a vehicle from its horse and leaves it parked where it stands.
     * <p>
     * Only call this on the server.
     *
     * @param vehicle the vehicle to unhitch
     */
    public static void unhitch(HitchedVehicle vehicle) {
        vehicle.unhitch();
    }

    /**
     * Checks whether an entity is steered with the realistic horse controls, where left and right turn the horse and
     * looking around does not.
     *
     * @param entity the entity to check
     * @return {@code true} if steering with left and right is enabled and applies to this entity
     */
    public static boolean hasRealisticRiding(Entity entity) {
        return HorseMotion.steersWithKeys(entity);
    }
}
