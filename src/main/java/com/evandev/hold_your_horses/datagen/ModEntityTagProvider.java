package com.evandev.hold_your_horses.datagen;

//? if fabric {
import com.evandev.hold_your_horses.ModTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModEntityTagProvider extends FabricTagProvider<EntityType<?>> {

    public ModEntityTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Registries.ENTITY_TYPE, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (TagKey<EntityType<?>> tag : List.of(ModTags.EntityTypes.PULLS_VEHICLES, ModTags.EntityTypes.STATIC_HORSE_STATS)) {
            //? if >=26.1 {
            //var animals = builder(tag);
            //?} else
            var animals = getOrCreateTagBuilder(tag);
            for (String name : List.of("horse", "donkey", "mule")) animals.add(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.withDefaultNamespace(name)));
        }
    }
}
//?}
