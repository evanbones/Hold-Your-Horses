package com.evandev.hold_your_horses.neoforge;

//? if neoforge {
/*import com.evandev.hold_your_horses.CommonClass;
import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.config.ConfigSync;
import com.evandev.hold_your_horses.config.ModConfig;
import com.evandev.hold_your_horses.config.RidingRules;
import com.evandev.hold_your_horses.horse.StaticHorseStats;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Constants.MOD_ID)
public class HoldYourHorsesNeoForge {

    public HoldYourHorsesNeoForge(IEventBus eventBus) {
        DeferredRegister<DataComponentType<?>> components = DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.MOD_ID);
        DeferredRegister<EntityType<?>> entities = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, Constants.MOD_ID);
        DeferredRegister<Item> items = DeferredRegister.create(BuiltInRegistries.ITEM, Constants.MOD_ID);
        ModRegistry.ENTITIES.forEach((kind, type) -> entities.register(kind.id, type));
        ModRegistry.ITEMS.forEach(items::register);
        components.register("plow_tool", () -> ModRegistry.PLOW_TOOL);
        components.register(eventBus);
        entities.register(eventBus);
        items.register(eventBus);

        eventBus.addListener(this::addToCreativeTab);
        eventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(this::onEntityJoined);

        CommonClass.init();
    }

    private void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) ModRegistry.ITEMS.values().forEach(item -> event.accept(item.get().getDefaultInstance()));
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(RidingRules.TYPE, RidingRules.CODEC, (rules, context) -> {
            if (!context.connection().isMemoryConnection()) ModConfig.useServerRules(rules);
        });
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ConfigSync.send(player);
    }

    private void onEntityJoined(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) StaticHorseStats.onEntityLoaded(event.getEntity());
    }
}
*///?}
