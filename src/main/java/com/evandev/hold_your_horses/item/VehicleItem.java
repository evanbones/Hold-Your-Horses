package com.evandev.hold_your_horses.item;

import com.evandev.hold_your_horses.CommonClass;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleKind;
import com.evandev.hold_your_horses.entity.VehicleSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
//? if >=26.1
//import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class VehicleItem extends Item {
    public final VehicleKind kind;
    public final ResourceLocation texture;

    public VehicleItem(VehicleKind kind, ResourceLocation texture, Properties properties) {
        super(properties.stacksTo(1));
        this.kind = kind;
        this.texture = texture;
    }

    public static ItemStack tool(ItemStack plow) {
        ItemContainerContents fitted = plow.get(ModRegistry.PLOW_TOOL);
        return fitted == null ? new ItemStack(Items.IRON_HOE) : fitted.copyOne();
    }

    public static ItemStack fitTool(ItemStack plow, ItemStack tool) {
        plow.set(ModRegistry.PLOW_TOOL, tool.isEmpty() ? ItemContainerContents.EMPTY : ItemContainerContents.fromItems(List.of(tool)));
        return plow;
    }

    @Override
    public @NotNull ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        return kind == VehicleKind.PLOW ? fitTool(stack, ItemStack.EMPTY) : stack;
    }

    @Override
    public void onCraftedPostProcess(@NotNull ItemStack stack, @NotNull Level level) {
        if (kind == VehicleKind.PLOW) fitTool(stack, ItemStack.EMPTY);
    }

    @Override
    //? if >=26.1 {
    /*public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip, @NotNull TooltipFlag flag) {
        addToolTooltip(stack, tooltip);
    }
    *///?} else {
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        addToolTooltip(stack, tooltip::add);
    }
    //?}

    private void addToolTooltip(ItemStack stack, Consumer<Component> tooltip) {
        if (kind != VehicleKind.PLOW) return;
        ItemStack tool = tool(stack);
        if (!tool.isEmpty()) tooltip.accept(tool.getHoverName().copy().withStyle(ChatFormatting.GRAY));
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
        if (kind == VehicleKind.PLOW) vehicle.setTool(tool(stack));
        vehicle.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
        return vehicle;
    }
}
