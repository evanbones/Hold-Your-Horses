package com.evandev.hold_your_horses.compat.everycomp;

//? if everycomp {
import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.ModTags;
import com.evandev.hold_your_horses.entity.VehicleKind;
import com.evandev.hold_your_horses.item.VehicleItem;
import net.mehvahdjukaar.every_compat.api.ItemOnlyEntrySet;
import net.mehvahdjukaar.every_compat.api.PaletteStrategies;
import net.mehvahdjukaar.every_compat.api.PaletteStrategy;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.moonlight.api.resources.BlockTypeResTransformer;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
//? if >=26.1
//import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class HoldYourHorsesEveryCompat extends SimpleModule {
    private static final PaletteStrategy SHADED_PLANKS = PaletteStrategies.registerCached((wood, manager) ->
            PaletteStrategies.makePaletteFromChild(wood, manager, "planks", null, palette -> {
                palette.increaseDown();
                palette.increaseDown();
            }));

    public HoldYourHorsesEveryCompat() {
        super(Constants.MOD_ID, "hyh", Constants.MOD_ID);
        for (VehicleKind kind : VehicleKind.values()) {
            addEntry(ItemOnlyEntrySet.builder(WoodType.class, kind.id, () -> ModRegistry.defaultItem(kind), () -> VanillaWoodTypes.OAK,
                            //? if >=26.1 {
                            //(wood, properties) -> create(kind, wood, properties)
                            //?} else
                            wood -> create(kind, wood, new Item.Properties())
                    )
                    .addTextureM(modRes("item/oak_" + kind.id), modRes("item/" + kind.id + "_mask"), SHADED_PLANKS)
                    .addTextureM(modRes("entity/vehicle/oak_" + kind.id), modRes("entity/vehicle/" + kind.id + "_mask"), PaletteStrategies.PLANKS_STANDARD)
                    .addTag(ModTags.Items.vehicles(kind), Registries.ITEM)
                    .addRecipe(modRes("oak_" + kind.id))
                    //? if >=26.1 {
                    //.setTab(() -> BuiltInRegistries.CREATIVE_MODE_TAB.getValue(CreativeModeTabs.TOOLS_AND_UTILITIES))
                    //?} else
                    .setTabKey(CreativeModeTabs.TOOLS_AND_UTILITIES)
                    .build());
        }
    }

    private VehicleItem create(VehicleKind kind, WoodType wood, Item.Properties properties) {
        ResourceLocation id = makeMyRes(shortenedId() + "/" + wood.getNamespace() + "/" + wood.getTypeName() + "_" + kind.id);
        String texture = BlockTypeResTransformer.replaceTypeNoNamespace("entity/vehicle/oak_" + kind.id, wood, id, "oak");
        return new VehicleItem(kind, id.withPath("textures/" + texture + ".png"), properties);
    }
}
//?}
