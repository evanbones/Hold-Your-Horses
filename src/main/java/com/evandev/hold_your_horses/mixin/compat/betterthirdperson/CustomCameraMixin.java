package com.evandev.hold_your_horses.mixin.compat.betterthirdperson;

//? if <26.1 {
import com.evandev.hold_your_horses.horse.HorseMotion;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "io.socol.betterthirdperson.api.CustomCamera", remap = false)
public class CustomCameraMixin {

    @Inject(method = "onDisable", at = @At("HEAD"), cancellable = true, require = 0)
    private void hold_your_horses$faceForwardWhenMounting(@Coerce Object adapter, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.getCameraType().isFirstPerson()) return;
        Entity mount = player.getVehicle();
        if (!HorseMotion.steersWithKeys(mount) && !(mount instanceof HitchedVehicle)) return;
        player.setYRot(mount.getYRot());
        player.yRotO = player.getYRot();
        player.setYHeadRot(player.getYRot());
        player.yHeadRotO = player.getYRot();
        ci.cancel();
    }
}
//?}
