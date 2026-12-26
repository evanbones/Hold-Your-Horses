package com.evandev.hold_your_horses.mixin.client;

import com.evandev.hold_your_horses.horse.HorseMotion;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LocalPlayer.class, priority = 1500)
public class LocalPlayerViewMixin {

    @ModifyReturnValue(method = "getViewYRot", at = @At("RETURN"))
    private float hold_your_horses$smoothCarriedView(float original, float partialTick) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        Entity mount = player.getVehicle();
        if (!(mount instanceof HitchedVehicle) && !HorseMotion.steersWithKeys(mount)) return original;
        return HorseMotion.localView(player, partialTick);
    }
}
