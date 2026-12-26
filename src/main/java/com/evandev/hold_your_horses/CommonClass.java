package com.evandev.hold_your_horses;

import com.evandev.hold_your_horses.config.ModConfig;
//? if everycomp && <26.1 {
import com.evandev.hold_your_horses.compat.everycomp.HoldYourHorsesEveryCompat;
import net.mehvahdjukaar.every_compat.api.EveryCompatAPI;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

public class CommonClass {

    public static void init() {
        ModConfig.load();
        //? if everycomp && <26.1 {
        if (Platform.isModLoaded("everycomp")) EveryCompatRegistry.register();
        //?}
    }

    public static InteractionResult success(boolean client) {
        //? if >=26.1 {
        //return InteractionResult.SUCCESS;
        //?} else
        return InteractionResult.sidedSuccess(client);
    }

    public static void actionBar(Player player, Component message) {
        //? if >=26.1 {
        //player.sendOverlayMessage(message);
        //?} else
        player.displayClientMessage(message, true);
    }

    //? if everycomp && <26.1 {
    private static class EveryCompatRegistry {
        static void register() {
            EveryCompatAPI.registerModule(new HoldYourHorsesEveryCompat());
        }
    }
    //?}
}
