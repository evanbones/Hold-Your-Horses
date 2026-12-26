package com.evandev.hold_your_horses.mixin.compat.betterthirdperson;

//? if <26.1 {
import com.evandev.hold_your_horses.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "io.socol.betterthirdperson.impl.PlayerAdapter", remap = false)
public class PlayerAdapterMixin {
    @Shadow
    @Final
    private Player player;

    @ModifyReturnValue(method = "hasAllowedVehicle", at = @At("RETURN"), require = 0)
    private boolean hold_your_horses$leaveSteeringToRider(boolean allowed) {
        return allowed && !HorseMotion.steersWithKeys(player.getVehicle());
    }
}
//?}
