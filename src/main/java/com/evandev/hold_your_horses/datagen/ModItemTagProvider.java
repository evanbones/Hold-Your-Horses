package com.evandev.hold_your_horses.datagen;

//? if fabric {
import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.ModTags;
import com.evandev.hold_your_horses.entity.VehicleKind;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends FabricTagProvider.ItemTagProvider {

    public ModItemTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (VehicleKind kind : VehicleKind.values()) {
            //? if >=26.1 {
            //var vehicles = builder(ModTags.Items.vehicles(kind));
            //?} else
            var vehicles = getOrCreateTagBuilder(ModTags.Items.vehicles(kind));
            for (String wood : ModRegistry.WOODS) vehicles.add(key(Constants.id(wood + "_" + kind.id)));
        }

        //? if >=26.1 {
        //var chests = builder(ModTags.Items.VEHICLE_CHESTS);
        //?} else
        var chests = getOrCreateTagBuilder(ModTags.Items.VEHICLE_CHESTS);
        for (String chest : List.of("chest", "trapped_chest", "barrel")) chests.add(key(ResourceLocation.withDefaultNamespace(chest)));
        for (String tag : List.of("chests", "barrels")) chests.addOptionalTag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", tag)));
    }

    private static ResourceKey<Item> key(ResourceLocation id) {
        return ResourceKey.create(Registries.ITEM, id);
    }
}
//?}
