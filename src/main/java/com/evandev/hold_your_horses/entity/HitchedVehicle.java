package com.evandev.hold_your_horses.entity;

import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import com.evandev.hold_your_horses.CommonClass;
import com.evandev.hold_your_horses.Constants;
import com.evandev.hold_your_horses.ModRegistry;
import com.evandev.hold_your_horses.compat.carryon.CarryOnCompat;
import com.evandev.hold_your_horses.item.VehicleItem;
import com.evandev.hold_your_horses.horse.HorseMotion;
import com.evandev.hold_your_horses.horse.RiderInput;
import com.evandev.hold_your_horses.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=26.1 {
/*import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
//?}
//? if >=26.3 {
/*import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.entity.LinearInterpolationHandler;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
//? if >=26.3
//import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if >=26.3
//import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public class HitchedVehicle extends VehicleEntity {
    private static final EntityDataAccessor<String> VEHICLE_ITEM = SynchedEntityData.defineId(HitchedVehicle.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> PULLER = SynchedEntityData.defineId(HitchedVehicle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> REAR_CHEST = SynchedEntityData.defineId(HitchedVehicle.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> FRONT_CHEST = SynchedEntityData.defineId(HitchedVehicle.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> TOOL = SynchedEntityData.defineId(HitchedVehicle.class, EntityDataSerializers.ITEM_STACK);

    private static final ResourceLocation DRAG = Constants.id("hitched_vehicle");
    private static final float SHAFT_GIVE = 0.35F;
    private static final float MAX_SWING = 15.0F;
    private static final float MAX_TILT = 30.0F;
    private static final float DRIVER_TURN_SPEED = 4.0F;
    private static final double SNAP_DISTANCE = 1.5;
    private static final double REHITCH_RANGE = 4.0;
    private static final double ROLL_SOUND_DISTANCE = 1.8;
    private static final double WHEEL_SPREAD = 0.95;
    private static final double GROUND_SEARCH = 1.6;
    private static final double HIDDEN_CHEST_HEIGHT = 0.45;
    private static final float WHEEL_REST_STEP = 0.2F;
    private static final int SETTLE_INTERVAL = 20;
    private static final double FULL_REACH_STEP = 0.1;
    private static final double FLOAT_DRAFT = 0.45;
    private static final double SWIM_LIFT = 0.75;
    private static final double MAX_DROP = 3.0;

    public final VehicleKind kind;
    private final CargoChest[] cargo;
    @Nullable
    private UUID pullerId;
    private int seenPullerTick = -1;
    private boolean followPending;
    //? if <26.1 {
    private int lerpSteps;
    private Vec3 lerpTarget = Vec3.ZERO;
    private float lerpYaw;
    //?} else if <26.3 {
    //private final InterpolationHandler interpolation = new InterpolationHandler(this, 3, this::snapWhenPulled);
    //?}
    private double soundDistance;
    private final Set<Entity> toCarry = new HashSet<>();
    private float carriedTurn;
    public float wheelAngle;
    public float wheelAngleO;
    public float tilt;
    public float tiltO;
    public float wheelRest = 1.0F;
    public float wheelRestO = 1.0F;
    private double restY = Double.NaN;
    private double restYO = Double.NaN;
    private double reach;
    private Vec3 pulledFrom = Vec3.ZERO;
    private Vec3 settledAt = Vec3.ZERO;
    private float settledYaw;
    private double frontGround;
    private double rearGround;

    public HitchedVehicle(EntityType<? extends HitchedVehicle> type, Level level, VehicleKind kind) {
        super(type, level);
        this.kind = kind;
        this.cargo = new CargoChest[kind.chests.size()];
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VEHICLE_ITEM, "");
        builder.define(PULLER, 0);
        builder.define(REAR_CHEST, ItemStack.EMPTY);
        builder.define(FRONT_CHEST, ItemStack.EMPTY);
        builder.define(TOOL, ItemStack.EMPTY);
    }

    public VehicleItem vehicleItem() {
        ResourceLocation id = ResourceLocation.tryParse(this.entityData.get(VEHICLE_ITEM));
        return id != null && ModRegistry.item(id) instanceof VehicleItem item && item.kind == kind ? item : ModRegistry.defaultItem(kind);
    }

    public void setVehicleItem(VehicleItem item) {
        this.entityData.set(VEHICLE_ITEM, BuiltInRegistries.ITEM.getKey(item).toString());
    }

    public ItemStack chestItem(int slot) {
        return this.entityData.get(slot == 0 ? REAR_CHEST : FRONT_CHEST);
    }

    public boolean hasDoubleChest() {
        if (kind.chests.size() < 2) return false;
        ItemStack rear = chestItem(0);
        return Block.byItem(rear.getItem()) instanceof ChestBlock && chestItem(1).is(rear.getItem());
    }

    public boolean carries(CargoChest chest) {
        if (isRemoved()) return false;
        for (CargoChest carried : cargo) {
            if (carried == chest) return true;
        }
        return false;
    }

    private void setChest(int slot, @Nullable CargoChest chest) {
        cargo[slot] = chest;
        this.entityData.set(slot == 0 ? REAR_CHEST : FRONT_CHEST, chest == null ? ItemStack.EMPTY : chest.item().copy());
    }

    @Nullable
    public AbstractHorse puller() {
        if (level().isClientSide()) {
            return level().getEntity(this.entityData.get(PULLER)) instanceof AbstractHorse horse ? horse : null;
        }
        if (pullerId == null) return null;
        return ((ServerLevel) level()).getEntity(pullerId) instanceof AbstractHorse horse && horse.isAlive() ? horse : null;
    }

    public boolean isHitched() {
        return this.entityData.get(PULLER) != 0;
    }

    public static boolean canPull(AbstractHorse horse) {
        return ModTags.matches(horse, ModTags.EntityTypes.PULLS_VEHICLES) && horse.isTamed() && !horse.isBaby() && horse.isAlive()
                && VehicleHitch.vehicleOf(horse) == null;
    }

    public void hitch(AbstractHorse horse) {
        pullerId = horse.getUUID();
        link(horse);
        level().playSound(null, horse, VehicleSounds.hitch(), SoundSource.NEUTRAL, 0.8F, 0.8F);
        gameEvent(GameEvent.EQUIP);
    }

    private void link(AbstractHorse horse) {
        this.entityData.set(PULLER, horse.getId());
        VehicleHitch.set(horse, this);
        AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(DRAG, kind.drag, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    public void unhitch() {
        AbstractHorse horse = puller();
        if (horse != null) {
            release(horse);
            level().playSound(null, horse, VehicleSounds.unhitch(), SoundSource.NEUTRAL, 0.8F, 0.8F);
        }
        pullerId = null;
        this.entityData.set(PULLER, 0);
    }

    private void dropMissingPuller() {
        if (pullerId != null && ((ServerLevel) level()).getEntity(pullerId) instanceof LivingEntity dead && !dead.isAlive()) pullerId = null;
        if (isHitched()) this.entityData.set(PULLER, 0);
    }

    private static void release(AbstractHorse horse) {
        VehicleHitch.set(horse, null);
        AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(DRAG);
    }

    public void placeBehind(AbstractHorse horse) {
        float yaw = horse.yBodyRot;
        Vec3 spot = horse.position().subtract(forward(yaw).scale(kind.hitchLength));
        moveTo(spot.x, spot.y, spot.z, yaw, 0.0F);
        setOldPosAndRot();
    }

    @Override
    public void tick() {
        if (getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
        if (getDamage() > 0.0F) setDamage(getDamage() - 1.0F);
        super.tick();
        wheelAngleO = wheelAngle;
        tiltO = tilt;
        wheelRestO = wheelRest;
        restYO = restY;
        if (!level().isClientSide() && kind == VehicleKind.WAGON) boardMobs();

        AbstractHorse horse = puller();
        if (horse == null) {
            followPending = false;
            if (!level().isClientSide()) dropMissingPuller();
            tickParked();
            return;
        }
        if (VehicleHitch.vehicleOf(horse) != this) {
            if (level().isClientSide()) VehicleHitch.set(horse, this);
            else link(horse);
        }
        if (!level().isClientSide() && hasDriver()) {
            if (horse.isEating()) horse.setEating(false);
            if (horse.isStanding()) HorseMotion.stand(horse, false);
        }
        cancelLerp();
        if (horse.tickCount == seenPullerTick) {
            followPending = true;
        } else {
            follow(horse);
        }
    }

    public void onPullerTicked(AbstractHorse horse) {
        if (!followPending) return;
        followPending = false;
        follow(horse);
        for (Entity passenger : getPassengers()) {
            positionRider(passenger);
        }
    }

    private void follow(AbstractHorse horse) {
        seenPullerTick = horse.tickCount;
        Vec3 before = position();
        Vec3 pivot = horse.position();
        float behind = Mth.wrapDegrees(horse.yBodyRot - getYRot());
        float yaw = getYRot() + Math.clamp(behind * (1.0F - SHAFT_GIVE), -MAX_SWING, MAX_SWING);
        double climb = Double.isNaN(restY) ? 0.0 : Math.clamp(pivot.y - restY, -kind.hitchLength * 0.6, kind.hitchLength * 0.6);
        double wantedReach = Math.sqrt(kind.hitchLength * kind.hitchLength - climb * climb);
        double pulled = Math.min(1.0, pivot.subtract(pulledFrom).horizontalDistance() / FULL_REACH_STEP);
        pulledFrom = pivot;
        reach = reach == 0.0 ? wantedReach : reach + (wantedReach - reach) * 0.3 * pulled;
        Vec3 target = pivot.subtract(forward(yaw).scale(reach));

        double fall = isInWater() ? floatBeside(horse) : isOverDrop(pivot.y) ? hangFrom(pivot.y) : fall(getDeltaMovement().y);
        Vec3 step = new Vec3(target.x - getX(), fall, target.z - getZ());
        if (step.horizontalDistanceSqr() > 16.0) {
            setPos(target.x, pivot.y, target.z);
        } else {
            move(MoverType.SELF, step);
            if (new Vec3(target.x - getX(), 0.0, target.z - getZ()).length() > SNAP_DISTANCE || Math.abs(pivot.y - getY()) > MAX_DROP) {
                setPos(target.x, pivot.y, target.z);
            }
        }
        setDeltaMovement(0.0, onGround() ? 0.0 : fall, 0.0);
        resetFallDistance();
        setYRot(yaw);
        settle(horse);
        carryPassengerRotation();
        roll(before);
        if (!level().isClientSide() && kind == VehicleKind.PLOW && position().subtract(before).horizontalDistanceSqr() > 1.0E-4) {
            PlowWork.run(this, (ServerLevel) level(), horse.getControllingPassenger() instanceof ServerPlayer driver ? driver : null);
        }
    }

    private double fall(double speed) {
        if (isNoGravity()) return 0.0;
        return isInWater() ? Math.max(speed - 0.02, -0.1) : (speed - 0.08) * 0.98;
    }

    private boolean isOverDrop(double pullerY) {
        AABB box = getBoundingBox();
        return level().noCollision(this, box.setMinY(Math.min(box.minY, pullerY - MAX_DROP)));
    }

    private double hangFrom(double pullerY) {
        double lift = pullerY - getY();
        return lift > 0.0 ? Math.min(lift * 0.4, 0.3) : Math.max(fall(getDeltaMovement().y), lift);
    }

    private double floatBeside(AbstractHorse horse) {
        double limit = horse.onGround() ? horse.getY() : horse.getY() + SWIM_LIFT;
        double lift = Math.min(waterSurface() - FLOAT_DRAFT, limit) - getY();
        return Math.clamp(lift * 0.4, -0.2, 0.3);
    }

    private double waterSurface() {
        BlockPos.MutableBlockPos pos = blockPosition().mutable();
        if (!level().getFluidState(pos).is(FluidTags.WATER)) pos.move(Direction.UP);
        double surface = getY();
        while (level().getFluidState(pos).is(FluidTags.WATER)) {
            surface = pos.getY() + level().getFluidState(pos).getHeight(level(), pos);
            pos.move(Direction.UP);
        }
        return surface;
    }

    private void tickParked() {
        reach = 0.0;
        Vec3 before = position();
        if (level().isClientSide()) {
            //? if <26.1 {
            if (lerpSteps > 0) {
                lerpPositionAndRotationStep(lerpSteps, lerpTarget.x, lerpTarget.y, lerpTarget.z, lerpYaw, 0.0);
                lerpSteps--;
            }
            //?} else if <26.3 {
            //interpolation.interpolate();
            //?}
        } else {
            Vec3 motion = getDeltaMovement();
            double fall = fall(motion.y);
            setDeltaMovement(motion.x * 0.5, fall, motion.z * 0.5);
            move(MoverType.SELF, getDeltaMovement());
            if (onGround()) setDeltaMovement(getDeltaMovement().multiply(1.0, 0.0, 1.0));
        }
        settle(null);
        carryPassengerRotation();
        roll(before);
    }

    private void settle(@Nullable AbstractHorse horse) {
        if (Double.isNaN(restY) || tickCount % SETTLE_INTERVAL == 0 || settledYaw != getYRot() || settledAt.distanceToSqr(position()) > 1.0E-6) {
            settledAt = position();
            settledYaw = getYRot();
            frontGround = groundAt(kind.frontAxle);
            rearGround = kind.rearAxle == kind.frontAxle ? frontGround : groundAt(kind.rearAxle);
        }
        double wheelbase = kind.frontAxle - kind.rearAxle;
        double ground = wheelbase == 0.0 ? frontGround : rearGround + (frontGround - rearGround) * -kind.rearAxle / wheelbase;
        restY = Double.isNaN(restY) ? ground : restY + (ground - restY) * 0.35;
        restY = Math.clamp(restY, getY() - GROUND_SEARCH, getY() + GROUND_SEARCH);
        if (Double.isNaN(restYO)) restYO = restY;

        double slope = wheelbase != 0.0 ? Mth.atan2(frontGround - rearGround, wheelbase)
                : horse != null ? Mth.atan2(horse.getY() - restY, kind.hitchLength) : 0.0;
        tilt += (Math.clamp((float) (slope * Mth.RAD_TO_DEG), -MAX_TILT, MAX_TILT) - tilt) * 0.3F;
    }

    private double groundAt(double ahead) {
        double highest = Double.NEGATIVE_INFINITY;
        for (double side : new double[]{-WHEEL_SPREAD, WHEEL_SPREAD}) {
            Vec3 wheel = toWorld(new Vec3(side, 0.0, ahead));
            BlockHitResult hit = level().clip(new ClipContext(wheel.add(0.0, 1.25, 0.0), wheel.add(0.0, -GROUND_SEARCH, 0.0),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) highest = Math.max(highest, hit.getLocation().y);
        }
        return highest == Double.NEGATIVE_INFINITY || isInWater() ? Math.max(highest, getY()) : highest;
    }

    public double restHeight(float partialTick) {
        return Double.isNaN(restY) ? 0.0 : Mth.lerp(partialTick, restYO, restY) - Mth.lerp(partialTick, yo, getY());
    }

    private Vec3 lean(Vec3 local) {
        return local.xRot(tilt * Mth.DEG_TO_RAD);
    }

    private void boardMobs() {
        AbstractHorse horse = puller();
        if (driver() != null || horse != null && horse.getControllingPassenger() instanceof Player) return;
        for (Entity entity : level().getEntities(this, getBoundingBox().inflate(0.2, -0.01, 0.2), EntitySelector.pushableBy(this))) {
            if (entity instanceof LivingEntity && !(entity instanceof Player) && !(entity instanceof WaterAnimal) && !entity.isPassenger() && !entity.isVehicle()
                    && entity.getBbWidth() < WagonSeats.BIG && !ModTags.matches(entity, ModTags.EntityTypes.PULLS_VEHICLES)) {
                entity.startRiding(this);
            }
        }
    }

    private void roll(Vec3 before) {
        Vec3 moved = position().subtract(before);
        double distance = moved.dot(forward(getYRot()));
        if (level().isClientSide()) {
            wheelAngle += (float) (distance / 0.5625);
            wheelRest = Math.clamp(wheelRest + (Math.abs(distance) < 0.003 ? WHEEL_REST_STEP : -WHEEL_REST_STEP), 0.0F, 1.0F);
            return;
        }
        soundDistance += Math.abs(distance);
        if (soundDistance > ROLL_SOUND_DISTANCE && onGround()) {
            soundDistance = 0.0;
            playSound(VehicleSounds.roll(), 0.25F, 0.55F + random.nextFloat() * 0.15F);
        }
    }

    private void carryPassengerRotation() {
        toCarry.clear();
        float turned = Mth.wrapDegrees(getYRot() - yRotO);
        if (Math.abs(turned) < 1.0E-3F) return;
        carriedTurn = turned;
        toCarry.addAll(getPassengers());
        Player driver = driver();
        if (driver != null && !carriesDriverView()) toCarry.remove(driver);
    }

    private boolean carriesDriverView() {
        AbstractHorse horse = puller();
        return horse == null || HorseMotion.steersWithKeys(horse);
    }

    private static Vec3 forward(float yaw) {
        return Vec3.directionFromRotation(0.0F, yaw);
    }

    Vec3 toWorld(Vec3 local) {
        return position().add(local.yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    @Nullable
    private Player driver() {
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof Player player) return player;
        }
        return null;
    }

    public static boolean isInUse(Entity entity) {
        HitchedVehicle vehicle = entity instanceof HitchedVehicle self ? self : entity instanceof AbstractHorse horse ? VehicleHitch.vehicleOf(horse) : null;
        return vehicle != null && vehicle.isVehicle();
    }

    public static boolean isPulling(Entity puller, Entity rider) {
        return rider.getVehicle() instanceof HitchedVehicle vehicle && vehicle.puller() == puller;
    }

    public boolean isDriver(Entity entity) {
        return driver() == entity;
    }

    public boolean hasDriver() {
        return driver() != null;
    }

    public void steer(AbstractHorse horse) {
        if (horse.getControllingPassenger() instanceof Player) return;
        Player driver = driver();
        if (driver == null) {
            HorseMotion.of(horse).stop();
            if (!horse.isLeashed()) {
                horse.getNavigation().stop();
                horse.setZza(0.0F);
                horse.setXxa(0.0F);
                horse.setSpeed(0.0F);
            }
            return;
        }
        horse.getNavigation().stop();
        horse.setXxa(0.0F);
        if (HorseMotion.steersWithKeys(horse)) {
            drive(horse, driver);
            return;
        }
        float input = RiderInput.forward(driver);
        HorseMotion motion = HorseMotion.of(horse);
        motion.updatePace(horse, 0.0F, input, driver.isSprinting());
        if (Math.abs(input) < 0.01F) {
            horse.setZza(0.0F);
            horse.setSpeed(0.0F);
            return;
        }
        if (horse.isEating()) horse.setEating(false);
        float turn = Math.clamp(Mth.wrapDegrees(driver.getYRot() - horse.yBodyRot), -DRIVER_TURN_SPEED, DRIVER_TURN_SPEED);
        float yaw = horse.yBodyRot + turn;
        horse.setYRot(yaw);
        horse.setYBodyRot(yaw);
        horse.setYHeadRot(yaw);
        horse.setSpeed((float) horse.getAttributeValue(Attributes.MOVEMENT_SPEED) * motion.pace());
        horse.setZza(HorseMotion.thrust(horse, input));
    }

    private void drive(AbstractHorse horse, Player driver) {
        HorseMotion motion = HorseMotion.of(horse);
        float forward = RiderInput.forward(driver);
        float thrust = HorseMotion.thrust(horse, forward);
        motion.updatePace(horse, 0.0F, forward, driver.isSprinting());
        float yaw = motion.steer(horse.yBodyRot, RiderInput.strafe(driver));
        horse.setYRot(yaw);
        horse.setYBodyRot(yaw);
        horse.setYHeadRot(yaw);
        horse.setSpeed((float) horse.getAttributeValue(Attributes.MOVEMENT_SPEED) * motion.pace());
        horse.setZza(thrust);
        if (thrust != 0.0F && horse.isEating()) horse.setEating(false);
    }

    @Override
    public boolean canSprint() {
        AbstractHorse horse = puller();
        return horse != null && HorseMotion.hasPaces(horse);
    }

    public ItemStack tool() {
        return this.entityData.get(TOOL);
    }

    public void setTool(ItemStack tool) {
        this.entityData.set(TOOL, tool);
    }

    void stow(ItemStack stack, BlockPos pos) {
        for (CargoChest chest : cargo) {
            if (chest != null) stack = chest.addItem(stack);
        }
        if (!stack.isEmpty()) Block.popResource(level(), pos, stack);
    }

    ItemStack findCargo(Predicate<ItemStack> wanted) {
        for (CargoChest chest : cargo) {
            if (chest == null) continue;
            for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                if (wanted.test(chest.getItem(slot))) return chest.getItem(slot);
            }
        }
        return ItemStack.EMPTY;
    }

    private InteractionResult changeTool(Player player, InteractionHand hand, ItemStack held) {
        boolean fits = PlowTool.of(held) != null;
        if (!fits && (!held.isEmpty() || hand != InteractionHand.MAIN_HAND || tool().isEmpty())) return InteractionResult.PASS;
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        ItemStack removed = tool();
        setTool(fits ? held.split(1) : ItemStack.EMPTY);
        if (player.getItemInHand(hand).isEmpty()) player.setItemInHand(hand, removed);
        //? if >=26.3 {
        //else player.getInventory().placeItemBackInInventory(removed, Prediction.SERVER_ONLY);
        //?} else
        else player.getInventory().placeItemBackInInventory(removed);
        playSound(VehicleSounds.fit(), 0.8F, fits ? 1.0F : 0.8F);
        gameEvent(GameEvent.EQUIP, player);
        return InteractionResult.CONSUME;
    }

    @Override
    //? if >=26.1 {
    /*public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand, @NotNull Vec3 location) {
        InteractionResult result = super.interact(player, hand, location);
    *///?} else {
    public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
    //?}
        if (result != InteractionResult.PASS) return result;
        ItemStack held = player.getItemInHand(hand);
        boolean client = level().isClientSide();

        if (CarryOnCompat.isCarrying(player) && (player.isSecondaryUseActive() || !kind.chests.isEmpty() && CarryOnCompat.isCarryingBlock(player))) {
            if (!client && hand == InteractionHand.MAIN_HAND) CarryOnCompat.placeInVehicle((ServerPlayer) player, this);
            return CommonClass.success(client);
        }
        if (player.isSecondaryUseActive()) {
            if (!kind.chests.isEmpty() && held.is(ModTags.Items.VEHICLE_CHESTS)) {
                return addChestFromItem(player, held) ? CommonClass.success(client) : InteractionResult.PASS;
            }
            if (hand != InteractionHand.MAIN_HAND || !held.isEmpty()) return InteractionResult.PASS;
            int chest = aimedChest(player);
            if (chest >= 0) {
                if (!client && !CarryOnCompat.takeFromVehicle((ServerPlayer) player, this, chest)) openChest(player, chest);
                return CommonClass.success(client);
            }
            if (!client) toggleHitch(player);
            return CommonClass.success(client);
        }

        if (CarryOnCompat.isCarrying(player)) return InteractionResult.PASS;
        int chest = aimedChest(player);
        if (chest >= 0) {
            if (!client) openChest(player, chest);
            return CommonClass.success(client);
        }
        if (kind == VehicleKind.PLOW) return changeTool(player, hand, held);
        if (!canAddPassenger(player)) return InteractionResult.PASS;
        if (!client) {
            AbstractHorse horse = puller();
            if (driver() == null && horse != null && HorseMotion.steersWithKeys(horse)) player.setYRot(getYRot());
            if (!player.startRiding(this)) return InteractionResult.PASS;
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }

    private void toggleHitch(Player player) {
        if (isHitched()) {
            unhitch();
            return;
        }
        level().getEntitiesOfClass(AbstractHorse.class, getBoundingBox().inflate(REHITCH_RANGE), HitchedVehicle::canPull).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr))
                .ifPresentOrElse(this::hitch, () -> CommonClass.actionBar(player, Component.translatable("message.hold_your_horses.vehicle.no_puller")));
    }

    private int freeChestSlot() {
        for (int slot = 0; slot < kind.chests.size(); slot++) {
            if (chestItem(slot).isEmpty()) return slot;
        }
        return -1;
    }

    private int aimedFreeSlot(Player player) {
        int free = freeChestSlot();
        if (free < 0) return free;
        Vec3 eye = toLocal(player.getEyePosition());
        Vec3 end = toLocal(player.getEyePosition().add(player.getViewVector(1.0F).scale(player.entityInteractionRange() + 2.0)));
        AABB bed = null;
        for (Vec3 base : kind.chests) {
            AABB half = new AABB(base.x - 0.5, base.y - 0.25, base.z - 0.5, base.x + 0.5, base.y + HIDDEN_CHEST_HEIGHT, base.z + 0.5);
            bed = bed == null ? half : bed.minmax(half);
        }
        Vec3 aimed = bed.clip(eye, end).orElse(eye);
        if (aimed.y > bed.maxY - 1.0E-4) aimed = bed.setMinY(bed.minY + 0.25).clip(end, eye).orElse(aimed);
        double aimedZ = aimed.z;
        for (int slot = 0; slot < kind.chests.size(); slot++) {
            if (!chestItem(slot).isEmpty()) continue;
            if (Math.abs(kind.chests.get(slot).z - aimedZ) < Math.abs(kind.chests.get(free).z - aimedZ)) free = slot;
        }
        return free;
    }

    public boolean hasRoomForChest() {
        return freeChestSlot() >= 0;
    }

    private boolean addChestFromItem(Player player, ItemStack held) {
        if (freeChestSlot() < 0) return false;
        if (level().isClientSide()) return true;
        if (!addChest(player, CargoChest.fromItem(this, held))) return false;
        held.consume(1, player);
        return true;
    }

    public boolean addChest(Player player, @Nullable CargoChest chest) {
        int slot = aimedFreeSlot(player);
        if (chest == null || slot < 0) return false;
        setChest(slot, chest);
        playSound(VehicleSounds.load(level(), Block.byItem(chest.item().getItem()).defaultBlockState()), 1.0F, 0.8F);
        gameEvent(GameEvent.EQUIP);
        return true;
    }

    @Nullable
    public CargoChest cargo(int slot) {
        return cargo[slot];
    }

    public void removeChest(int slot) {
        setChest(slot, null);
    }

    private void openChest(Player player, int slot) {
        CargoChest chest = cargo[slot];
        if (chest == null) return;
        if (chest.isEnder()) {
            player.openMenu(new SimpleMenuProvider((id, inventory, user) -> ChestMenu.threeRows(id, inventory, user.getEnderChestInventory()), chest.item().getHoverName()));
            return;
        }
        Container contents = chest;
        Component title = chest.item().getHoverName();
        CargoChest rear = cargo[0];
        CargoChest front = hasDoubleChest() ? cargo[1] : null;
        if (rear != null && front != null && rear.getContainerSize() + front.getContainerSize() <= 54) {
            contents = new CompoundContainer(rear, front);
            CargoChest named = rear.item().has(DataComponents.CUSTOM_NAME) ? rear : front;
            title = named.item().has(DataComponents.CUSTOM_NAME) ? named.item().getHoverName() : Component.translatable("container.chestDouble");
        }
        Container opened = contents;
        player.openMenu(new SimpleMenuProvider((id, inventory, user) -> chestMenu(id, inventory, opened), title));
        gameEvent(GameEvent.CONTAINER_OPEN, player);
        //? if >=26.1 {
        //PiglinAi.angerNearbyPiglins((ServerLevel) level(), player, true);
        //?} else
        PiglinAi.angerNearbyPiglins(player, true);
    }

    private static AbstractContainerMenu chestMenu(int id, Inventory inventory, Container chest) {
        int rows = chest.getContainerSize() / 9;
        MenuType<ChestMenu> type = switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
        return new ChestMenu(type, id, inventory, chest, rows);
    }

    public int aimedChest(Player player) {
        Vec3 eye = toLocal(player.getEyePosition());
        Vec3 end = toLocal(player.getEyePosition().add(player.getViewVector(1.0F).scale(player.entityInteractionRange() + 2.0)));
        boolean openEnd = kind == VehicleKind.PLOW && Math.abs(eye.z) > Math.abs(eye.x);
        double hidden = openEnd ? 0.0 : HIDDEN_CHEST_HEIGHT;
        int aimed = -1;
        double nearest = Double.MAX_VALUE;
        for (int slot = 0; slot < kind.chests.size(); slot++) {
            if (chestItem(slot).isEmpty()) continue;
            Vec3 base = kind.chests.get(slot);
            AABB box = new AABB(base.x - 0.45, base.y + hidden, base.z - 0.45, base.x + 0.45, base.y + 0.9, base.z + 0.45);
            double distance = box.contains(eye) ? 0.0 : box.clip(eye, end).map(eye::distanceToSqr).orElse(Double.MAX_VALUE);
            if (distance < nearest) {
                nearest = distance;
                aimed = slot;
            }
        }
        return aimed;
    }

    private Vec3 toLocal(Vec3 world) {
        return world.subtract(position()).subtract(0.0, restHeight(1.0F), 0.0).yRot(getYRot() * Mth.DEG_TO_RAD).xRot(-tilt * Mth.DEG_TO_RAD);
    }

    @Override
    protected boolean canAddPassenger(@NotNull Entity passenger) {
        if (kind == VehicleKind.WAGON) return WagonSeats.fits(getPassengers(), passenger);
        return kind.seat != null && passenger instanceof Player && getPassengers().isEmpty();
    }

    @Override
    protected @NotNull Vec3 getPassengerAttachmentPoint(@NotNull Entity passenger, @NotNull EntityDimensions dimensions, float scale) {
        return lean(seatOf(passenger)).yRot(-getYRot() * Mth.DEG_TO_RAD).add(0.0, restHeight(1.0F), 0.0);
    }

    private Vec3 seatOf(Entity passenger) {
        return kind == VehicleKind.WAGON || kind.seat == null ? WagonSeats.seat(getPassengers(), passenger) : kind.seat;
    }

    @Override
    protected void positionRider(@NotNull Entity passenger, Entity.@NotNull MoveFunction callback) {
        super.positionRider(passenger, callback);
        HorseMotion.carryView(passenger, toCarry.remove(passenger) ? carriedTurn : 0.0F, getYRot());
        if (!(passenger instanceof LivingEntity living)) return;
        if (kind == VehicleKind.WAGON && WagonSeats.ridesSideways(getPassengers(), passenger)) {
            float sideways = getYRot() + (passenger.getId() % 2 == 0 ? 90.0F : 270.0F);
            living.setYBodyRot(sideways);
            living.setYHeadRot(sideways);
        } else {
            living.setYBodyRot(getYRot());
        }
    }

    @Override
    public void onPassengerTurned(@NotNull Entity passenger) {
        HorseMotion.limitView(passenger, getYRot());
    }

    @Override
    public @NotNull Vec3 getDismountLocationForPassenger(@NotNull LivingEntity passenger) {
        double reach = getBbWidth() / 2.0 + 0.7;
        for (double side : new double[]{reach, -reach}) {
            Vec3 spot = toWorld(new Vec3(side, 0.0, 0.0));
            for (double lift : new double[]{0.0, 0.5, 1.0, -0.5, -1.0}) {
                Vec3 candidate = spot.add(0.0, lift, 0.0);
                AABB box = passenger.getDimensions(passenger.getPose()).makeBoundingBox(candidate);
                if (level().noCollision(passenger, box) && !level().noCollision(passenger, box.move(0.0, -0.6, 0.0))) return candidate;
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    private void cancelLerp() {
        //? if >=26.1 {
        //getInterpolation().cancel();
        //?} else
        lerpSteps = 0;
    }

    //? if >=26.3 {
    /*@Override
    protected @NotNull InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 3);
    }

    @Override
    public void onInterpolationStart(@NotNull InterpolationHandler handler) {
        PositionAndRotation target = handler.target();
        if (target == null || puller() == null || position().distanceToSqr(target.position()) <= 4.0) return;
        setPos(target.position());
        setYRot(target.yRot());
        handler.cancel();
    }
    *///?} else if >=26.1 {
    /*@Override
    public InterpolationHandler getInterpolation() {
        return interpolation;
    }

    private void snapWhenPulled(InterpolationHandler handler) {
        if (puller() == null || position().distanceToSqr(handler.position()) <= 4.0) return;
        setPos(handler.position());
        setYRot(handler.yRot());
        handler.cancel();
    }
    *///?} else {
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        lerpTarget = new Vec3(x, y, z);
        lerpYaw = yaw;
        lerpSteps = steps;
        if (puller() != null && position().distanceToSqr(lerpTarget) > 4.0) {
            setPos(x, y, z);
            setYRot(yaw);
        }
    }

    @Override
    public double lerpTargetX() {
        return lerpSteps > 0 ? lerpTarget.x : getX();
    }

    @Override
    public double lerpTargetY() {
        return lerpSteps > 0 ? lerpTarget.y : getY();
    }

    @Override
    public double lerpTargetZ() {
        return lerpSteps > 0 ? lerpTarget.z : getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return lerpSteps > 0 ? lerpYaw : getYRot();
    }
    //?}

    @Override
    public float maxUpStep() {
        return 1.25F;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.08;
    }

    @Override
    //? if >=26.1 {
    //public boolean canBeCollidedWith(@Nullable Entity other) {
    //?} else
    public boolean canBeCollidedWith() {
        return !isHitched();
    }

    @Override
    public boolean canCollideWith(@NotNull Entity entity) {
        return !isHitched() && super.canCollideWith(entity);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    //? if >=26.3 {
    /*@Override
    public @NotNull MoveSimulationType getMoveSimulationType() {
        return puller() != null ? MoveSimulationType.SERVER_AND_CLIENT : super.getMoveSimulationType();
    }
    *///?}

    @Override
    protected @NotNull MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    //? if <26.1 {
    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        return cullingBox();
    }
    //?}

    public AABB cullingBox() {
        return getBoundingBox().inflate(3.0, 1.0, 3.0);
    }

    @Override
    public @NotNull Item getDropItem() {
        return vehicleItem();
    }

    @Override
    public ItemStack getPickResult() {
        return asItem();
    }

    private ItemStack asItem() {
        ItemStack stack = new ItemStack(vehicleItem());
        return kind == VehicleKind.PLOW ? VehicleItem.fitTool(stack, tool()) : stack;
    }

    @Override
    protected @NotNull Component getTypeName() {
        return new ItemStack(vehicleItem()).getHoverName();
    }

    @Override
    //? if >=26.1 {
    /*protected void destroy(@NotNull ServerLevel level, @NotNull DamageSource source) {
        kill(level);
        if (!level.getGameRules().get(GameRules.ENTITY_DROPS)) return;
    *///?} else {
    protected void destroy(@NotNull DamageSource source) {
        kill();
        if (!level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) return;
    //?}
        ItemStack stack = asItem();
        if (hasCustomName()) stack.set(DataComponents.CUSTOM_NAME, getCustomName());
        drop(stack);
    }

    private void drop(ItemStack stack) {
        //? if >=26.1 {
        //spawnAtLocation((ServerLevel) level(), stack);
        //?} else
        spawnAtLocation(stack);
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy()) {
            for (int slot = 0; slot < cargo.length; slot++) {
                CargoChest chest = cargo[slot];
                if (chest == null) continue;
                setChest(slot, null);
                drop(chest.item().copy());
                Containers.dropContents(level(), this, chest);
            }
            unhitch();
        } else if (!level().isClientSide()) {
            AbstractHorse horse = puller();
            if (horse != null) release(horse);
        }
        super.remove(reason);
    }

    //? if >=26.1 {
    /*@Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        output.putString("Item", BuiltInRegistries.ITEM.getKey(vehicleItem()).toString());
        output.storeNullable("Puller", UUIDUtil.CODEC, pullerId);
        if (kind == VehicleKind.PLOW) output.store("Tool", ItemStack.OPTIONAL_CODEC, tool());
        ValueOutput.ValueOutputList chests = output.childrenList("Chests");
        for (int slot = 0; slot < cargo.length; slot++) {
            if (cargo[slot] == null) continue;
            ValueOutput chest = chests.addChild();
            cargo[slot].save(chest);
            chest.putByte("ChestSlot", (byte) slot);
        }
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        this.entityData.set(VEHICLE_ITEM, input.getStringOr("Item", ""));
        pullerId = input.read("Puller", UUIDUtil.CODEC).orElse(null);
        if (kind == VehicleKind.PLOW) setTool(input.read("Tool", ItemStack.OPTIONAL_CODEC).orElseGet(() -> new ItemStack(Items.IRON_HOE)));
        for (int slot = 0; slot < cargo.length; slot++) setChest(slot, null);
        for (ValueInput chest : input.childrenListOrEmpty("Chests")) {
            int slot = chest.getByteOr("ChestSlot", (byte) 0);
            if (slot >= 0 && slot < cargo.length) setChest(slot, CargoChest.load(this, chest));
        }
    }
    *///?} else {
    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putString("Item", BuiltInRegistries.ITEM.getKey(vehicleItem()).toString());
        if (pullerId != null) tag.putUUID("Puller", pullerId);
        ListTag chests = new ListTag();
        for (int slot = 0; slot < cargo.length; slot++) {
            if (cargo[slot] == null) continue;
            CompoundTag chest = cargo[slot].save(registryAccess());
            chest.putByte("ChestSlot", (byte) slot);
            chests.add(chest);
        }
        if (!chests.isEmpty()) tag.put("Chests", chests);
        if (kind == VehicleKind.PLOW) tag.put("Tool", tool().saveOptional(registryAccess()));
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        this.entityData.set(VEHICLE_ITEM, tag.getString("Item"));
        pullerId = tag.hasUUID("Puller") ? tag.getUUID("Puller") : null;
        if (kind == VehicleKind.PLOW) {
            setTool(tag.contains("Tool") ? ItemStack.parseOptional(registryAccess(), tag.getCompound("Tool")) : new ItemStack(Items.IRON_HOE));
        }
        for (int slot = 0; slot < cargo.length; slot++) setChest(slot, null);
        for (Tag entry : tag.getList("Chests", Tag.TAG_COMPOUND)) {
            CompoundTag chest = (CompoundTag) entry;
            int slot = chest.getByte("ChestSlot");
            if (slot >= 0 && slot < cargo.length) setChest(slot, CargoChest.load(this, chest, registryAccess()));
        }
    }
    //?}
}
