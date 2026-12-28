package com.evandev.hold_your_horses;

import com.evandev.hold_your_horses.entity.VehicleKind;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {

    @SuppressWarnings("deprecation")
    public static boolean matches(Entity entity, TagKey<EntityType<?>> tag) {
        return entity.getType().builtInRegistryHolder().is(tag);
    }

    public static class Blocks {
        public static final TagKey<Block> PLOWABLE = create("plowable");
        public static final TagKey<Block> CLEARED_BY_PLOW = create("cleared_by_plow");

        private static TagKey<Block> create(String name) {
            return TagKey.create(Registries.BLOCK, Constants.id(name));
        }
    }

    public static class Items {
        public static final TagKey<Item> CARTS = create("carts");
        public static final TagKey<Item> WAGONS = create("wagons");
        public static final TagKey<Item> PLOWS = create("plows");
        public static final TagKey<Item> VEHICLE_CHESTS = create("vehicle_chests");
        public static final TagKey<Item> SHEARS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/shear"));

        public static TagKey<Item> vehicles(VehicleKind kind) {
            return switch (kind) {
                case CART -> CARTS;
                case WAGON -> WAGONS;
                case PLOW -> PLOWS;
            };
        }

        private static TagKey<Item> create(String name) {
            return TagKey.create(Registries.ITEM, Constants.id(name));
        }
    }

    public static class EntityTypes {
        public static final TagKey<EntityType<?>> PULLS_VEHICLES = create("pulls_vehicles");
        public static final TagKey<EntityType<?>> STATIC_HORSE_STATS = create("static_horse_stats");

        private static TagKey<EntityType<?>> create(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, Constants.id(name));
        }
    }
}
