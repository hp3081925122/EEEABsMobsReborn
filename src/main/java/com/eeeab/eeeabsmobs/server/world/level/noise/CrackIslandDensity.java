package com.eeeab.eeeabsmobs.server.world.level.noise;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

public class CrackIslandDensity implements DensityFunction {
    public static final MapCodec<CrackIslandDensity> CODEC = MapCodec.unit(new CrackIslandDensity(0L));
    private final SimplexNoise islandNoise;

    public CrackIslandDensity(long seed) {
        RandomSource randomsource = new LegacyRandomSource(seed);
        randomsource.consumeCount(17292);
        this.islandNoise = new SimplexNoise(randomsource, true);
    }

    private static float getHeightValue(SimplexNoise noise, int x, int z) {
        int i = x / 2;
        int j = z / 2;
        int k = x % 2;
        int l = z % 2;
        float f = 100.0F - Mth.sqrt((float) (x * x + z * z)) * 4.0F;
        f = Mth.clamp(f, -100.0F, 80.0F);

        for (int i1 = -6; i1 <= 6; ++i1) {
            for (int j1 = -6; j1 <= 6; ++j1) {
                long k1 = i + i1;
                long l1 = j + j1;
                if (k1 * k1 + l1 * l1 > 640L && noise.get((double) k1, (double) l1) < -0.9F) {
                    float f1 = (Mth.abs((float) k1) * 3439.0F + Mth.abs((float) l1) * 147.0F) % 13.0F + 9.0F;
                    float f2 = (float) (k - i1 * 2);
                    float f3 = (float) (l - j1 * 2);
                    float f4 = 100.0F - Mth.sqrt(f2 * f2 + f3 * f3) * f1;
                    f4 = Mth.clamp(f4, -100.0F, 80.0F);
                    f = Math.max(f, f4);
                }
            }
        }

        return f;
    }

    @Override
    public DensitySampler compileSampler(DensityFunction.CompileContext context) {
        return new Sampler(this.islandNoise);
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return this;
    }

    @Override
    public Interval range() {
        return Interval.of(-0.84375F, 0.5625F);
    }

    @Override
    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.AXIS_X | DensityFunction.AXIS_Z;
    }

    @Override
    public MapCodec<CrackIslandDensity> codec() {
        return CODEC;
    }

    // 2D 虚空裂隙岛屿采样器
    private record Sampler(SimplexNoise islandNoise) implements DensitySampler {
        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume) {
            for (int z = 0; z < volume.sizeZ(); z++) {
                int blockZ = volume.blockZ(z);
                for (int x = 0; x < volume.sizeX(); x++) {
                    int blockX = volume.blockX(x);
                    float value = this.sampleValue(context, blockX, 0, blockZ);
                    int index = volume.indexUnchecked(x, 0, z);
                    outputBuffer.setRange(index, volume.sizeY(), value);
                }
            }
        }

        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            return (getHeightValue(this.islandNoise, blockX / 8, blockZ / 8) - 8.0F) / 128.0F;
        }
    }
}