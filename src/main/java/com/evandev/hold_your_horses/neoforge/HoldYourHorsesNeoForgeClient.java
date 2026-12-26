package com.evandev.hold_your_horses.neoforge;

//? if neoforge {
/*import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.Platform;
import com.evandev.hold_your_horses.client.render.VehicleModels;
import com.evandev.hold_your_horses.client.render.VehicleRenderer;
import com.evandev.hold_your_horses.config.ConfigScreen;
import com.evandev.hold_your_horses.config.ModConfig;
import com.evandev.hold_your_horses.entity.VehicleKind;
//? if >=26.4 {
/^import com.evandev.hold_your_horses.entity.HitchedVehicle;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.neoforge.registries.RegisterEvent;
^///?}
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class HoldYourHorsesNeoForgeClient {

    public HoldYourHorsesNeoForgeClient(IEventBus eventBus, ModContainer container) {
        eventBus.addListener(this::registerLayers);
        eventBus.addListener(this::registerRenderers);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ModConfig.useServerRules(null));
        if (Platform.isModLoaded("yet_another_config_lib_v3")) {
            container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> ConfigScreen.create(parent));
        }
    }

    private void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (VehicleKind kind : VehicleKind.values()) event.registerLayerDefinition(VehicleModels.layer(kind), () -> VehicleModels.create(kind));
    }

    //? if >=26.4 {
    /^private void registerRenderers(RegisterEvent event) {
        for (VehicleKind kind : VehicleKind.values()) {
            event.register(ClientRegistries.ENTITY_RENDERER, Constants.id(kind.id), () -> (EntityRendererProvider<HitchedVehicle>) context -> new VehicleRenderer(context, kind));
        }
    }
    ^///?} else {
    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (VehicleKind kind : VehicleKind.values()) {
            event.registerEntityRenderer(ModRegistry.ENTITIES.get(kind).get(), context -> new VehicleRenderer(context, kind));
        }
    }
    //?}
}
*///?}
