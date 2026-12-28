package com.evandev.hold_your_horses.mixin;

import com.evandev.hold_your_horses.horse.StaticHorseStats;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @ModifyReturnValue(method = "getAttributeBaseValue(Lnet/minecraft/core/Holder;)D", at = @At("RETURN"))
    private double reportFixedStat(double original, Holder<Attribute> attribute) {
        return (Object) this instanceof AbstractHorse horse ? original + StaticHorseStats.fixedOffset(horse, attribute) : original;
    }
}
