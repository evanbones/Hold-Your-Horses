package com.evandev.hold_your_horses.config;

//? if fabric
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
//? if neoforge
//import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public class ConfigSync {

    public static void send(ServerPlayer player) {
        RidingRules rules = new RidingRules(ModConfig.get());
        //? if fabric {
        if (ServerPlayNetworking.canSend(player, RidingRules.TYPE)) ServerPlayNetworking.send(player, rules);
        //?} else
        //if (player.connection.hasChannel(RidingRules.TYPE)) PacketDistributor.sendToPlayer(player, rules);
    }

    public static void sendToAll(@Nullable MinecraftServer server) {
        if (server != null) server.execute(() -> server.getPlayerList().getPlayers().forEach(ConfigSync::send));
    }
}
