package com.eeeab.eeeabsmobs.client.render;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.function.Function;

/**
 * 26.2 自定义渲染管线与渲染类型定义（完整保留发光、半透明、加法混合与无深度写粒子渲染效果，并适配 26.2 反向深度缓冲与 BindGroupLayout）
 */
public final class ModRenderType {
    private ModRenderType() {
    }

    /**
     * 加法混合生物发光眼/呼吸层管线（完整还原 1.21.1 RenderType.eyes 的加色衰减语义，避免原版 TRANSLUCENT EYES 低亮度变黑洞）
     */
    public static final RenderPipeline ADDITIVE_EYES_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "pipeline/additive_eyes"))
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withShaderDefine("EMISSIVE")
            .withShaderDefine("NO_OVERLAY")
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO, BlendFactor.ONE)))
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    /**
     * 发光半透明双面无深度写管线（对应原版 beacon_beam 全亮半透明实体效果，关闭方向光照以防背光面变暗）
     */
    public static final RenderPipeline GLOW_EFFECT_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_EMISSIVE_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "pipeline/glow_effect"))
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    /**
     * 强发光加法混合管线（用于强高光特效，关闭方向光照）
     */
    public static final RenderPipeline STRONG_GLOW_EFFECT_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_EMISSIVE_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "pipeline/glow_strong_effect"))
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    /**
     * 背面剔除发光层管线（不写深度，关闭方向光照保持全亮刀光与特效一致）
     */
    public static final RenderPipeline GLOW_CUTOUT_CULL_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_EMISSIVE_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "pipeline/glow_cutout_cull"))
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(true)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    /**
     * 背面剔除且写入深度的发光层管线
     */
    public static final RenderPipeline GLOW_CUTOUT_CULL_DEPTH_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_EMISSIVE_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "pipeline/glow_cutout_cull_depth"))
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(true)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
            .build();

    /**
     * 双面半透明无深度写粒子管线（对应原 PARTICLE_SHEET_TRANSLUCENT_NO_DEPTH）
     */
    public static final RenderPipeline PARTICLE_TRANSLUCENT_NO_DEPTH_PIPELINE = RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "pipeline/particle_translucent_no_depth"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    /**
     * 粒子图集无深度写透明渲染层
     */
    public static final SingleQuadParticle.Layer PARTICLE_LAYER_TRANSLUCENT_NO_DEPTH = new SingleQuadParticle.Layer(
            true, TextureAtlas.LOCATION_PARTICLES, PARTICLE_TRANSLUCENT_NO_DEPTH_PIPELINE
    );

    /**
     * 方块图集无深度写透明渲染层（用于高级方块粒子）
     */
    public static final SingleQuadParticle.Layer PARTICLE_LAYER_TRANSLUCENT_BLOCKS_NO_DEPTH = new SingleQuadParticle.Layer(
            true, TextureAtlas.LOCATION_BLOCKS, PARTICLE_TRANSLUCENT_NO_DEPTH_PIPELINE
    );

    /**
     * 条带粒子自定义几何体渲染类型（使用粒子图集、关闭背面剔除、不写深度）
     */
    public static final RenderType PARTICLE_RIBBON = RenderType.create(
            "eeeabsmobs_particle_ribbon",
            RenderSetup.builder(PARTICLE_TRANSLUCENT_NO_DEPTH_PIPELINE)
                    .withTexture("Sampler0", TextureAtlas.LOCATION_PARTICLES)
                    .useLightmap()
                    .sortOnUpload()
                    .createRenderSetup()
    );

    private static final Function<Identifier, RenderType> ADDITIVE_EYES = Util.memoize(location ->
            RenderType.create("eeeabsmobs_additive_eyes",
                    RenderSetup.builder(ADDITIVE_EYES_PIPELINE)
                            .withTexture("Sampler0", location)
                            .sortOnUpload()
                            .createRenderSetup())
    );

    private static final Function<Identifier, RenderType> GLOW_EFFECT = Util.memoize(location ->
            RenderType.create("eeeabsmobs_glow_effect",
                    RenderSetup.builder(GLOW_EFFECT_PIPELINE)
                            .withTexture("Sampler0", location)
                            .useOverlay()
                            .sortOnUpload()
                            .createRenderSetup())
    );

    private static final Function<Identifier, RenderType> GLOW_TRANSLUCENT_EFFECT = Util.memoize(location ->
            RenderType.create("eeeabsmobs_glow_translucent_effect",
                    RenderSetup.builder(GLOW_EFFECT_PIPELINE)
                            .withTexture("Sampler0", location)
                            .useOverlay()
                            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                            .sortOnUpload()
                            .createRenderSetup())
    );

    private static final Function<Identifier, RenderType> STRONG_GLOW_EFFECT = Util.memoize(location ->
            RenderType.create("eeeabsmobs_glow_strong_effect",
                    RenderSetup.builder(STRONG_GLOW_EFFECT_PIPELINE)
                            .withTexture("Sampler0", location)
                            .useOverlay()
                            .sortOnUpload()
                            .createRenderSetup())
    );

    private static final Function<Identifier, RenderType> OLD_GLOW_CUTOUT_EFFECT = Util.memoize(location ->
            RenderType.create("eeeabsmobs_old_glow_cutout_effect",
                    RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE)
                            .withTexture("Sampler0", location)
                            .useOverlay()
                            .useLightmap()
                            .createRenderSetup())
    );

    private static final Function<Identifier, RenderType> GLOW_CUTOUT_EFFECT_CULL_NO_DEPTH = Util.memoize(location ->
            RenderType.create("eeeabsmobs_glow_cutout_effect",
                    RenderSetup.builder(GLOW_CUTOUT_CULL_PIPELINE)
                            .withTexture("Sampler0", location)
                            .useOverlay()
                            .useLightmap()
                            .createRenderSetup())
    );

    private static final Function<Identifier, RenderType> GLOW_CUTOUT_EFFECT_CULL_DEPTH = Util.memoize(location ->
            RenderType.create("eeeabsmobs_glow_cutout_effect_depth",
                    RenderSetup.builder(GLOW_CUTOUT_CULL_DEPTH_PIPELINE)
                            .withTexture("Sampler0", location)
                            .useOverlay()
                            .useLightmap()
                            .createRenderSetup())
    );

    /**
     * 在客户端管线注册事件中注册所有自定义管线
     */
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(ADDITIVE_EYES_PIPELINE);
        event.registerPipeline(GLOW_EFFECT_PIPELINE);
        event.registerPipeline(STRONG_GLOW_EFFECT_PIPELINE);
        event.registerPipeline(GLOW_CUTOUT_CULL_PIPELINE);
        event.registerPipeline(GLOW_CUTOUT_CULL_DEPTH_PIPELINE);
        event.registerPipeline(PARTICLE_TRANSLUCENT_NO_DEPTH_PIPELINE);
    }

    public static RenderType getAdditiveEyes(Identifier location) {
        return ADDITIVE_EYES.apply(location);
    }

    public static RenderType getGlowingEffect(Identifier location) {
        return GLOW_EFFECT.apply(location);
    }

    public static RenderType getGlowingTranslucentEffect(Identifier location) {
        return GLOW_TRANSLUCENT_EFFECT.apply(location);
    }

    @Deprecated
    public static RenderType getStrongGlowingEffect(Identifier location) {
        return STRONG_GLOW_EFFECT.apply(location);
    }

    @Deprecated
    public static RenderType getGlowingCutOutEffect(Identifier location) {
        return OLD_GLOW_CUTOUT_EFFECT.apply(location);
    }

    public static RenderType getGlowingCutOutEffect(Identifier location, boolean backFaceCulling) {
        return backFaceCulling ? GLOW_CUTOUT_EFFECT_CULL_DEPTH.apply(location) : GLOW_CUTOUT_EFFECT_CULL_NO_DEPTH.apply(location);
    }
}
