package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.world.datagen.damage.ModDamageTypeProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.entity.ModEntityTypeTagsProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.entity.ModMobEffectProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.world.ModBiomeTagsProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.world.ModStructureTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = EEEABMobs.MOD_ID)
// JSON 数据生成入口
public class DataGenerators {
    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event) {
        PackOutput packOutput = event.getGenerator().getPackOutput();
        CompletableFuture<HolderLookup.Provider> worldProvider = event.getWorldLookupProvider();
        CompletableFuture<HolderLookup.Provider> reloadableProvider = event.getReloadableLookupProvider();

        DatapackBuiltinEntriesProvider worldDatapackProvider = event.addProvider(ModDatapackBuiltinProvider.createWorld(packOutput, worldProvider));
        CompletableFuture<HolderLookup.Provider> lookupWithDatapack = worldDatapackProvider.getRegistryProvider();

        event.addProvider(ModDatapackBuiltinProvider.createReloadable(packOutput, lookupWithDatapack, reloadableProvider));
        event.addProvider(new ModMobEffectProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModDamageTypeProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModStructureTagsProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModBiomeTagsProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModEntityTypeTagsProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModBlockTagsProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModItemTagsProvider(packOutput, lookupWithDatapack));
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        PackOutput packOutput = event.getGenerator().getPackOutput();
        event.addProvider(new ModModelProvider(packOutput));
    }
}
