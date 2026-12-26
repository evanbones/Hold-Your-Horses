package com.evandev.hold_your_horses.mixin.compat.notenoughanimations;

//? if <26.1 {
import com.evandev.hold_your_horses.client.horse.ReinSway;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.tr7zw.notenoughanimations.logic.PlayerTransformer", remap = false)
public class PlayerTransformerMixin {

    @Inject(method = "updateModel", at = @At("TAIL"), require = 0)
    private void hold_your_horses$swayReins(CallbackInfo ci, @Local(argsOnly = true) PlayerModel<?> model) {
        ReinSway.apply(model);
    }
}
//?}
