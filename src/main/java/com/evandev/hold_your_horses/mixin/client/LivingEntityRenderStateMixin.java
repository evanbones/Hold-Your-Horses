package com.evandev.hold_your_horses.mixin.client;

//? if >=26.1 {
/*import com.evandev.hold_your_horses.client.horse.HorseTilt;
import com.evandev.hold_your_horses.client.horse.HorseTiltHolder;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements HorseTiltHolder {
    @Unique
    private @Nullable HorseTilt hold_your_horses$horse;
    @Unique
    private HorseTilt.@Nullable Rider hold_your_horses$rider;

    @Override
    public @Nullable HorseTilt hold_your_horses$horse() {
        return hold_your_horses$horse;
    }

    @Override
    public HorseTilt.@Nullable Rider hold_your_horses$rider() {
        return hold_your_horses$rider;
    }

    @Override
    public void hold_your_horses$set(@Nullable HorseTilt horse, HorseTilt.@Nullable Rider rider) {
        hold_your_horses$horse = horse;
        hold_your_horses$rider = rider;
    }
}
*///?}
