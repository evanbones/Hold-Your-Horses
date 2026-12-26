package com.evandev.hold_your_horses.horse;

//? if >=26.1 {
/*import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Input;
*///?} else {
import com.evandev.hold_your_horses.mixin.LivingEntityAccessor;
//?}
import net.minecraft.world.entity.LivingEntity;

public class RiderInput {

    public static float forward(LivingEntity rider) {
        //? if >=26.1 {
        /*if (rider instanceof ServerPlayer player) {
            Input input = player.getLastClientInput();
            return axis(input.forward(), input.backward());
        }
        *///?}
        return rider.zza;
    }

    public static float strafe(LivingEntity rider) {
        //? if >=26.1 {
        /*if (rider instanceof ServerPlayer player) {
            Input input = player.getLastClientInput();
            return axis(input.left(), input.right());
        }
        *///?}
        return rider.xxa;
    }

    public static boolean jumping(LivingEntity rider) {
        //? if >=26.1 {
        //return rider instanceof ServerPlayer player ? player.getLastClientInput().jump() : rider.isJumping();
        //?} else
        return ((LivingEntityAccessor) rider).hold_your_horses$isJumping();
    }

    //? if >=26.1 {
    /*private static float axis(boolean positive, boolean negative) {
        return positive == negative ? 0.0F : positive ? 1.0F : -1.0F;
    }
    *///?}
}
