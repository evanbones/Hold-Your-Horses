package com.evandev.hold_your_horses.client.render;

import com.evandev.hold_your_horses.client.horse.HorseTilt;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleKind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
//? if >=26.1 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
//?}
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

//? if <26.1 {
import java.util.HashMap;
import java.util.Map;
//?}

//? if >=26.1 {
//public class VehicleRenderer extends EntityRenderer<HitchedVehicle, VehicleRenderState> {
//?} else
public class VehicleRenderer extends EntityRenderer<HitchedVehicle> {
    //? if >=26.1
    //private static final BlockDisplayContext CHEST_CONTEXT = BlockDisplayContext.create();
    private static final float GROUND = 1.501F;
    private static final float BARREL_SCALE = 0.875F;
    private static final double SHAFT_HEIGHT = 0.875;
    private static final double CROSSBAR_HEIGHT = 0.625;
    private static final double CROSSBAR_BEHIND = 0.9375;
    private static final float TOOL_LEAN = 15.0F;
    private static final float TOOL_DROP = 0.25F;
    private static final float TOOL_SCALE = 0.8F;

    private final VehicleModel model;
    //? if >=26.1 {
    /*private final BlockModelResolver blockModels;
    private final ItemModelResolver itemModels;
    *///?} else {
    private final VehicleRenderState state = new VehicleRenderState();
    private final Map<BlockState, BlockEntity> chestEntities = new HashMap<>();
    private Level chestLevel;
    //?}

    public VehicleRenderer(EntityRendererProvider.Context context, VehicleKind kind) {
        super(context);
        this.model = new VehicleModel(kind, context.bakeLayer(VehicleModels.layer(kind)));
        this.shadowRadius = 0.9F;
        //? if >=26.1 {
        /*this.blockModels = context.getBlockModelResolver();
        this.itemModels = context.getItemModelResolver();
        *///?}
    }

    //? if >=26.1 {
    /*@Override
    public @NotNull VehicleRenderState createRenderState() {
        return new VehicleRenderState();
    }

    @Override
    public void extractRenderState(@NotNull HitchedVehicle vehicle, @NotNull VehicleRenderState state, float partialTick) {
        super.extractRenderState(vehicle, state, partialTick);
        extract(vehicle, state, partialTick);
    }

    @Override
    public void submit(@NotNull VehicleRenderState state, @NotNull PoseStack poseStack, @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState camera) {
        draw(state, poseStack, new Output() {
            @Override
            public void model(VehicleModel.Pose pose) {
                submitModel(collector, pose, poseStack, state);
            }

            @Override
            public void chest(int slot) {
                state.chests[slot].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            }

            @Override
            public void tool() {
                state.tool.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        });
        super.submit(state, poseStack, collector, camera);
    }
    *///?} else {
    @Override
    public void render(@NotNull HitchedVehicle vehicle, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light) {
        extract(vehicle, state, partialTick);
        draw(state, poseStack, new Output() {
            @Override
            public void model(VehicleModel.Pose pose) {
                model.render(pose, poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(state.texture)), light);
            }

            @Override
            public void chest(int slot) {
                drawChest(vehicle.level(), state.chests[slot], poseStack, buffers, light);
            }

            @Override
            public void tool() {
                Minecraft.getInstance().getItemRenderer().renderStatic(state.tool, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, vehicle.level(), vehicle.getId());
            }
        });
        super.render(vehicle, entityYaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HitchedVehicle vehicle) {
        return vehicle.vehicleItem().texture;
    }

    private void drawChest(Level level, BlockState chest, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (chest.getRenderShape() == RenderShape.ENTITYBLOCK_ANIMATED && drawChestEntity(level, chest, poseStack, buffers, light)) return;
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(chest, poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
    }

    private boolean drawChestEntity(Level level, BlockState state, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (chestLevel != level) {
            chestEntities.clear();
            chestLevel = level;
        }
        BlockEntity chest = chestEntities.computeIfAbsent(state, key -> {
            BlockEntity created = key.getBlock() instanceof EntityBlock block ? block.newBlockEntity(new BlockPos(0, level.getMinBuildHeight() - 64, 0), key) : null;
            if (created != null) created.setLevel(level);
            return created;
        });
        BlockEntityRenderer<BlockEntity> renderer = chest == null ? null : Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(chest);
        if (renderer == null) return false;
        renderer.render(chest, 0.0F, poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
        return true;
    }
    //?}

    //? if >=26.3 {
    /*private void submitModel(SubmitNodeCollector collector, VehicleModel.Pose pose, PoseStack poseStack, VehicleRenderState state) {
        collector.submitModel(model, pose, poseStack, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
    }

    @Override
    protected @NotNull AABB getBoundingBoxForCulling(@NotNull HitchedVehicle vehicle, float partialTick) {
        return vehicle.cullingBox();
    }
    *///?} else if >=26.1 {
    /*private void submitModel(SubmitNodeCollector collector, VehicleModel.Pose pose, PoseStack poseStack, VehicleRenderState state) {
        collector.submitModel(model, pose, poseStack, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
    }

    @Override
    protected @NotNull AABB getBoundingBoxForCulling(@NotNull HitchedVehicle vehicle) {
        return vehicle.cullingBox();
    }
    *///?}

    private void extract(HitchedVehicle vehicle, VehicleRenderState state, float partialTick) {
        state.kind = vehicle.kind;
        state.texture = vehicle.vehicleItem().texture;
        state.yaw = Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot());
        state.tilt = Mth.lerp(partialTick, vehicle.tiltO, vehicle.tilt);
        state.rest = vehicle.restHeight(partialTick);
        state.hurt = vehicle.getHurtTime() - partialTick;
        state.damage = Math.max(0.0F, vehicle.getDamage() - partialTick);
        state.hurtDirection = vehicle.getHurtDir();
        state.wheelAngle = Mth.lerp(partialTick, vehicle.wheelAngleO, vehicle.wheelAngle);
        state.wheelRest = Mth.lerp(partialTick, vehicle.wheelRestO, vehicle.wheelRest);

        AbstractHorse horse = vehicle.puller();
        state.hitched = horse != null;
        if (horse != null) {
            state.horseYaw = Mth.rotLerp(partialTick, horse.yBodyRotO, horse.yBodyRot);
            state.horsePosition = horse.getPosition(partialTick).subtract(vehicle.getPosition(partialTick));
            state.horseTilt = HorseTilt.of(horse, partialTick);
        }

        //? if >=26.1 {
        //itemModels.updateForNonLiving(state.tool, vehicle.tool(), ItemDisplayContext.NONE, vehicle);
        //?} else
        state.tool = vehicle.tool();
        for (int slot = 0; slot < vehicle.kind.chests.size(); slot++) {
            BlockState chest = chestState(vehicle, slot);
            state.barrels[slot] = chest != null && chest.getBlock() instanceof BarrelBlock;
            //? if >=26.1 {
            /*if (chest == null) state.chests[slot].clear();
            else blockModels.update(state.chests[slot], chest, CHEST_CONTEXT);
            *///?} else
            state.chests[slot] = chest;
        }
    }

    @Nullable
    private static BlockState chestState(HitchedVehicle vehicle, int slot) {
        ItemStack chest = vehicle.chestItem(slot);
        if (chest.isEmpty()) return null;
        BlockState state = Block.byItem(chest.getItem()).defaultBlockState();
        if (state.getBlock() instanceof BarrelBlock) state = state.setValue(BarrelBlock.FACING, Direction.UP);
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) state = state.setValue(HorizontalDirectionalBlock.FACING, Direction.WEST);
        if (state.hasProperty(ChestBlock.TYPE)) {
            state = state.setValue(ChestBlock.TYPE, !vehicle.hasDoubleChest() ? ChestType.SINGLE : slot == 0 ? ChestType.LEFT : ChestType.RIGHT);
        }
        return state;
    }

    private static boolean hasChest(VehicleRenderState state, int slot) {
        //? if >=26.1 {
        //return !state.chests[slot].isEmpty();
        //?} else
        return state.chests[slot] != null;
    }

    private static void draw(VehicleRenderState state, PoseStack poseStack, Output output) {
        if (state.hitched) drawHitch(state, poseStack, output);
        poseStack.pushPose();
        poseStack.translate(0.0, state.rest, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(state.tilt));
        if (state.hurt > 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(state.hurt) * state.hurt * state.damage / 20.0F * state.hurtDirection));
        }
        drawModel(state, state.hitched ? VehicleModel.Piece.BODY : VehicleModel.Piece.PARKED, poseStack, output);
        for (int slot = 0; slot < state.kind.chests.size(); slot++) {
            if (!hasChest(state, slot)) continue;
            Vec3 spot = state.kind.chests.get(slot);
            poseStack.pushPose();
            poseStack.translate(-spot.x, spot.y, -spot.z);
            if (state.barrels[slot]) poseStack.scale(BARREL_SCALE, BARREL_SCALE, BARREL_SCALE);
            poseStack.translate(-0.5F, 0.0F, -0.5F);
            output.chest(slot);
            poseStack.popPose();
        }
        if (!state.tool.isEmpty()) drawTools(poseStack, output);
        poseStack.popPose();
    }

    private static void drawTools(PoseStack poseStack, Output output) {
        for (int side = -1; side <= 1; side++) {
            poseStack.pushPose();
            poseStack.translate(side, CROSSBAR_HEIGHT, CROSSBAR_BEHIND);
            poseStack.mulPose(Axis.XP.rotationDegrees(-TOOL_LEAN));
            poseStack.translate(0.0F, -TOOL_DROP, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(-135.0F));
            poseStack.scale(TOOL_SCALE, TOOL_SCALE, TOOL_SCALE);
            output.tool();
            poseStack.popPose();
        }
    }

    private static void drawHitch(VehicleRenderState state, PoseStack poseStack, Output output) {
        VehicleKind kind = state.kind;
        Vec3 hinge = new Vec3(0.0, SHAFT_HEIGHT, kind.shaftHinge).xRot(state.tilt * Mth.DEG_TO_RAD).yRot(-state.yaw * Mth.DEG_TO_RAD).add(0.0, state.rest, 0.0);
        Vec3 tip = new Vec3(0.0, SHAFT_HEIGHT, kind.shaftTip).yRot(-state.horseYaw * Mth.DEG_TO_RAD).add(state.horsePosition);
        Vec3 shaft = tip.subtract(hinge);
        float length = (float) (shaft.length() / (kind.hitchLength + kind.shaftTip - kind.shaftHinge));

        poseStack.pushPose();
        poseStack.translate(hinge.x, hinge.y, hinge.z);
        poseStack.mulPose(Axis.YP.rotation(Mth.PI + (float) Mth.atan2(shaft.x, shaft.z)));
        poseStack.mulPose(Axis.XP.rotation((float) Mth.atan2(shaft.y, shaft.horizontalDistance())));
        poseStack.scale(1.0F, 1.0F, length);
        poseStack.translate(0.0, -SHAFT_HEIGHT, kind.shaftHinge);
        drawModel(state, VehicleModel.Piece.SHAFTS, poseStack, output);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(state.horsePosition.x, state.horsePosition.y, state.horsePosition.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.horseYaw));
        if (state.horseTilt != null) {
            state.horseTilt.apply(poseStack);
            poseStack.translate(0.0, state.horseTilt.pose().bodyLift() / 16.0F, 0.0);
        }
        poseStack.translate(0.0, 0.0, kind.hitchLength);
        drawModel(state, VehicleModel.Piece.HARNESS, poseStack, output);
        poseStack.popPose();
    }

    private static void drawModel(VehicleRenderState state, VehicleModel.Piece piece, PoseStack poseStack, Output output) {
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -GROUND, 0.0F);
        output.model(new VehicleModel.Pose(piece, state.wheelAngle, state.wheelRest));
        poseStack.popPose();
    }

    private interface Output {
        void model(VehicleModel.Pose pose);

        void chest(int slot);

        void tool();
    }
}
