package com.evandev.hold_your_horses.fabric;

//? if fabric {
import com.evandev.hold_your_horses.CommonClass;
import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.config.ConfigSync;
import com.evandev.hold_your_horses.config.RidingRules;
import com.evandev.hold_your_horses.horse.StaticHorseStats;
import net.fabricmc.api.ModInitializer;
//? if >=26.1 {
//import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
//?} else
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;

public class HoldYourHorsesFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.id("plow_tool"), ModRegistry.PLOW_TOOL);
        ModRegistry.ENTITIES.forEach((kind, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, Constants.id(kind.id), type.get()));
        ModRegistry.ITEMS.forEach((name, item) -> Registry.register(BuiltInRegistries.ITEM, Constants.id(name), item.get()));

        //? if >=26.1 {
        //CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(content -> ModRegistry.ITEMS.values().forEach(item -> content.accept(item.get().getDefaultInstance())));
        //?} else
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(content -> ModRegistry.ITEMS.values().forEach(item -> content.accept(item.get().getDefaultInstance())));

        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> StaticHorseStats.onEntityLoaded(entity));

        //? if >=26.1 {
        //PayloadTypeRegistry.clientboundPlay().register(RidingRules.TYPE, RidingRules.CODEC);
        //?} else
        PayloadTypeRegistry.playS2C().register(RidingRules.TYPE, RidingRules.CODEC);
        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) -> ConfigSync.send(listener.player));

        CommonClass.init();
    }
}
//?}
