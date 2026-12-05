package com.eeeab.eeeabsmobs.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ParticleGuardianSpark extends SingleQuadParticle {
    private final SpriteSet spriteSet;

    protected ParticleGuardianSpark(SpriteSet spriteSet, ClientLevel level, double x, double y, double z, Vec3 speed) {
        super(level, x, y, z, speed.x, speed.y, speed.z, spriteSet.first());
        this.spriteSet = spriteSet;
        this.hasPhysics = false;
        this.xd = speed.x;
        this.yd = speed.y;
        this.zd = speed.z;
        this.quadSize *= 2.0F;
        this.lifetime = 5 + level.getRandom().nextInt(3);
        this.setSpriteFromAge(spriteSet);
        this.roll = this.oRoll = (float) (random.nextInt(4) * Math.PI / 2);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age >= this.lifetime) {
            this.remove();
        } else {
            this.setSpriteFromAge(this.spriteSet);
        }
        this.age++;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return 240;
    }

    public static final class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Factory(SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Nullable
        @Override
        public Particle createParticle(SimpleParticleType particleType, ClientLevel level, double x, double y, double z,
                                       double dx, double dy, double dz, RandomSource random) {
            return new ParticleGuardianSpark(this.sprite, level, x, y, z, new Vec3(dx, dy, dz));
        }
    }
}
