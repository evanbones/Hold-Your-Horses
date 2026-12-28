package com.evandev.hold_your_horses.datagen;

//? if fabric {
import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.entity.VehicleKind;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class ModLangProvider extends FabricLanguageProvider {

    public ModLangProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "en_us", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder lang) {
        for (VehicleKind kind : VehicleKind.values()) {
            lang.add("entity." + Constants.MOD_ID + "." + kind.id, title(kind.id));
            lang.add("item_type." + Constants.MOD_ID + "." + kind.id, "%s " + title(kind.id));
            lang.add("tag.item." + Constants.MOD_ID + "." + kind.id + "s", title(kind.id) + "s");
        }
        ModRegistry.ITEMS.forEach((name, item) -> lang.add(item.get(), title(name)));

        lang.add("tag.item." + Constants.MOD_ID + ".vehicle_chests", "Chests for Carts and Plows");
        lang.add("message." + Constants.MOD_ID + ".vehicle.no_puller", "There is no tamed horse, donkey or mule nearby");

        lang.add("config." + Constants.MOD_ID + ".title", Constants.MOD_NAME);
        lang.add("config." + Constants.MOD_ID + ".category.general", "General");
        lang.add("config." + Constants.MOD_ID + ".server_controlled", "The server you are playing on decides the greyed out options.");
        lang.add("config." + Constants.MOD_ID + ".group.riding", "Riding and Movement");
        lang.add("config." + Constants.MOD_ID + ".group.animations", "Horse Animations");
        lang.add("config." + Constants.MOD_ID + ".group.static_stats", "Fixed Horse Stats");
        option(lang, "key_steering", "Steer With Left and Right", "Left and right turn the horse gradually, so looking around no longer steers it. When off, horses go where you look.");
        option(lang, "turn_speed", "Turn Speed", "How quickly horses turn when steered with left and right. 2.0 is twice as fast.");
        option(lang, "trot_and_gallop", "Trot and Gallop", "Horses trot by default, gallop while you sprint, and build up and lose speed gradually. When off, they always move at full speed.");
        option(lang, "trot_speed", "Trot Speed", "How fast horses trot, as a fraction of their full speed. Needs Trot and Gallop.");
        option(lang, "acceleration", "Acceleration", "How quickly horses speed up and slow down. 2.0 is twice as fast. Needs Trot and Gallop.");
        option(lang, "rear_on_command", "Rear on Command", "Holding jump while standing still makes the horse rear, and ridden horses no longer rear at other times. When off, horses rear as in vanilla.");
        option(lang, "calm_wandering", "Calm Wandering", "Horses without a rider turn gradually and skip very short strolls.");
        option(lang, "leg_movement", "Leg Movement", "Legs move differently when walking, trotting and galloping. When off, they swing as in vanilla.");
        option(lang, "body_bounce", "Body Bounce", "The body rises, falls and rocks with each stride.");
        option(lang, "head_movement", "Head Movement", "The head nods with each stride and turns into corners.");
        option(lang, "tail_movement", "Tail Movement", "The tail sways and streams out behind at speed.");
        option(lang, "turn_lean", "Lean Into Turns", "Horses lean into turns while trotting and galloping.");
        option(lang, "turn_steps", "Step When Turning", "Horses move their legs when turning on the spot.");
        option(lang, "jump_animation", "Jump Animation", "Horses stretch out and tilt while jumping and falling.");
        option(lang, "static_horse_stats", "Fixed Horse Stats", "Every horse, donkey and mule gets the same speed, jump strength and health for its kind instead of random ones. Takes effect when they are next loaded.");
        for (String animal : new String[]{"horse", "donkey", "mule"}) {
            option(lang, "static_" + animal + "_speed", title(animal) + " Speed", "Movement speed given to every " + animal + " when Fixed Horse Stats is on.");
            option(lang, "static_" + animal + "_jump", title(animal) + " Jump Strength", "Jump strength given to every " + animal + " when Fixed Horse Stats is on.");
            option(lang, "static_" + animal + "_health", title(animal) + " Health", "Max health given to every " + animal + " when Fixed Horse Stats is on. Vanilla ranges from 15 to 30.");
        }
    }

    private static void option(TranslationBuilder lang, String name, String label, String description) {
        String key = "config." + Constants.MOD_ID + ".option." + name;
        lang.add(key, label);
        lang.add(key + ".desc", description);
    }

    private static String title(String name) {
        return Arrays.stream(name.split("_")).map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1)).collect(Collectors.joining(" "));
    }
}
//?}
