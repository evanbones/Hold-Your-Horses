package com.evandev.hold_your_horses.client.render;

import com.evandev.hold_your_horses.entity.VehicleKind;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
//? if >=26.1 {
/*import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderTypes;
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
//?}

import java.util.List;

//? if >=26.1 {
//public class VehicleModel extends Model<VehicleModel.Pose> {
//?} else
public class VehicleModel {
    private static final float WHEEL_RADIUS = 9.0F;
    private static final List<String> WHEELS = List.of("axle", "wheel_left", "wheel_right", "front_axle", "front_wheel_left", "front_wheel_right");

    private final ModelPart parts;
    private final float radius;

    public VehicleModel(VehicleKind kind, ModelPart root) {
        //? if >=26.1
        //super(root, RenderTypes::entityCutout);
        this.parts = root;
        this.radius = kind == VehicleKind.WAGON ? 6.0F : 7.0F;
    }

    //? if >=26.1 {
    /*@Override
    public void setupAnim(Pose pose) {
        super.setupAnim(pose);
        pose(pose);
    }
    *///?} else {
    public void render(Pose pose, PoseStack poseStack, VertexConsumer buffer, int light) {
        pose(pose);
        parts.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
    }
    //?}

    private void pose(Pose pose) {
        boolean body = pose.piece == Piece.BODY || pose.piece == Piece.PARKED;
        parts.getChild("body").visible = body;
        parts.getChild("shafts").visible = pose.piece == Piece.PARKED || pose.piece == Piece.SHAFTS;
        parts.getChild("harness").visible = pose.piece == Piece.HARNESS;
        float turned = pose.wheelAngle * WHEEL_RADIUS / radius;
        float flat = Math.round(turned / Mth.HALF_PI) * Mth.HALF_PI;
        float rest = pose.wheelRest * pose.wheelRest * (3.0F - 2.0F * pose.wheelRest);
        for (String wheel : WHEELS) {
            if (!parts.hasChild(wheel)) continue;
            ModelPart part = parts.getChild(wheel);
            part.visible = body;
            part.xRot = Mth.lerp(rest, turned, flat);
        }
    }

    public enum Piece {
        PARKED, BODY, SHAFTS, HARNESS
    }

    public record Pose(Piece piece, float wheelAngle, float wheelRest) {
    }
}
