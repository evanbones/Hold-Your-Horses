package com.evandev.hold_your_horses.mixin.compat.vanillabackport;

//? if <26.1 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LocalPlayer.class, priority = 1500)
public class MountedBowMixin {

    @ModifyReturnValue(method = "vb$isSlowDueToUsingItem", at = @At("RETURN"), remap = false, require = 0)
    private boolean hold_your_horses$gallopWhileDrawing(boolean slowed) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        return slowed && !(player.isPassenger() && player.getUseItem().getUseAnimation() == UseAnim.BOW);
    }
}
//?}
