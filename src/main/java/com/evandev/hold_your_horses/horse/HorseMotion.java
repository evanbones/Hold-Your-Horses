package com.evandev.hold_your_horses.horse;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.LivingEntity;
import com.evandev.hold_your_horses.entity.HitchedVehicle;
import com.evandev.hold_your_horses.entity.VehicleHitch;
import com.evandev.hold_your_horses.config.ModConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Player;

public class HorseMotion {
    public static final float IDLE_TURN_SPEED = 8.0F;
    public static final float WALK_TURN_SPEED = 7.0F;
    public static final double SHORTEST_STROLL = 2.5;

    private static final float MAX_LOOK = 85.0F;
    private static final int SHORTEST_REAR = 14;
    private static final int LONGEST_REAR = 32;
    //? if >=26.1
    //private static final int STAND_MARGIN = 8;
    private static final double STILL = 0.04;
    private static final float GALLOP_PACE = 1.0F;
    private static final float START_PACE = 0.15F;
    private static final float SPEED_UP = 0.05F;
    private static final float SLOW_DOWN = 0.1F;
    private static final float STANDING_TURN = 5.5F;
    private static final float TROT_TURN = 4.5F;
    private static final float GALLOP_TURN = 3.0F;
    private static final float TURN_ACCELERATION = 0.8F;
    private static final float BACKING_THRUST = -0.4F;
    private static final float VANILLA_BACKING_THRUST = -0.25F;
    private static final float DEAD_ZONE = 0.01F;
    private static final float FULL_INPUT = 0.98F;

    private static float localViewStep;
    private static int localViewTick = -1;

    private float pace;
    private float turn;
    private float carriedTurn;
    private boolean rearing;
    private boolean rearSpent;
    private int rearTicks;
    private double lastX;
    private double lastZ;
    private boolean still;

    public static boolean isHorse(Entity entity) {
        return entity instanceof AbstractHorse && !(entity instanceof Camel) && !(entity instanceof Llama);
    }

    public static boolean steersWithKeys(Entity entity) {
        return isHorse(entity) && ModConfig.riding().keySteering;
    }

    public static boolean hasPaces(Entity entity) {
        return isHorse(entity) && ModConfig.riding().trotAndGallop;
    }

    public static boolean rearsOnCommand(Entity entity) {
        return isHorse(entity) && ModConfig.riding().rearOnCommand;
    }

    public static boolean wandersCalmly(Entity entity) {
        return isHorse(entity) && ModConfig.riding().calmWandering;
    }

    public static boolean bodyFollowsGradually(Entity entity) {
        return wandersCalmly(entity) || steersWithKeys(entity) && (entity.isVehicle() || HitchedVehicle.isInUse(entity));
    }

    public static HorseMotion of(AbstractHorse horse) {
        return ((HorseMotionHolder) horse).hold_your_horses$motion();
    }

    public static void limitView(Entity rider, float forward) {
        rider.yRotO -= clampView(rider, forward);
    }

    public static void carryView(Entity rider, float turned, float forward) {
        if (turned != 0.0F) {
            rider.setYRot(rider.getYRot() + turned);
            rider.setYHeadRot(rider.getYHeadRot() + turned);
        }
        if (!(rider instanceof Player player) || !player.isLocalPlayer()) return;
        float step = turned - clampView(rider, forward);
        localViewStep = localViewTick == rider.tickCount ? localViewStep + step : step;
        localViewTick = rider.tickCount;
    }

    public static float localView(Player rider, float partialTick) {
        float step = localViewTick == rider.tickCount ? localViewStep : 0.0F;
        return rider.getYRot() - step * (1.0F - partialTick);
    }

    private static float clampView(Entity rider, float forward) {
        float look = Mth.wrapDegrees(rider.getYRot() - forward);
        float excess = look - Math.clamp(look, -MAX_LOOK, MAX_LOOK);
        if (excess != 0.0F) {
            rider.setYRot(rider.getYRot() - excess);
            rider.setYHeadRot(rider.getYRot());
        }
        return excess;
    }

    public static void stand(AbstractHorse horse, boolean standing) {
        //? if >=26.1 {
        /*if (standing) horse.setStanding(LONGEST_REAR + STAND_MARGIN);
        else horse.clearStanding();
        *///?} else
        horse.setStanding(standing);
    }

    public static float approach(float current, float target, float step) {
        return Mth.approach(current + 0.0F, target + 0.0F, step);
    }

    public static float thrust(AbstractHorse horse, float forward) {
        if (Math.abs(forward) < DEAD_ZONE) return 0.0F;
        if (forward > 0.0F) return 1.0F;
        return hasPaces(horse) ? BACKING_THRUST : VANILLA_BACKING_THRUST;
    }

    public void updatePace(AbstractHorse horse, float strafe, float forward, boolean sprinting) {
        boolean moving = !rearing && (Math.abs(forward) >= DEAD_ZONE || !steersWithKeys(horse) && Math.abs(strafe) >= DEAD_ZONE);
        if (!hasPaces(horse)) {
            pace = moving ? GALLOP_PACE : 0.0F;
            return;
        }
        ModConfig config = ModConfig.riding();
        float wantedPace = !moving ? 0.0F : sprinting && forward > 0.0F ? GALLOP_PACE : (float) config.trotSpeed;
        if (moving) pace = Math.max(pace, START_PACE);
        float change = (float) config.acceleration;
        pace = wantedPace > pace ? Math.min(wantedPace, pace + SPEED_UP * change) : Math.max(wantedPace, pace - SLOW_DOWN * change);
    }

    public float steer(float yaw, float strafe) {
        if (rearing) strafe = 0.0F;
        ModConfig config = ModConfig.riding();
        float trotPace = (float) config.trotSpeed;
        float limit = pace <= trotPace
                ? Mth.lerp(pace / trotPace, STANDING_TURN, TROT_TURN)
                : Mth.lerp((pace - trotPace) / (GALLOP_PACE - trotPace), TROT_TURN, GALLOP_TURN);
        float quickness = (float) config.turnSpeed;
        float wantedTurn = Math.abs(strafe) < DEAD_ZONE ? 0.0F : -Math.clamp(strafe / FULL_INPUT, -1.0F, 1.0F) * limit * quickness;
        turn = approach(turn, wantedTurn, TURN_ACCELERATION * quickness);
        carriedTurn += turn;
        return yaw + turn;
    }

    public static Vec3 rearedSeatShift(double seatHeight, float rear) {
        double up = seatHeight * 0.38;
        double ahead = seatHeight * 0.235;
        float angle = rear * Mth.PI / 4.0F;
        double cos = Mth.cos(angle);
        double sin = Mth.sin(angle);
        return new Vec3(0.0, up * cos + ahead * sin - up, ahead * cos - up * sin - ahead);
    }

    public boolean isRearing() {
        return rearing;
    }

    public boolean wouldRear(AbstractHorse horse, LivingEntity rider) {
        return rearing || still && Math.abs(RiderInput.forward(rider)) < DEAD_ZONE && horse.onGround() && !horse.isInWater()
                && horse.isSaddled() && VehicleHitch.vehicleOf(horse) == null;
    }

    public void tickRear(AbstractHorse horse, @Nullable LivingEntity rider) {
        double dx = horse.getX() - lastX;
        double dz = horse.getZ() - lastZ;
        still = dx * dx + dz * dz < STILL * STILL;
        lastX = horse.getX();
        lastZ = horse.getZ();

        boolean held = rider != null && RiderInput.jumping(rider);
        if (rearing) {
            rearTicks++;
            boolean done = rearTicks >= LONGEST_REAR || !held && rearTicks >= SHORTEST_REAR;
            if (rider == null || done || !horse.onGround() || Math.abs(RiderInput.forward(rider)) >= DEAD_ZONE) rearing = false;
        } else if (held && !rearSpent && wouldRear(horse, rider)) {
            rearing = true;
            rearTicks = 0;
        }
        rearSpent = held;
    }

    public float takeCarriedTurn() {
        float carried = carriedTurn;
        carriedTurn = 0.0F;
        return carried;
    }

    public float pace() {
        return pace;
    }

    public void stop() {
        pace = 0.0F;
        turn = 0.0F;
        carriedTurn = 0.0F;
    }
}
