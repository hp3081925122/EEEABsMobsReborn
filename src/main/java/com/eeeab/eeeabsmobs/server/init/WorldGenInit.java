package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.world.level.feature.EmptyFoliagePlacer;
import com.eeeab.eeeabsmobs.server.world.level.feature.WitheredTrunkPlacer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WorldGenInit {
    public static final DeferredRegister<TrunkPlacerType<?>> TREE_TRUNK_PLACER_TYPES = DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, EEEABMobs.MOD_ID);
    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACER_PLACER = DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, EEEABMobs.MOD_ID);
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<WitheredTrunkPlacer>> DEAD_TREE = TREE_TRUNK_PLACER_TYPES.register("dead_tree", () -> new TrunkPlacerType<>(WitheredTrunkPlacer.CODEC));
    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<EmptyFoliagePlacer>> EMPTY_LEAVE = FOLIAGE_PLACER_PLACER.register("empty_leave", () -> new FoliagePlacerType<>(EmptyFoliagePlacer.CODEC));

    public static void register(IEventBus bus) {
        TREE_TRUNK_PLACER_TYPES.register(bus);
        FOLIAGE_PLACER_PLACER.register(bus);
    }
}
