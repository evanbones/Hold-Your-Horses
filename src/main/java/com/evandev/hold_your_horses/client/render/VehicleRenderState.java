package com.evandev.hold_your_horses.client.render;

import com.evandev.hold_your_horses.client.horse.HorseTilt;
import com.evandev.hold_your_horses.entity.VehicleKind;
//? if >=26.1 {
/*import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
*///?} else {
import net.minecraft.world.level.block.state.BlockState;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

//? if >=26.1 {
//public class VehicleRenderState extends EntityRenderState {
//?} else
public class VehicleRenderState {
    public VehicleKind kind;
    public ResourceLocation texture;
    public float yaw;
    public float tilt;
    public double rest;
    public float hurt;
    public float damage;
    public int hurtDirection;
    public float wheelAngle;
    public float wheelRest;
    public boolean hitched;
    public float horseYaw;
    public Vec3 horsePosition = Vec3.ZERO;
    @Nullable
    public HorseTilt horseTilt;
    //? if >=26.1 {
    //public final BlockModelRenderState[] chests = {new BlockModelRenderState(), new BlockModelRenderState()};
    //?} else
    public final BlockState[] chests = new BlockState[2];
    //? if >=26.1 {
    //public final ItemStackRenderState tool = new ItemStackRenderState();
    //?} else
    public ItemStack tool = ItemStack.EMPTY;
    public final boolean[] barrels = new boolean[2];
}
