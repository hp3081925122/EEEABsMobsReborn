package com.eeeab.eeeabsmobs.server.world.datagen.place;

import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.util.ModResourceKey;
import com.eeeab.eeeabsmobs.server.world.level.feature.EmptyFoliagePlacer;
import com.eeeab.eeeabsmobs.server.world.level.feature.WitheredTrunkPlacer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

public class ModConfiguredFeatures {
    public static void bootstrap(BootstrapContext<Feature> context) {
        RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        register(context, ModResourceKey.ORE_ANCIENT_BOUNDARY_STONE, new OreFeature(
                deepslateReplaceables, BlockInit.ANCIENT_BOUNDARY_STONE.get().defaultBlockState(), 24));

        HolderGetter<BlockStateProvider> blockStateProviders = context.lookup(Registries.BLOCK_STATE_PROVIDER);
        Holder<BlockStateProvider> belowTrunkProvider = blockStateProviders.getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);
        register(context, ModResourceKey.BLIGHTED_OAK, new TreeFeature.Builder(
                BlockStateProvider.of(BlockInit.BLIGHTED_OAK_LOG.get()),
                new WitheredTrunkPlacer(6, 3, 2, 0.8F, 4, 3, 2, 3),
                BlockStateProvider.of(Blocks.AIR),
                new EmptyFoliagePlacer(),
                new TwoLayersFeatureSize(0, 0, 0),
                belowTrunkProvider)
                .build());
    }

    private static void register(BootstrapContext<Feature> context, ResourceKey<Feature> key, Feature feature) {
        context.register(key, feature);
    }
}