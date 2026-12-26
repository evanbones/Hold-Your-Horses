package com.evandev.hold_your_horses.datagen;

//? if fabric {
import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModRegistry;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.resources.model.sprite.Material;
*///?} else {
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
//?}
import net.minecraft.resources.ResourceLocation;

public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generator) {
    }

    @Override
    public void generateItemModels(ItemModelGenerators generator) {
        ModRegistry.ITEMS.forEach((name, item) -> {
            ResourceLocation texture = Constants.id("item/" + name);
            ResourceLocation location = ModelLocationUtils.getModelLocation(item.get());
            //? if >=26.1 {
            //generator.itemModelOutput.accept(item.get(), ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(location, TextureMapping.layer0(new Material(texture)), generator.modelOutput)));
            //?} else
            ModelTemplates.FLAT_ITEM.create(location, TextureMapping.layer0(texture), generator.output);
        });
    }
}
//?}
