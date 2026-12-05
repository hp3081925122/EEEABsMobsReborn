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
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = EEEABMobs.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
// json 数据生成
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider();
        boolean includeServer = event.includeServer();
        boolean includeClient = event.includeClient();

        ModDatapackBuiltinProvider datapackProvider = new ModDatapackBuiltinProvider(packOutput, provider);
        CompletableFuture<HolderLookup.Provider> lookupWithDatapack = datapackProvider.getRegistryProvider();

        generator.addProvider(includeServer, datapackProvider);
        generator.addProvider(includeClient, new ModBlockStateProvider(packOutput, helper));
        generator.addProvider(includeClient, new ModItemModelProvider(packOutput, helper));
        generator.addProvider(includeServer, new ModRecipeProvider(packOutput, lookupWithDatapack));
        generator.addProvider(includeServer, new ModMobEffectProvider(packOutput, lookupWithDatapack, helper));
        generator.addProvider(includeServer, new ModDamageTypeProvider(packOutput, lookupWithDatapack, helper));
        generator.addProvider(includeServer, new ModStructureTagsProvider(packOutput, lookupWithDatapack, helper));
        generator.addProvider(includeServer, new ModBiomeTagsProvider(packOutput, lookupWithDatapack, helper));
        generator.addProvider(includeServer, new ModEntityTypeTagsProvider(packOutput, lookupWithDatapack, helper));
        ModBlockTagsProvider blockTagsProvider = new ModBlockTagsProvider(packOutput, lookupWithDatapack, helper);
        generator.addProvider(includeServer, createLootProvider(packOutput, lookupWithDatapack));
        generator.addProvider(includeServer, blockTagsProvider);
        generator.addProvider(includeServer, new ModItemTagsProvider(packOutput, lookupWithDatapack, blockTagsProvider.contentsGetter(), helper));
    }

    private static LootTableProvider createLootProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        return new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(ModBlockLootTables::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(ModEntityLootTables::new, LootContextParamSets.ENTITY)
        ), lookupProvider);
    }
}
