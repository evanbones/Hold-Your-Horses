package com.evandev.hold_your_horses.datagen;

//? if fabric {
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.entity.VehicleKind;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
//? if >=26.1
//import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
//? if >=26.3 {
/*import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
    private static final TagKey<Item> IRON_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/iron"));

    public ModRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    //? if >=26.3 {
    /*@Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                for (VehicleKind kind : VehicleKind.values()) {
                    for (String wood : ModRegistry.WOODS) {
                        pattern(kind, wood, shaped(RecipeCategory.TOOLS, result(kind, wood))).unlockedBy("has_iron_ingot", has(IRON_INGOTS)).save(output);
                    }
                }
            }
        };
    }
    *///?} else if >=26.1 {
    /*@Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput exporter) {
        return new RecipeProvider(registries, exporter) {
            @Override
            public void buildRecipes() {
                for (VehicleKind kind : VehicleKind.values()) {
                    for (String wood : ModRegistry.WOODS) {
                        pattern(kind, wood, shaped(RecipeCategory.TOOLS, result(kind, wood))).unlockedBy("has_iron_ingot", has(IRON_INGOTS)).save(output);
                    }
                }
            }
        };
    }
    *///?} else {
    @Override
    public void buildRecipes(RecipeOutput exporter) {
        for (VehicleKind kind : VehicleKind.values()) {
            for (String wood : ModRegistry.WOODS) {
                pattern(kind, wood, ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, result(kind, wood))).unlockedBy("has_iron_ingot", has(IRON_INGOTS)).save(exporter);
            }
        }
    }
    //?}

    private static Item result(VehicleKind kind, String wood) {
        return ModRegistry.ITEMS.get(wood + "_" + kind.id).get();
    }

    private static ShapedRecipeBuilder pattern(VehicleKind kind, String wood, ShapedRecipeBuilder recipe) {
        recipe.group(kind.id).define('P', ModRegistry.item(ResourceLocation.withDefaultNamespace(wood + "_planks"))).define('S', Items.STICK).define('I', IRON_INGOTS);
        return switch (kind) {
            case CART -> recipe.pattern("P P").pattern("PPP").pattern("SIS");
            case WAGON -> recipe.define('W', ItemTags.WOOL).pattern("WWW").pattern("PPP").pattern("SIS");
            case PLOW -> recipe.define('H', ItemTags.HOES).pattern("S S").pattern("PPP").pattern("IHI");
        };
    }

    @Override
    public String getName() {
        return "Hold Your Horses Recipes";
    }
}
//?}
