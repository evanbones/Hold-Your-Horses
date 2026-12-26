package com.evandev.hold_your_horses.horse;

import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModTags;
import com.evandev.hold_your_horses.config.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Mule;

public class StaticHorseStats {
    private static final ResourceLocation SPEED = Constants.id("static_horse_speed");
    private static final ResourceLocation JUMP = Constants.id("static_horse_jump");

    public static void onEntityLoaded(Entity entity) {
        if (!(entity instanceof AbstractHorse horse) || !ModTags.matches(horse, ModTags.EntityTypes.STATIC_HORSE_STATS)) return;
        ModConfig config = ModConfig.get();
        double speed = horse instanceof Donkey ? config.staticDonkeySpeed : horse instanceof Mule ? config.staticMuleSpeed : config.staticHorseSpeed;
        double jump = horse instanceof Donkey ? config.staticDonkeyJump : horse instanceof Mule ? config.staticMuleJump : config.staticHorseJump;
        apply(horse, Attributes.MOVEMENT_SPEED, SPEED, config.staticHorseStats, speed);
        apply(horse, Attributes.JUMP_STRENGTH, JUMP, config.staticHorseStats, jump);
    }

    private static void apply(AbstractHorse horse, Holder<Attribute> attribute, ResourceLocation id, boolean enabled, double target) {
        AttributeInstance instance = horse.getAttribute(attribute);
        if (instance == null) return;
        if (enabled) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, target - instance.getBaseValue(), AttributeModifier.Operation.ADD_VALUE));
        } else {
            instance.removeModifier(id);
        }
    }
}
