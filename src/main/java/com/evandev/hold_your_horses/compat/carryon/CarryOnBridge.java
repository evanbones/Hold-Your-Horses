package com.evandev.hold_your_horses.compat.carryon;

import com.evandev.hold_your_horses.ModTags;
import com.evandev.hold_your_horses.entity.CargoChest;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleSounds;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if >=26.3
//import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import tschipp.carryon.CarryOnCommon;
import tschipp.carryon.Constants;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;
import tschipp.carryon.common.carry.PickupHandler;
import tschipp.carryon.common.config.ListHandler;

class CarryOnBridge {
    private static final int SLOWNESS_DURATION = 100000000;

    static boolean isCarrying(Player player) {
        return CarryOnDataManager.getCarryData(player).isCarrying();
    }

    static boolean isCarryingBlock(Player player) {
        return CarryOnDataManager.getCarryData(player).isCarrying(CarryOnData.CarryType.BLOCK);
    }

    static void placeInVehicle(ServerPlayer player, HitchedVehicle vehicle) {
        CarryOnData carry = CarryOnDataManager.getCarryData(player);
        if (!carry.isCarrying(CarryOnData.CarryType.BLOCK) || player.tickCount == carry.getTick()) return;
        BlockState state = carry.getBlock();
        BlockEntity blockEntity = carry.getBlockEntity(vehicle.blockPosition(), player.registryAccess());
        if (blockEntity == null || !new ItemStack(state.getBlock()).is(ModTags.Items.VEHICLE_CHESTS) || !vehicle.hasRoomForChest()) {
            refuse(player);
            return;
        }
        if (blockEntity instanceof RandomizableContainerBlockEntity container) {
            container.setLevel(player.level());
            container.unpackLootTable(player);
        }
        if (!vehicle.addChest(player, CargoChest.fromBlock(vehicle, state.getBlock(), blockEntity))) {
            refuse(player);
            return;
        }
        carry.clear();
        CarryOnDataManager.setCarryData(player, carry);
        swing(player);
        if (slows(player)) player.removeEffect(slowness());
    }

    static boolean takeFromVehicle(ServerPlayer player, HitchedVehicle vehicle, int slot) {
        CargoChest chest = vehicle.cargo(slot);
        if (chest == null || !PickupHandler.canCarryGeneral(player)) return false;
        BlockState state = Block.byItem(chest.item().getItem()).defaultBlockState();
        if (!ListHandler.isPermitted(state.getBlock())) return false;
        BlockEntity blockEntity = chest.toBlock();
        if (blockEntity == null) return false;
        CarryOnData carry = CarryOnDataManager.getCarryData(player);
        //? if >=26.1 {
        //carry.setBlock(state, blockEntity, player, vehicle.blockPosition());
        //?} else
        carry.setBlock(state, blockEntity);
        vehicle.removeChest(slot);
        CarryOnDataManager.setCarryData(player, carry);
        player.level().playSound(null, vehicle, VehicleSounds.unload(player.level(), state), SoundSource.BLOCKS, 1.0F, 0.5F);
        swing(player);
        if (slows(player)) {
            player.addEffect(new MobEffectInstance(slowness(), SLOWNESS_DURATION, CarryOnCommon.potionLevel(carry, player), false, false));
        }
        return true;
    }

    private static void swing(ServerPlayer player) {
        //? if >=26.3 {
        //player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
        //?} else
        player.swing(InteractionHand.MAIN_HAND, true);
    }

    private static Holder<MobEffect> slowness() {
        //? if >=26.1 {
        //return MobEffects.SLOWNESS;
        //?} else
        return MobEffects.MOVEMENT_SLOWDOWN;
    }

    private static boolean slows(ServerPlayer player) {
        return !player.isCreative() || Constants.COMMON_CONFIG.settings.slownessInCreative;
    }

    private static void refuse(ServerPlayer player) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.LAVA_POP, SoundSource.PLAYERS, 0.5F, 0.5F);
    }
}
