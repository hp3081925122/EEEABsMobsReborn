package com.eeeab.eeeabsmobs.client.particle;

import com.eeeab.eeeabsmobs.server.init.ParticleInit;
import com.eeeab.eeeabsmobs.server.util.ModMathUtils;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;

public class ParticleRing extends SingleQuadParticle {
    public float red, green, blue, opacity;
    public boolean facesCamera;
    public float yRot, xRot;
    public float scale;

    private final EnumRingBehavior behavior;

    public enum EnumRingBehavior {
        SHRINK,
        GROW,
        CONSTANT,
        GROW_THEN_SHRINK
    }

    public ParticleRing(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ, float yRot, float xRot, int duration, float red, float green, float blue, float opacity, float scale, boolean facesCamera, EnumRingBehavior behavior, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
        super.alpha = 1;
        setSize(1, 1);
        this.scale = scale * 0.1f;
        lifetime = duration;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.opacity = opacity;
        this.yRot = yRot;
        this.xRot = xRot;
        this.facesCamera = facesCamera;
        this.xd = motionX;
        this.yd = motionY;
        this.zd = motionZ;
        this.behavior = behavior;
    }

    @Override
    protected int getLightCoords(float delta) {
        return 240 | super.getLightCoords(delta) & 0xFF0000;
    }

    @Override
    public void tick() {
        super.tick();
        if (age >= lifetime) {
            remove();
        }
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera renderInfo, float partialTicks) {
        float var = (age + partialTicks) / lifetime;
        var = Mth.clamp(var, 0.0F, 1.0F);
        if (behavior == EnumRingBehavior.GROW) {
            quadSize = scale * var;
        } else if (behavior == EnumRingBehavior.SHRINK) {
            quadSize = scale * (1 - var);
        } else if (behavior == EnumRingBehavior.GROW_THEN_SHRINK) {
            quadSize = (float) (scale * (1 - var - Math.pow(2000, -var)));
        } else {
            quadSize = scale;
        }
        float fadeStart = 0.1F;
        float currentAlpha;
        if (var <= fadeStart) {
            currentAlpha = opacity;
        } else {
            float t = (var - fadeStart) / (1 - fadeStart);
            currentAlpha = opacity * (1 - t);
        }
        this.alpha = Math.max(0.01F, currentAlpha);
        rCol = red;
        gCol = green;
        bCol = blue;
        Quaternionf quaternion = new Quaternionf();
        if (facesCamera) {
            if (this.roll == 0.0F) {
                quaternion.set(renderInfo.rotation());
            } else {
                quaternion.set(renderInfo.rotation());
                float f3 = Mth.lerp(partialTicks, this.oRoll, this.roll);
                quaternion.mul(Axis.ZP.rotation(f3));
            }
        } else {
            Quaternionf quatX = ModMathUtils.rotationXYZ(xRot, 0, 0, false);
            Quaternionf quatY = ModMathUtils.rotationXYZ(0, yRot, 0, false);
            quaternion.mul(quatY);
            quaternion.mul(quatX);
        }
        // 正反双面提交，保留原版 360 度任意视角可见的环形效果
        this.extractRotatedQuad(state, renderInfo, quaternion, partialTicks);
        this.extractRotatedQuad(state, renderInfo, new Quaternionf(quaternion).rotateY(Mth.PI), partialTicks);
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    public static final class Factory implements ParticleProvider<RingData> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet sprite) {
            this.spriteSet = sprite;
        }

        @Override
        public Particle createParticle(RingData typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            ParticleRing particle = new ParticleRing(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, typeIn.getyRot(), typeIn.getxRot(), typeIn.getDuration(), typeIn.getRed(), typeIn.getGreen(), typeIn.getBlue(), typeIn.getAlpha(), typeIn.getScale(), typeIn.getFacesCamera(), typeIn.getBehavior(), spriteSet.first());
            particle.setSpriteFromAge(spriteSet);
            return particle;
        }
    }

    public static class RingData implements ParticleOptions {
        private final ParticleType<? extends RingData> type;
        private final float yRot;
        private final float xRot;
        private final float red;
        private final float green;
        private final float blue;
        private final float alpha;
        private final float scale;
        private final int duration;
        private final boolean facesCamera;
        private final EnumRingBehavior behavior;

        public RingData(float yRot, float pitch, int duration, float red, float g, float blue, float alpha, float scale, boolean facesCamera, EnumRingBehavior behavior) {
            this(ParticleInit.RING.get(), yRot, pitch, duration, red, g, blue, alpha, scale, facesCamera, behavior);
        }

        public RingData(ParticleType<? extends RingData> type, float yRot, float pitch, int duration, float red, float g, float blue, float alpha, float scale, boolean facesCamera, EnumRingBehavior behavior) {
            this.type = type;
            this.yRot = yRot;
            this.xRot = pitch;
            this.red = red;
            this.green = g;
            this.blue = blue;
            this.alpha = alpha;
            this.scale = scale;
            this.duration = duration;
            this.facesCamera = facesCamera;
            this.behavior = behavior;
        }

        @Override
        public ParticleType<? extends RingData> getType() {
            return this.type;
        }

        public float getyRot() {
            return this.yRot;
        }

        public float getxRot() {
            return this.xRot;
        }

        public float getRed() {
            return this.red;
        }

        public float getGreen() {
            return this.green;
        }

        public float getBlue() {
            return this.blue;
        }

        public float getAlpha() {
            return this.alpha;
        }

        public float getScale() {
            return this.scale;
        }

        public int getDuration() {
            return this.duration;
        }

        public boolean getFacesCamera() {
            return this.facesCamera;
        }

        public EnumRingBehavior getBehavior() {
            return this.behavior;
        }

        public static MapCodec<RingData> CODEC(ParticleType<RingData> particleType) {
            return RecordCodecBuilder.mapCodec((codecBuilder) -> codecBuilder.group(
                            Codec.FLOAT.fieldOf("yRot").forGetter(RingData::getyRot),
                            Codec.FLOAT.fieldOf("xRot").forGetter(RingData::getxRot),
                            Codec.FLOAT.fieldOf("red").forGetter(RingData::getRed),
                            Codec.FLOAT.fieldOf("green").forGetter(RingData::getGreen),
                            Codec.FLOAT.fieldOf("blue").forGetter(RingData::getBlue),
                            Codec.FLOAT.fieldOf("alpha").forGetter(RingData::getAlpha),
                            Codec.FLOAT.fieldOf("scale").forGetter(RingData::getScale),
                            Codec.INT.fieldOf("duration").forGetter(RingData::getDuration),
                            Codec.BOOL.fieldOf("facesCamera").forGetter(RingData::getFacesCamera),
                            Codec.STRING.fieldOf("behavior").forGetter((ringData) -> ringData.getBehavior().toString())
                    ).apply(codecBuilder, (yRot, xRot, red, green, blue, alpha, scale, duration, facesCamera, behavior) ->
                            new RingData(particleType, yRot, xRot, duration, red, green, blue, alpha, scale, facesCamera, EnumRingBehavior.valueOf(behavior)))
            );
        }

        public static StreamCodec<RegistryFriendlyByteBuf, RingData> streamCodec(ParticleType<RingData> particleType) {
            return StreamCodec.of(
                    (buffer, data) -> {
                        buffer.writeFloat(data.yRot);
                        buffer.writeFloat(data.xRot);
                        buffer.writeInt(data.duration);
                        buffer.writeFloat(data.red);
                        buffer.writeFloat(data.green);
                        buffer.writeFloat(data.blue);
                        buffer.writeFloat(data.alpha);
                        buffer.writeFloat(data.scale);
                        buffer.writeBoolean(data.facesCamera);
                        buffer.writeEnum(data.behavior);
                    },
                    buffer -> new RingData(
                            particleType,
                            buffer.readFloat(),
                            buffer.readFloat(),
                            buffer.readInt(),
                            buffer.readFloat(),
                            buffer.readFloat(),
                            buffer.readFloat(),
                            buffer.readFloat(),
                            buffer.readFloat(),
                            buffer.readBoolean(),
                            buffer.readEnum(EnumRingBehavior.class)
                    )
            );
        }
    }
}
