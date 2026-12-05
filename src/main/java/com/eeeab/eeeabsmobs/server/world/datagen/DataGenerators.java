package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.world.datagen.damage.ModDamageTypeProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.entity.ModEntityTypeTagsProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.entity.ModMobEffectProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.loot.ModBlockLootTables;
import com.eeeab.eeeabsmobs.server.world.datagen.loot.ModEntityLootTables;
import com.eeeab.eeeabsmobs.server.world.datagen.world.ModBiomeTagsProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.world.ModStructureTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = EEEABMobs.MOD_ID)
// JSON 数据生成入口
public class DataGenerators {
    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event) {
        PackOutput packOutput = event.getGenerator().getPackOutput();
        CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider();

        ModDatapackBuiltinProvider datapackProvider = event.addProvider(new ModDatapackBuiltinProvider(packOutput, provider));
        CompletableFuture<HolderLookup.Provider> lookupWithDatapack = datapackProvider.getRegistryProvider();

        event.addProvider(new ModRecipeProvider.Runner(packOutput, lookupWithDatapack));
        event.addProvider(new ModMobEffectProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModDamageTypeProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModStructureTagsProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModBiomeTagsProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModEntityTypeTagsProvider(packOutput, lookupWithDatapack));
        event.addProvider(createLootProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModBlockTagsProvider(packOutput, lookupWithDatapack));
        event.addProvider(new ModItemTagsProvider(packOutput, lookupWithDatapack));
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        PackOutput packOutput = event.getGenerator().getPackOutput();
        event.addProvider(new ModModelProvider(packOutput));
    }

    private static LootTableProvider createLootProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        return new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(ModBlockLootTables::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(ModEntityLootTables::new, LootContextParamSets.ENTITY)
        ), lookupProvider);
    }
}
