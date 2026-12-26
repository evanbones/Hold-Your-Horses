package com.evandev.hold_your_horses.entity;

import net.minecraft.core.component.DataComponents;
//? if >=26.1 {
/*import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.BlockItem;
*///?} else {
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
//?}
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CargoChest extends SimpleContainer {
    private final HitchedVehicle vehicle;
    private final ItemStack item;

    private CargoChest(HitchedVehicle vehicle, ItemStack item, int size) {
        super(size);
        this.vehicle = vehicle;
        this.item = item;
    }

    @Nullable
    public static CargoChest fromItem(HitchedVehicle vehicle, ItemStack stack) {
        Block block = Block.byItem(stack.getItem());
        if (!(block instanceof EntityBlock entityBlock)) return null;
        BlockEntity blockEntity = entityBlock.newBlockEntity(vehicle.blockPosition(), block.defaultBlockState());
        if (blockEntity == null) return null;
        blockEntity.applyComponentsFromItemStack(stack);
        blockEntity.setLevel(vehicle.level());

        ItemStack item = stack.copyWithCount(1);
        if (block instanceof EnderChestBlock) return new CargoChest(vehicle, item, 0);
        if (!(blockEntity instanceof Container container)) return null;
        int size = container.getContainerSize();
        if (size == 0 || size % 9 != 0 || size > 54) return null;
        item.set(DataComponents.CONTAINER, item.getPrototype().get(DataComponents.CONTAINER));
        item.remove(DataComponents.CONTAINER_LOOT);
        CargoChest chest = new CargoChest(vehicle, item, size);
        for (int slot = 0; slot < size; slot++) {
            chest.setItem(slot, container.removeItemNoUpdate(slot));
        }
        return chest;
    }

    @Nullable
    public static CargoChest fromBlock(HitchedVehicle vehicle, Block block, BlockEntity blockEntity) {
        ItemStack stack = new ItemStack(block);
        //? if >=26.1 {
        /*TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, vehicle.registryAccess());
        blockEntity.saveCustomOnly(output);
        blockEntity.removeComponentsFromTag(output);
        BlockItem.setBlockEntityData(stack, blockEntity.getType(), output);
        stack.applyComponents(blockEntity.collectComponents());
        *///?} else
        blockEntity.saveToItem(stack, vehicle.registryAccess());
        return fromItem(vehicle, stack);
    }

    @Nullable
    public BlockEntity toBlock() {
        Block block = Block.byItem(item.getItem());
        if (!(block instanceof EntityBlock entityBlock)) return null;
        BlockEntity blockEntity = entityBlock.newBlockEntity(vehicle.blockPosition(), block.defaultBlockState());
        if (blockEntity == null) return null;
        //? if >=26.1 {
        /*var data = item.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data != null) data.loadInto(blockEntity, vehicle.registryAccess());
        *///?} else {
        CustomData data = item.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data != null) data.loadInto(blockEntity, vehicle.registryAccess());
        //?}
        blockEntity.applyComponentsFromItemStack(item);
        blockEntity.setLevel(vehicle.level());
        if (isEnder()) return blockEntity;
        if (!(blockEntity instanceof Container container) || container.getContainerSize() < getContainerSize()) return null;
        for (int slot = 0; slot < getContainerSize(); slot++) container.setItem(slot, getItem(slot).copy());
        return blockEntity;
    }

    public ItemStack item() {
        return item;
    }

    public boolean isEnder() {
        return getContainerSize() == 0;
    }

    //? if >=26.1 {
    /*public void save(ValueOutput output) {
        output.store("Chest", ItemStack.CODEC, item);
        output.putInt("Size", getContainerSize());
        ContainerHelper.saveAllItems(output, getItems());
    }

    @Nullable
    public static CargoChest load(HitchedVehicle vehicle, ValueInput input) {
        ItemStack item = input.read("Chest", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (item.isEmpty()) return null;
        CargoChest chest = new CargoChest(vehicle, item, input.getIntOr("Size", 0));
        ContainerHelper.loadAllItems(input, chest.getItems());
        return chest;
    }
    *///?} else {
    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Chest", item.save(registries));
        tag.putInt("Size", getContainerSize());
        ContainerHelper.saveAllItems(tag, getItems(), registries);
        return tag;
    }

    @Nullable
    public static CargoChest load(HitchedVehicle vehicle, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStack item = ItemStack.parseOptional(registries, tag.getCompound("Chest"));
        if (item.isEmpty()) return null;
        CargoChest chest = new CargoChest(vehicle, item, tag.getInt("Size"));
        ContainerHelper.loadAllItems(tag, chest.getItems(), registries);
        return chest;
    }
    //?}

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (!vehicle.carries(this)) return false;
        //? if >=26.1 {
        //return player.isWithinEntityInteractionRange(vehicle.getBoundingBox(), 4.0);
        //?} else
        return player.canInteractWithEntity(vehicle.getBoundingBox(), 4.0);
    }
}
