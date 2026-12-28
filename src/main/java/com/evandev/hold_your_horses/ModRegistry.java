package com.evandev.hold_your_horses;

import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleKind;
import com.evandev.hold_your_horses.item.VehicleItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=26.1 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ModRegistry {
    public static final List<String> WOODS = List.of(
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry",
            //? if >=26.1
            //"pale_oak",
            //? if >=26.3
            //"poplar",
            "bamboo", "crimson", "warped"
    );
    public static final Map<String, Supplier<VehicleItem>> ITEMS = new LinkedHashMap<>();
    public static final Map<VehicleKind, Supplier<EntityType<HitchedVehicle>>> ENTITIES = new EnumMap<>(VehicleKind.class);

    public static final DataComponentType<ItemContainerContents> PLOW_TOOL = DataComponentType.<ItemContainerContents>builder()
            .persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC).cacheEncoding().build();

    static {
        for (VehicleKind kind : VehicleKind.values()) {
            ENTITIES.put(kind, memoize(() -> createEntity(kind)));
            for (String wood : WOODS) {
                String name = wood + "_" + kind.id;
                ITEMS.put(name, memoize(() -> createItem(kind, name)));
            }
        }
    }

    private static EntityType<HitchedVehicle> createEntity(VehicleKind kind) {
        EntityType.Builder<HitchedVehicle> builder = EntityType.Builder.<HitchedVehicle>of((type, level) -> new HitchedVehicle(type, level, kind), MobCategory.MISC)
                .sized(kind.width, kind.height).clientTrackingRange(10).updateInterval(3);
        //? if >=26.1 {
        //return builder.noLootTable().build(ResourceKey.create(Registries.ENTITY_TYPE, Constants.id(kind.id)));
        //?} else
        return builder.build(kind.id);
    }

    private static VehicleItem createItem(VehicleKind kind, String name) {
        Item.Properties properties = new Item.Properties();
        //? if >=26.1
        //properties.setId(ResourceKey.create(Registries.ITEM, Constants.id(name)));
        return new VehicleItem(kind, Constants.id("textures/entity/vehicle/" + name + ".png"), properties);
    }

    public static Item item(ResourceLocation id) {
        //? if >=26.1 {
        //return BuiltInRegistries.ITEM.getValue(id);
        //?} else
        return BuiltInRegistries.ITEM.get(id);
    }

    public static VehicleItem defaultItem(VehicleKind kind) {
        return ITEMS.get("oak_" + kind.id).get();
    }

    private static <T> Supplier<T> memoize(Supplier<T> factory) {
        return new Supplier<>() {
            private T instance;

            @Override
            public T get() {
                if (instance == null) instance = factory.get();
                return instance;
            }
        };
    }
}
