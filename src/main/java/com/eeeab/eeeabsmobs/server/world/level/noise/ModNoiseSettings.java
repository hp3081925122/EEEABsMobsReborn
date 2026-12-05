package com.eeeab.eeeabsmobs.server.world.level.noise;

import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.world.level.ModSurfaceRuleData;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;

import java.util.List;
import java.util.Optional;

public class ModNoiseSettings {
    public static NoiseGeneratorSettings voidCrack(BootstrapContext<?> context) {
        HolderGetter<DensityFunction> densityFunction = context.lookup(Registries.DENSITY_FUNCTION);
        DensityFunction densityFunction1 = DensityFunctions.cache(new CrackIslandDensity(0L));
        // 保留原始未启用的最终密度引用结构
        DensityFunction densityFunction2 = null;
        NoiseRouter router = new NoiseRouter(
                DensityFunctions.zero(),
                DensityFunctions.zero(),
                DensityFunctions.zero(),
                densityFunction1,
                DensityFunctions.zero(),
                DensityFunctions.zero(),
                slideEndLike(DensityFunctions.add(
                        densityFunction1,
                        DensityFunctions.constant(-0.703125F)
                ), 0, 128),
                densityFunction2
        );
        return new NoiseGeneratorSettings(
                NoiseSettings.create(0, 128),
                BlockInit.BLIGHTED_STONE.get().defaultBlockState(),
                Blocks.AIR.defaultBlockState(),
                router,
                Holder.direct(ModSurfaceRuleData.voidCrack()),
                List.of(),
                0,
                true,
                Optional.empty(),
                true,
                NoiseGeneratorSettings.DebugFunctions.EMPTY
        );
    }

    private static DensityFunction slideEndLike(DensityFunction func, int minY, int height) {
        return slide(func, minY, height, 72, -184, -23.4375F, 4, 32, -0.234375F);
    }

    private static DensityFunction slide(DensityFunction func, int minY, int height, int startY, int endY, float startVal, int bottomStart, int bottomEnd, float bottomVal) {
        DensityFunction gradient = DensityFunctions.yClampedGradient(
                minY + height - startY,
                minY + height - endY,
                1.0F, 0.0F
        );
        DensityFunction lerped = DensityFunctions.lerp(gradient, startVal, func);
        DensityFunction bottomGradient = DensityFunctions.yClampedGradient(
                minY + bottomStart,
                minY + bottomEnd,
                0.0F, 1.0F
        );
        return DensityFunctions.lerp(bottomGradient, bottomVal, lerped);
    }

    private static DensityFunction postProcess(DensityFunction function) {
        DensityFunction densityfunction = DensityFunctions.blendDensity(function);
        return DensityFunctions.mul(DensityFunctions.interpolated(densityfunction, 8, 4), DensityFunctions.constant(0.64F)).squeeze();
    }
}

