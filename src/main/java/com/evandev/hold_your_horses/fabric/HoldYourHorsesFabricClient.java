package com.evandev.hold_your_horses.fabric;

//? if fabric {
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.client.render.VehicleModels;
import com.evandev.hold_your_horses.client.render.VehicleRenderer;
import com.evandev.hold_your_horses.config.ModConfig;
import com.evandev.hold_your_horses.config.RidingRules;
import com.evandev.hold_your_horses.entity.VehicleKind;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if >=26.4 {
/*import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?}
//? if >=26.1 {
//import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
//?} else
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;

public class HoldYourHorsesFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RidingRules.TYPE, (rules, context) -> {
            if (!context.client().hasSingleplayerServer()) ModConfig.useServerRules(rules);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> ModConfig.useServerRules(null));

        for (VehicleKind kind : VehicleKind.values()) {
            //? if >=26.1 {
            //ModelLayerRegistry.registerModelLayer(VehicleModels.layer(kind), () -> VehicleModels.create(kind));
            //?} else
            EntityModelLayerRegistry.registerModelLayer(VehicleModels.layer(kind), () -> VehicleModels.create(kind));

            //? if >=26.4 {
            //Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Constants.id(kind.id), (EntityRendererProvider<HitchedVehicle>) context -> new VehicleRenderer(context, kind));
            //?} else
            EntityRendererRegistry.register(ModRegistry.ENTITIES.get(kind).get(), context -> new VehicleRenderer(context, kind));
        }
    }
}
//?}
