package com.evandev.hold_your_horses.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.DoubleFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigScreen {

    public static Screen create(Screen parent) {
        ModConfig config = ModConfig.get();
        ModConfig defaults = new ModConfig();
        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("config.hold_your_horses.title"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("config.hold_your_horses.category.general"))
                        .optionIf(ModConfig.isServerControlled(), LabelOption.create(Component.translatable("config.hold_your_horses.server_controlled")))
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("config.hold_your_horses.group.riding"))
                                .option(ruled(toggle("key_steering", defaults.keySteering, () -> ModConfig.riding().keySteering, value -> config.keySteering = value)))
                                .option(ruled(number("turn_speed", defaults.turnSpeed, ModConfig.MIN_MULTIPLIER, ModConfig.MAX_MULTIPLIER, () -> ModConfig.riding().turnSpeed, value -> config.turnSpeed = value)))
                                .option(ruled(toggle("trot_and_gallop", defaults.trotAndGallop, () -> ModConfig.riding().trotAndGallop, value -> config.trotAndGallop = value)))
                                .option(ruled(number("trot_speed", defaults.trotSpeed, ModConfig.MIN_TROT, ModConfig.MAX_TROT, () -> ModConfig.riding().trotSpeed, value -> config.trotSpeed = value)))
                                .option(ruled(number("acceleration", defaults.acceleration, ModConfig.MIN_MULTIPLIER, ModConfig.MAX_MULTIPLIER, () -> ModConfig.riding().acceleration, value -> config.acceleration = value)))
                                .option(ruled(toggle("rear_on_command", defaults.rearOnCommand, () -> ModConfig.riding().rearOnCommand, value -> config.rearOnCommand = value)))
                                .option(ruled(toggle("calm_wandering", defaults.calmWandering, () -> ModConfig.riding().calmWandering, value -> config.calmWandering = value)))
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("config.hold_your_horses.group.animations"))
                                .option(toggle("leg_movement", defaults.legMovement, () -> config.legMovement, value -> config.legMovement = value))
                                .option(toggle("body_bounce", defaults.bodyBounce, () -> config.bodyBounce, value -> config.bodyBounce = value))
                                .option(toggle("head_movement", defaults.headMovement, () -> config.headMovement, value -> config.headMovement = value))
                                .option(toggle("tail_movement", defaults.tailMovement, () -> config.tailMovement, value -> config.tailMovement = value))
                                .option(toggle("turn_lean", defaults.turnLean, () -> config.turnLean, value -> config.turnLean = value))
                                .option(toggle("turn_steps", defaults.turnSteps, () -> config.turnSteps, value -> config.turnSteps = value))
                                .option(toggle("jump_animation", defaults.jumpAnimation, () -> config.jumpAnimation, value -> config.jumpAnimation = value))
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("config.hold_your_horses.group.static_stats"))
                                .option(ruled(toggle("static_horse_stats", defaults.staticHorseStats, () -> config.staticHorseStats, value -> config.staticHorseStats = value)))
                                .option(ruled(speed("static_horse_speed", defaults.staticHorseSpeed, () -> config.staticHorseSpeed, value -> config.staticHorseSpeed = value)))
                                .option(ruled(jump("static_horse_jump", defaults.staticHorseJump, () -> config.staticHorseJump, value -> config.staticHorseJump = value)))
                                .option(ruled(number("static_horse_health", defaults.staticHorseHealth, ModConfig.MIN_HEALTH, ModConfig.MAX_HEALTH, () -> config.staticHorseHealth, value -> config.staticHorseHealth = value)))
                                .option(ruled(speed("static_donkey_speed", defaults.staticDonkeySpeed, () -> config.staticDonkeySpeed, value -> config.staticDonkeySpeed = value)))
                                .option(ruled(jump("static_donkey_jump", defaults.staticDonkeyJump, () -> config.staticDonkeyJump, value -> config.staticDonkeyJump = value)))
                                .option(ruled(number("static_donkey_health", defaults.staticDonkeyHealth, ModConfig.MIN_HEALTH, ModConfig.MAX_HEALTH, () -> config.staticDonkeyHealth, value -> config.staticDonkeyHealth = value)))
                                .option(ruled(speed("static_mule_speed", defaults.staticMuleSpeed, () -> config.staticMuleSpeed, value -> config.staticMuleSpeed = value)))
                                .option(ruled(jump("static_mule_jump", defaults.staticMuleJump, () -> config.staticMuleJump, value -> config.staticMuleJump = value)))
                                .option(ruled(number("static_mule_health", defaults.staticMuleHealth, ModConfig.MIN_HEALTH, ModConfig.MAX_HEALTH, () -> config.staticMuleHealth, value -> config.staticMuleHealth = value)))
                                .build())
                        .build())
                .save(() -> {
                    ModConfig.save();
                    ConfigSync.sendToAll(Minecraft.getInstance().getSingleplayerServer());
                })
                .build()
                .generateScreen(parent);
    }

    private static Option<Boolean> toggle(String name, boolean fallback, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return ConfigScreen.<Boolean>option(name).binding(fallback, getter, setter).controller(TickBoxControllerBuilder::create).build();
    }

    private static Option<Double> speed(String name, double fallback, Supplier<Double> getter, Consumer<Double> setter) {
        return number(name, fallback, ModConfig.MIN_SPEED, ModConfig.MAX_SPEED, getter, setter);
    }

    private static Option<Double> jump(String name, double fallback, Supplier<Double> getter, Consumer<Double> setter) {
        return number(name, fallback, ModConfig.MIN_JUMP, ModConfig.MAX_JUMP, getter, setter);
    }

    private static Option<Double> number(String name, double fallback, double min, double max, Supplier<Double> getter, Consumer<Double> setter) {
        return ConfigScreen.<Double>option(name).binding(fallback, getter, setter)
                .controller(option -> DoubleFieldControllerBuilder.create(option).range(min, max).formatValue(value -> Component.literal(String.valueOf(value)))).build();
    }

    private static <T> Option<T> ruled(Option<T> option) {
        if (ModConfig.isServerControlled()) option.setAvailable(false);
        return option;
    }

    private static <T> Option.Builder<T> option(String name) {
        String key = "config.hold_your_horses.option." + name;
        return Option.<T>createBuilder().name(Component.translatable(key)).description(OptionDescription.of(Component.translatable(key + ".desc")));
    }
}
