package com.leclowndu93150.contrails;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record WingPose(Vec3 position, float scale, float bodyRot, float pitch, float roll, float wingRotX, float wingRotY, float wingRotZ) {

    private static final float PLAYER_SCALE = 0.9375F;
    private static final float MODEL_OFFSET = -1.501F;
    private static final float WINGS_OFFSET = 0.125F;
    private static final float PIVOT_X = 5.0F;
    private static final float TIP_X = 10.5F;
    private static final float TIP_Y = 20.5F;
    private static final float TIP_Z = 1.0F;
    private static final float PIXEL = 1.0F / 16.0F;

    public Vec3 wingtip(int side) {
        float mirror = side == 0 ? 1.0F : -1.0F;
        Matrix4f matrix = new Matrix4f()
                .scale(scale)
                .rotateY((float) Math.toRadians(180.0F - bodyRot))
                .rotateX((float) Math.toRadians(pitch))
                .rotateY(roll)
                .scale(-PLAYER_SCALE, -PLAYER_SCALE, PLAYER_SCALE)
                .translate(mirror * PIVOT_X * PIXEL, MODEL_OFFSET, WINGS_OFFSET)
                .rotate(new Quaternionf().rotationZYX(mirror * wingRotZ, mirror * wingRotY, wingRotX));
        Vector3f tip = matrix.transformPosition(new Vector3f(-mirror * TIP_X * PIXEL, TIP_Y * PIXEL, TIP_Z * PIXEL));
        return position.add(tip.x(), tip.y(), tip.z());
    }
}
