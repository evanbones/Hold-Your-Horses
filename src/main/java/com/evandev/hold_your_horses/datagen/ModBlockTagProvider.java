package com.evandev.hold_your_horses.datagen;

//? if fabric {
import com.evandev.hold_your_horses.ModTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends FabricTagProvider.BlockTagProvider {
    private static final List<String> PLOWABLE = List.of("grass_block", "dirt", "coarse_dirt", "rooted_dirt", "dirt_path", "podzol", "mycelium");
    private static final List<String> CLEARED = List.of("short_grass", "fern", "tall_grass", "large_fern", "dead_bush");
    private static final List<String> NEWER_CLEARED = List.of("bush", "leaf_litter", "short_dry_grass", "tall_dry_grass", "firefly_bush", "wildflowers");

    public ModBlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        //? if >=26.1 {
        /*var plowable = builder(ModTags.Blocks.PLOWABLE);
        var cleared = builder(ModTags.Blocks.CLEARED_BY_PLOW);
        *///?} else {
        var plowable = getOrCreateTagBuilder(ModTags.Blocks.PLOWABLE);
        var cleared = getOrCreateTagBuilder(ModTags.Blocks.CLEARED_BY_PLOW);
        //?}
        PLOWABLE.forEach(name -> plowable.add(key(name)));
        CLEARED.forEach(name -> cleared.add(key(name)));
        cleared.forceAddTag(BlockTags.FLOWERS);
        NEWER_CLEARED.forEach(name -> cleared.addOptional(key(name)));
    }

    private static ResourceKey<Block> key(String name) {
        return ResourceKey.create(Registries.BLOCK, ResourceLocation.withDefaultNamespace(name));
    }
}
//?}
