package com.leclowndu93150.contrails;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

public record ContrailMesh(VertexConsumer consumer, Matrix4f pose) {

    public void vertex(float x, float y, float z, float u, float v, float red, float green, float blue, float alpha) {
        consumer.vertex(pose, x, y, z).uv(u, v).color(red, green, blue, alpha).endVertex();
    }
}
