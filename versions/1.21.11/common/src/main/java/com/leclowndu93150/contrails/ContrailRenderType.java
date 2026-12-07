package com.leclowndu93150.contrails;

import com.leclowndu93150.contrails.mixin.RenderTypeInvoker;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class ContrailRenderType {

    public static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(ContrailsMod.MOD_ID, "pipeline/contrail"))
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withCull(false)
            .withDepthWrite(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
            .build();

    private static RenderType renderType;

    private ContrailRenderType() {}

    public static RenderType get() {
        if (renderType == null) {
            renderType = RenderTypeInvoker.contrails$create(ContrailsMod.MOD_ID + ":contrail", RenderSetup.builder(PIPELINE)
                    .withTexture("Sampler0", Contrail.TEXTURE)
                    .createRenderSetup());
        }
        return renderType;
    }
}
