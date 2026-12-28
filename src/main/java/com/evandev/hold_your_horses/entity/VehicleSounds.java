package com.evandev.hold_your_horses.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class VehicleSounds {

    public static SoundEvent roll() {
        //? if >=26.4 {
        //return SoundEvents.WOOD.stepSound().orElseThrow().value();
        //?} else
        return SoundEvents.WOOD_STEP;
    }

    public static SoundEvent place() {
        //? if >=26.4 {
        //return SoundEvents.WOOD.placeSound().orElseThrow().value();
        //?} else
        return SoundEvents.WOOD_PLACE;
    }

    public static SoundEvent hitch() {
        //? if >=26.1 {
        //return SoundEvents.HORSE_SADDLE.value();
        //?} else
        return SoundEvents.HORSE_SADDLE;
    }

    public static SoundEvent unhitch() {
        //? if >=26.1 {
        //return SoundEvents.LEAD_BREAK;
        //?} else
        return SoundEvents.LEASH_KNOT_BREAK;
    }

    public static SoundEvent work(PlowTool tool) {
        return switch (tool) {
            //? if >=26.3 {
            /*case HOE -> SoundEvents.HOE_TILL.value();
            case SHOVEL -> SoundEvents.SHOVEL_FLATTEN.value();
            *///?} else {
            case HOE -> SoundEvents.HOE_TILL;
            case SHOVEL -> SoundEvents.SHOVEL_FLATTEN;
            //?}
            case SHEARS -> SoundEvents.SHEEP_SHEAR;
        };
    }

    public static SoundEvent plant() {
        //? if >=26.4 {
        //return SoundEvents.CROP_PLANTED.value();
        //?} else
        return SoundEvents.CROP_PLANTED;
    }

    public static SoundEvent toolBreak() {
        //? if >=26.1 {
        //return SoundEvents.ITEM_BREAK.value();
        //?} else
        return SoundEvents.ITEM_BREAK;
    }

    public static SoundEvent fit() {
        return SoundEvents.ARMOR_EQUIP_IRON.value();
    }

    public static SoundEvent unload(Level level, BlockState chest) {
        //? if >=26.4 {
        //return chest.getSoundsAsHolder(level).flatMap(sounds -> sounds.value().hitSound()).map(sound -> sound.value()).orElseGet(VehicleSounds::place);
        //?} else
        return chest.getSoundType().getHitSound();
    }

    public static SoundEvent load(Level level, BlockState chest) {
        //? if >=26.4 {
        //return chest.getSoundsAsHolder(level).flatMap(sounds -> sounds.value().placeSound()).map(sound -> sound.value()).orElseGet(VehicleSounds::place);
        //?} else
        return chest.getSoundType().getPlaceSound();
    }
}
