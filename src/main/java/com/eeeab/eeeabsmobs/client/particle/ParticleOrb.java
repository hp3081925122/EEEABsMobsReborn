package com.eeeab.eeeabsmobs.client.particle;

import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.init.ParticleInit;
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
import net.minecraft.util.RandomSource;

public class ParticleOrb extends SingleQuadParticle {
    private final double duration;

    public ParticleOrb(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, double scale, int duration, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
        quadSize = (float) scale * 0.1f;
        lifetime = duration;
        xd = vx;
        yd = vy;
        zd = vz;
        this.duration = duration;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return ModRenderType.PARTICLE_LAYER_TRANSLUCENT_NO_DEPTH;
    }

    @Override
    protected int getLightCoords(float delta) {
        return 240 | super.getLightCoords(delta) & 0xFF0000;
    }

    @Override
    public void tick() {
        alpha = 0.1f;
        xo = x;
        yo = y;
        zo = z;
        super.tick();
        if (age >= lifetime) {
            remove();
        }
        age++;
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera renderInfo, float partialTicks) {
        alpha = Math.max(1 - ((float) age + partialTicks) / (float) duration, 0.001f);
        super.extract(state, renderInfo, partialTicks);
    }

    public static final class Factory implements ParticleProvider<OrbData> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet sprite) {
            this.spriteSet = sprite;
        }

        @Override
        public Particle createParticle(OrbData typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            ParticleOrb particle = new ParticleOrb(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, typeIn.getScale(), typeIn.getDuration(), spriteSet.first());
            particle.setSpriteFromAge(spriteSet);
            particle.setColor(typeIn.getR(), typeIn.getG(), typeIn.getB());
            return particle;
        }
    }

    public static class OrbData implements ParticleOptions {
        public static final StreamCodec<RegistryFriendlyByteBuf, OrbData> STREAM_CODEC = StreamCodec.of(
                (buffer, data) -> {
                    buffer.writeFloat(data.r);
                    buffer.writeFloat(data.g);
                    buffer.writeFloat(data.b);
                    buffer.writeFloat(data.scale);
                    buffer.writeInt(data.duration);
                },
                buffer -> new OrbData(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readInt())
        );

        private final float r;
        private final float g;
        private final float b;
        private final float scale;
        private final int duration;

        public OrbData(float r, float g, float b, float scale, int duration) {
            this.r = r;
            this.g = g;
            this.b = b;
            this.scale = scale;
            this.duration = duration;
        }

        @Override
        public ParticleType<OrbData> getType() {
            return ParticleInit.ORB.get();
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

        public int getDuration() {
            return this.duration;
        }

        public static MapCodec<OrbData> CODEC(ParticleType<OrbData> particleType) {
            return RecordCodecBuilder.mapCodec((codecBuilder) -> codecBuilder.group(
                    Codec.FLOAT.fieldOf("r").forGetter(OrbData::getR),
                    Codec.FLOAT.fieldOf("g").forGetter(OrbData::getG),
                    Codec.FLOAT.fieldOf("b").forGetter(OrbData::getB),
                    Codec.FLOAT.fieldOf("scale").forGetter(OrbData::getScale),
                    Codec.INT.fieldOf("duration").forGetter(OrbData::getDuration)
            ).apply(codecBuilder, OrbData::new));
        }
    }
}
