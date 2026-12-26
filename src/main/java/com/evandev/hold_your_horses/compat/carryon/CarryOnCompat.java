package com.evandev.hold_your_horses.compat.carryon;

import com.evandev.hold_your_horses.Platform;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class CarryOnCompat {
    private static final boolean LOADED = Platform.isModLoaded("carryon");

    public static boolean isCarrying(Player player) {
        return LOADED && CarryOnBridge.isCarrying(player);
    }

    public static boolean isCarryingBlock(Player player) {
        return LOADED && CarryOnBridge.isCarryingBlock(player);
    }

    public static void placeInVehicle(ServerPlayer player, HitchedVehicle vehicle) {
        if (LOADED) CarryOnBridge.placeInVehicle(player, vehicle);
    }

    public static boolean takeFromVehicle(ServerPlayer player, HitchedVehicle vehicle, int slot) {
        return LOADED && CarryOnBridge.takeFromVehicle(player, vehicle, slot);
    }
}
