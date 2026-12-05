package com.eeeab.eeeabsmobs.client.particle;

import com.eeeab.eeeabsmobs.client.render.ModRenderType;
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

public class ParticleDust extends SingleQuadParticle {
    private final float scale, airDiffusionSpeed, maxAlpha;
    private final boolean emissive;
    private final EnumDustBehavior behavior;

    public enum EnumDustBehavior {
        SHRINK,
        GROW,
        CONSTANT
    }

    public ParticleDust(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, double scale, int duration, EnumDustBehavior behavior, double airDiffusionSpeed, boolean emissive, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
        float randomFactor = 0.6F + 0.4F * this.random.nextFloat();
        this.scale = (float) scale * 0.05F * randomFactor;
        this.maxAlpha = 0.25F + this.random.nextFloat() * 0.25F;
        this.lifetime = duration + this.random.nextInt(3) + (int) ((this.maxAlpha - 0.25F) * 50);
        this.xd = vx * 0.5;
        this.yd = vy * 0.5;
        this.zd = vz * 0.5;
        this.behavior = behavior;
        this.roll = this.oRoll = (float) (this.random.nextInt(4) * Math.PI / 2);
        this.airDiffusionSpeed = (float) airDiffusionSpeed;
        this.emissive = emissive;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return ModRenderType.PARTICLE_LAYER_TRANSLUCENT_NO_DEPTH;
    }

    @Override
    public void tick() {
        super.tick();
        xd *= airDiffusionSpeed;
        yd *= airDiffusionSpeed;
        zd *= airDiffusionSpeed;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return this.emissive ? 240 : super.getLightCoords(partialTick);
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera renderInfo, float partialTicks) {
        float var = (age + partialTicks) / (float) lifetime;
        var = Mth.clamp(var, 0.0F, 1.0F);
        float fadeStart = 0.1F;
        float currentAlpha;
        if (var <= fadeStart) {
            currentAlpha = maxAlpha;
        } else {
            float t = (var - fadeStart) / (1 - fadeStart);
            currentAlpha = maxAlpha * (float) (1 - Math.pow(t, 3));
        }
        if (currentAlpha < 0.01F) currentAlpha = 0.01F;
        this.alpha = currentAlpha;
        if (behavior == EnumDustBehavior.SHRINK) {
            this.quadSize = scale * ((1 - 0.7f * var) + 0.3f);
        } else if (behavior == EnumDustBehavior.GROW) {
            this.quadSize = scale * ((0.7f * var) + 0.3f);
        } else {
            this.quadSize = scale;
        }
        super.extract(state, renderInfo, partialTicks);
    }

    public static final class Factory implements ParticleProvider<DustData> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet sprite) {
            this.spriteSet = sprite;
        }

        @Override
        public Particle createParticle(DustData typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            ParticleDust particleDust = new ParticleDust(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, typeIn.getScale(), typeIn.getDuration(), typeIn.getBehavior(), typeIn.getAirDiffusionSpeed(), typeIn.getEmissive(), spriteSet.first());
            particleDust.setSpriteFromAge(spriteSet);
            float randomFactor = (particleDust.random.nextFloat() - particleDust.random.nextFloat()) * 0.1F;
            particleDust.setColor(clampColor(typeIn.getR() + randomFactor), clampColor(typeIn.getG() + randomFactor), clampColor(typeIn.getB() + randomFactor));
            return particleDust;
        }

        private static float clampColor(float color) {
            return Mth.clamp(color, 0F, 1F);
        }
    }

    public static class DustData implements ParticleOptions {
        private final ParticleType<DustData> type;

        private final float r;
        private final float g;
        private final float b;
        private final float scale;
        private final int duration;
        private final EnumDustBehavior behavior;
        private final float airDiffusionSpeed;
        private final boolean emissive;

        public DustData(ParticleType<DustData> type, float r, float g, float b, float scale, int duration, EnumDustBehavior behavior, float airDiffusionSpeed, boolean emissive) {
            this.type = type;
            this.r = r;
            this.g = g;
            this.b = b;
            this.scale = scale;
            this.behavior = behavior;
            this.airDiffusionSpeed = airDiffusionSpeed;
            this.duration = duration;
            this.emissive = emissive;
        }

        public DustData(ParticleType<DustData> type, float r, float g, float b, float scale, int duration, EnumDustBehavior behavior, float airDiffusionSpeed) {
            this(type, r, g, b, scale, duration, behavior, airDiffusionSpeed, false);
        }

        public DustData(ParticleType<DustData> type, float scale, int duration, EnumDustBehavior behavior, float airDiffusionSpeed) {
            this(type, 0.22F, 0.22F, 0.3F, scale, duration, behavior, airDiffusionSpeed, true);
        }

        @Override
        public ParticleType<DustData> getType() {
            return type;
        }

        public float getR() {
            return this.r;
        }

        public float getG() {
            return this.g;
        }

        public float getB() {
            return this.b;
        }

        public float getScale() {
            return this.scale;
        }

        public EnumDustBehavior getBehavior() {
            return this.behavior;
        }

        public int getDuration() {
            return this.duration;
        }

        public float getAirDiffusionSpeed() {
            return this.airDiffusionSpeed;
        }

        public boolean getEmissive() {
            return this.emissive;
        }

        public static MapCodec<DustData> CODEC(ParticleType<DustData> particleType) {
            return RecordCodecBuilder.mapCodec((codecBuilder) -> codecBuilder.group(
                            Codec.FLOAT.fieldOf("r").forGetter(DustData::getR),
                            Codec.FLOAT.fieldOf("g").forGetter(DustData::getG),
                            Codec.FLOAT.fieldOf("b").forGetter(DustData::getB),
                            Codec.FLOAT.fieldOf("scale").forGetter(DustData::getScale),
                            Codec.STRING.fieldOf("behavior").forGetter((dustData) -> dustData.getBehavior().toString()),
                            Codec.INT.fieldOf("duration").forGetter(DustData::getDuration),
                            Codec.FLOAT.fieldOf("airDiffusionSpeed").forGetter(DustData::getAirDiffusionSpeed),
                            Codec.BOOL.fieldOf("emissive").forGetter(DustData::getEmissive)
                    ).apply(codecBuilder, (r, g, b, scale, behavior, duration, airDiffusionSpeed, emissive) ->
                            new DustData(particleType, r, g, b, scale, duration, EnumDustBehavior.valueOf(behavior), airDiffusionSpeed, emissive))
            );
        }

        public static StreamCodec<RegistryFriendlyByteBuf, DustData> streamCodec(ParticleType<DustData> particleType) {
            return StreamCodec.of(
                    (buffer, data) -> {
                        buffer.writeFloat(data.r);
                        buffer.writeFloat(data.g);
                        buffer.writeFloat(data.b);
                        buffer.writeFloat(data.scale);
                        buffer.writeInt(data.duration);
                        buffer.writeEnum(data.behavior);
                        buffer.writeFloat(data.airDiffusionSpeed);
                        buffer.writeBoolean(data.emissive);
                    },
                    buffer -> new DustData(
                            particleType,
                            buffer.readFloat(),
                            buffer.readFloat(),
                            buffer.readFloat(),
                            buffer.readFloat(),
                            buffer.readInt(),
                            buffer.readEnum(EnumDustBehavior.class),
                            buffer.readFloat(),
                            buffer.readBoolean()
                    )
            );
        }
    }
}
