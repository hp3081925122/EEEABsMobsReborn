package com.eeeab.eeeabsmobs.client.particle.lib;

import com.eeeab.eeeabsmobs.client.particle.lib.component.ParticleComponent;
import com.eeeab.eeeabsmobs.client.particle.lib.data.AdvancedBlockParticleData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class AdvancedBlockParticle extends AdvancedParticleBase {
    private final BlockPos pos;
    private final float uo, vo;
    private final SingleQuadParticle.Layer layer;

    public AdvancedBlockParticle(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ,
                                 double scale, double r, double g, double b, double a,
                                 double airDiffusionSpeed, double duration, boolean emissive, boolean canCollide,
                                 ParticleComponent[] components, BlockState state, BlockPos blockPos) {
        super(world, x, y, z, motionX, motionY, motionZ, new ParticleRotation.FaceCamera(0), scale,
                r, g, b, a, airDiffusionSpeed, duration, emissive, canCollide,
                components, null, getBlockParticleSprite(world, state, blockPos));
        this.pos = blockPos != null ? blockPos : BlockPos.containing(x, y, z);
        this.rCol = 0.6F;
        this.gCol = 0.6F;
        this.bCol = 0.6F;
        BlockTintSource tintSource = Minecraft.getInstance().getBlockColors().getTintSource(state, 0);
        if (tintSource != null) {
            int tint = tintSource.colorAsTerrainParticle(state, world, this.pos);
            this.rCol *= (float) (tint >> 16 & 255) / 255.0F;
            this.gCol *= (float) (tint >> 8 & 255) / 255.0F;
            this.bCol *= (float) (tint & 255) / 255.0F;
            this.red = this.rCol;
            this.green = this.gCol;
            this.blue = this.bCol;
        }
        this.gravity = 1F;
        this.uo = this.random.nextFloat() * 3.0F;
        this.vo = this.random.nextFloat() * 3.0F;
        this.layer = SingleQuadParticle.Layer.bySprite(this.sprite);
    }

    private static TextureAtlasSprite getBlockParticleSprite(ClientLevel world, BlockState state, @Nullable BlockPos pos) {
        var modelSet = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        if (pos != null) {
            return modelSet.getParticleMaterial(state, world, pos).sprite();
        }
        return modelSet.getParticleMaterial(state).sprite();
    }

    @Override
    protected float getU0() {
        return this.sprite.getU((this.uo + 1.0F) / 4.0F);
    }

    @Override
    protected float getU1() {
        return this.sprite.getU(this.uo / 4.0F);
    }

    @Override
    protected float getV0() {
        return this.sprite.getV(this.vo / 4.0F);
    }

    @Override
    protected float getV1() {
        return this.sprite.getV((this.vo + 1.0F) / 4.0F);
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return this.layer;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        int light = this.level.hasChunkAt(this.pos) ? LevelRenderer.getLightCoords(this.level, this.pos) : 0;
        if (this.emissive) {
            int skyLight = (light >> 16) & 0xFF;
            return 240 | (skyLight << 16);
        }
        return light;
    }

    public static final class Factory implements ParticleProvider<AdvancedBlockParticleData> {
        public Factory(SpriteSet sprite) {
        }

        @Override
        public Particle createParticle(AdvancedBlockParticleData data, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new AdvancedBlockParticle(
                    level, x, y, z, xSpeed, ySpeed, zSpeed, data.getScale(),
                    data.getRed(), data.getGreen(), data.getBlue(), data.getAlpha(),
                    data.getAirDiffusionSpeed(), data.getDuration(),
                    data.isEmissive(), data.getCanCollide(),
                    data.getComponents(), data.getState(), data.getPos()
            );
        }
    }

    public static AdvancedBlockParticleData createBlockParticleData(BlockState state, @Nullable BlockPos pos, double x, double y, double z,
                                                                    double scale, double r, double g, double b, double a,
                                                                    double drag, double duration, boolean emissive,
                                                                    boolean canCollide, ParticleComponent[] components) {
        BlockPos finalPos = pos != null ? pos : new BlockPos.MutableBlockPos(x, y, z);
        return new AdvancedBlockParticleData(scale, r, g, b, a, drag, duration, emissive, canCollide, components, state, finalPos);
    }

    public static void spawnParticle(Level level, @Nullable BlockPos pos, BlockState state, double x, double y, double z, double motionX, double motionY, double motionZ, double scale, double r, double g, double b, double a, double drag, double duration, boolean emissive, boolean canCollide, ParticleComponent[] components) {
        AdvancedBlockParticleData data = createBlockParticleData(state, pos, x, y, z, scale, r, g, b, a, drag, duration,
                emissive, canCollide, components);
        level.addParticle(data, x, y, z, motionX, motionY, motionZ);
    }
}
