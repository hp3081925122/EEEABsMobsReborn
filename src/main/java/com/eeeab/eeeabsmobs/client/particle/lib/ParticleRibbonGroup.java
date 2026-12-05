package com.eeeab.eeeabsmobs.client.particle.lib;

import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;

import java.util.ArrayList;
import java.util.List;

/**
 * 条带粒子渲染组：收集全部 ParticleRibbon 多段四边形并在 26.1.2 管线中统一提交自定义几何体
 */
public class ParticleRibbonGroup extends ParticleGroup<ParticleRibbon> {
    public static final ParticleRenderType RIBBON_RENDER_TYPE = new ParticleRenderType("eeeabsmobs_ribbon", "ER");

    public ParticleRibbonGroup(ParticleEngine engine) {
        super(engine);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTickTime) {
        List<RibbonQuad> quads = new ArrayList<>();
        for (ParticleRibbon particle : this.particles) {
            if (frustum.isVisible(particle.getBoundingBox())) {
                particle.extractRibbonQuads(quads, camera, partialTickTime);
            }
        }
        return new State(quads);
    }

    /**
     * 单个条带分段四边形的完整顶点快照（相机相对坐标）
     */
    public record RibbonQuad(
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float u0, float u1, float v0, float v1,
            float prevR, float prevG, float prevB, float prevA,
            float r, float g, float b, float a,
            int light
    ) {
    }

    private record State(List<RibbonQuad> quads) implements ParticleGroupRenderState {
        @Override
        public void submit(SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
            if (this.quads.isEmpty()) {
                return;
            }
            PoseStack poseStack = new PoseStack();
            submitNodeCollector.submitCustomGeometry(poseStack, ModRenderType.PARTICLE_RIBBON, (pose, consumer) -> {
                for (RibbonQuad quad : this.quads) {
                    consumer.addVertex(pose, quad.x0, quad.y0, quad.z0)
                            .setUv(quad.u1, quad.v1)
                            .setColor(quad.prevR, quad.prevG, quad.prevB, quad.prevA)
                            .setLight(quad.light);
                    consumer.addVertex(pose, quad.x1, quad.y1, quad.z1)
                            .setUv(quad.u1, quad.v0)
                            .setColor(quad.prevR, quad.prevG, quad.prevB, quad.prevA)
                            .setLight(quad.light);
                    consumer.addVertex(pose, quad.x2, quad.y2, quad.z2)
                            .setUv(quad.u0, quad.v0)
                            .setColor(quad.r, quad.g, quad.b, quad.a)
                            .setLight(quad.light);
                    consumer.addVertex(pose, quad.x3, quad.y3, quad.z3)
                            .setUv(quad.u0, quad.v1)
                            .setColor(quad.r, quad.g, quad.b, quad.a)
                            .setLight(quad.light);
                }
            });
        }
    }
}
