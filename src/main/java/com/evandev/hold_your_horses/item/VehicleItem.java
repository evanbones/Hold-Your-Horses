package com.evandev.hold_your_horses.item;

import com.evandev.hold_your_horses.CommonClass;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleKind;
import com.evandev.hold_your_horses.entity.VehicleSounds;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=26.1
//import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VehicleItem extends Item {
    public final VehicleKind kind;
    public final ResourceLocation texture;

    public VehicleItem(VehicleKind kind, ResourceLocation texture, Properties properties) {
        super(properties.stacksTo(1));
        this.kind = kind;
        this.texture = texture;
    }

    @Override
    public @NotNull InteractionResult interactLivingEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull LivingEntity target, @NotNull InteractionHand hand) {
        if (!(target instanceof AbstractHorse horse) || !HitchedVehicle.canPull(horse)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        HitchedVehicle vehicle = create(player.level(), stack);
        if (vehicle == null) return InteractionResult.FAIL;
        vehicle.placeBehind(horse);
        player.level().addFreshEntity(vehicle);
        vehicle.hitch(horse);
        stack.consume(1, player);
        return InteractionResult.CONSUME;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        Level level = context.getLevel();
        Vec3 spot = context.getClickLocation();
        HitchedVehicle vehicle = create(level, context.getItemInHand());
        if (vehicle == null) return InteractionResult.FAIL;
        vehicle.moveTo(spot.x, spot.y, spot.z, context.getRotation(), 0.0F);
        if (!level.noCollision(vehicle, vehicle.getBoundingBox().deflate(0.05))) return InteractionResult.FAIL;
        if (!level.isClientSide()) {
            level.addFreshEntity(vehicle);
            level.playSound(null, spot.x, spot.y, spot.z, VehicleSounds.place(), SoundSource.BLOCKS, 1.0F, 0.8F);
            level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, spot);
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return CommonClass.success(level.isClientSide());
    }

    @Nullable
    private HitchedVehicle create(Level level, ItemStack stack) {
        //? if >=26.1 {
        //HitchedVehicle vehicle = ModRegistry.ENTITIES.get(kind).get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        //?} else
        HitchedVehicle vehicle = ModRegistry.ENTITIES.get(kind).get().create(level);
        if (vehicle == null) return null;
        vehicle.setVehicleItem(this);
        vehicle.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
        return vehicle;
    }
}
