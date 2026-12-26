package com.evandev.hold_your_horses.config;

import com.evandev.hold_your_horses.Constants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record RidingRules(ModConfig config) implements CustomPacketPayload {
    public static final Type<RidingRules> TYPE = new Type<>(Constants.id("riding_rules"));
    public static final StreamCodec<FriendlyByteBuf, RidingRules> CODEC = CustomPacketPayload.codec(RidingRules::write, RidingRules::read);

    private void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(config.keySteering);
        buffer.writeDouble(config.turnSpeed);
        buffer.writeBoolean(config.trotAndGallop);
        buffer.writeDouble(config.trotSpeed);
        buffer.writeDouble(config.acceleration);
        buffer.writeBoolean(config.rearOnCommand);
        buffer.writeBoolean(config.calmWandering);
    }

    private static RidingRules read(FriendlyByteBuf buffer) {
        ModConfig config = new ModConfig();
        config.keySteering = buffer.readBoolean();
        config.turnSpeed = buffer.readDouble();
        config.trotAndGallop = buffer.readBoolean();
        config.trotSpeed = buffer.readDouble();
        config.acceleration = buffer.readDouble();
        config.rearOnCommand = buffer.readBoolean();
        config.calmWandering = buffer.readBoolean();
        config.validate();
        return new RidingRules(config);
    }

    @Override
    public @NotNull Type<RidingRules> type() {
        return TYPE;
    }
}
