package com.evandev.hold_your_horses.config;

import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.Platform;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    public static final double MIN_SPEED = 0.05;
    public static final double MAX_SPEED = 1.0;
    public static final double MIN_JUMP = 0.1;
    public static final double MAX_JUMP = 2.0;
    public static final double MIN_HEALTH = 1.0;
    public static final double MAX_HEALTH = 100.0;
    public static final double MIN_TROT = 0.2;
    public static final double MAX_TROT = 1.0;
    public static final double MIN_MULTIPLIER = 0.25;
    public static final double MAX_MULTIPLIER = 4.0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModConfig instance;
    @Nullable
    private static ModConfig serverRules;

    public boolean keySteering = true;
    public double turnSpeed = 1.0;
    public boolean trotAndGallop = true;
    public double trotSpeed = 0.6;
    public double acceleration = 1.0;
    public boolean rearOnCommand = true;
    public boolean calmWandering = true;
    public boolean legMovement = true;
    public boolean bodyBounce = true;
    public boolean headMovement = true;
    public boolean tailMovement = true;
    public boolean turnLean = true;
    public boolean turnSteps = true;
    public boolean jumpAnimation = true;
    public boolean staticHorseStats = false;
    public double staticHorseSpeed = 0.3375;
    public double staticHorseJump = 1.0;
    public double staticHorseHealth = 30.0;
    public double staticDonkeySpeed = 0.175;
    public double staticDonkeyJump = 0.5;
    public double staticDonkeyHealth = 30.0;
    public double staticMuleSpeed = 0.175;
    public double staticMuleJump = 0.5;
    public double staticMuleHealth = 30.0;

    public static ModConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static ModConfig riding() {
        return serverRules != null ? serverRules : get();
    }

    public static boolean isServerControlled() {
        return serverRules != null;
    }

    public static void useServerRules(@Nullable RidingRules rules) {
        serverRules = rules == null ? null : rules.config();
    }

    public static void load() {
        if (Files.exists(file())) {
            try (Reader reader = Files.newBufferedReader(file())) {
                instance = GSON.fromJson(reader, ModConfig.class);
            } catch (Exception e) {
                Constants.LOG.error("Failed to load the config", e);
                instance = new ModConfig();
                return;
            }
        }
        if (instance == null) instance = new ModConfig();
        instance.validate();
        save();
    }

    public static void save() {
        try (Writer writer = Files.newBufferedWriter(file())) {
            GSON.toJson(get(), writer);
        } catch (IOException e) {
            Constants.LOG.error("Failed to save the config", e);
        }
    }

    public boolean animatesHorses() {
        return legMovement || bodyBounce || headMovement || tailMovement || turnLean || turnSteps || jumpAnimation;
    }

    private static Path file() {
        return Platform.configDirectory().resolve(Constants.MOD_ID + ".json");
    }

    void validate() {
        turnSpeed = clamp(turnSpeed, MIN_MULTIPLIER, MAX_MULTIPLIER);
        trotSpeed = clamp(trotSpeed, MIN_TROT, MAX_TROT);
        acceleration = clamp(acceleration, MIN_MULTIPLIER, MAX_MULTIPLIER);
        staticHorseSpeed = clamp(staticHorseSpeed, MIN_SPEED, MAX_SPEED);
        staticDonkeySpeed = clamp(staticDonkeySpeed, MIN_SPEED, MAX_SPEED);
        staticMuleSpeed = clamp(staticMuleSpeed, MIN_SPEED, MAX_SPEED);
        staticHorseJump = clamp(staticHorseJump, MIN_JUMP, MAX_JUMP);
        staticHorseHealth = clamp(staticHorseHealth, MIN_HEALTH, MAX_HEALTH);
        staticDonkeyJump = clamp(staticDonkeyJump, MIN_JUMP, MAX_JUMP);
        staticDonkeyHealth = clamp(staticDonkeyHealth, MIN_HEALTH, MAX_HEALTH);
        staticMuleJump = clamp(staticMuleJump, MIN_JUMP, MAX_JUMP);
        staticMuleHealth = clamp(staticMuleHealth, MIN_HEALTH, MAX_HEALTH);
    }

    private static double clamp(double value, double min, double max) {
        return value >= min ? Math.min(value, max) : min;
    }
}
