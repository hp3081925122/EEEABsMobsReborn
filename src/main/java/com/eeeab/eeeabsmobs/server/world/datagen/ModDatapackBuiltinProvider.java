package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.world.datagen.damage.ModDamageSourceProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.loot.ModBlockLootTables;
import com.eeeab.eeeabsmobs.server.world.datagen.loot.ModEntityLootTables;
import com.eeeab.eeeabsmobs.server.world.datagen.place.ModBiomeModifierProvider;
import com.eeeab.eeeabsmobs.server.world.datagen.place.ModConfiguredFeatures;
import com.eeeab.eeeabsmobs.server.world.datagen.place.ModPlacedFeatures;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

// 数据包世界层与可重载层内建注册表生成配置
public final class ModDatapackBuiltinProvider {
    public static final RegistrySetBuilder WORLD_BUILDER = new RegistrySetBuilder()
            .add(Registries.DAMAGE_TYPE, ModDamageSourceProvider::boostrap)
            .add(Registries.FEATURE, ModConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModBiomeModifierProvider::bootstrap);

    public static final RegistrySetBuilder RELOADABLE_BUILDER = new RegistrySetBuilder()
            .add(RecipeProvider.asBootstrap(ModRecipeProvider::new))
            .add(Registries.LOOT_TABLE, new LootTableProvider(Set.of(), List.of(
                    new LootTableProvider.SubProviderEntry(ModBlockLootTables::new, LootContextParamSets.BLOCK),
                    new LootTableProvider.SubProviderEntry(ModEntityLootTables::new, LootContextParamSets.ENTITY)
            )));

    private ModDatapackBuiltinProvider() {
    }

    public static DatapackBuiltinEntriesProvider createWorld(PackOutput output, CompletableFuture<HolderLookup.Provider> worldRegistries) {
        return DatapackBuiltinEntriesProvider.forWorldLayer(output, "EEEABsMobs World Registries", worldRegistries, WORLD_BUILDER, Set.of(EEEABMobs.MOD_ID));
    }

    public static DatapackBuiltinEntriesProvider createReloadable(PackOutput output, CompletableFuture<HolderLookup.Provider> worldRegistries, CompletableFuture<HolderLookup.Provider> reloadableRegistries) {
        return DatapackBuiltinEntriesProvider.forReloadableLayer(output, "EEEABsMobs Reloadable Registries", worldRegistries, reloadableRegistries, RELOADABLE_BUILDER, Set.of(EEEABMobs.MOD_ID));
    }
}
