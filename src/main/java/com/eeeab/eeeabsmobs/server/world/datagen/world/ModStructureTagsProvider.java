package com.eeeab.eeeabsmobs.server.world.datagen.world;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.util.ModResourceKey;
import com.eeeab.eeeabsmobs.server.util.ModTagKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.StructureTagsProvider;

import java.util.concurrent.CompletableFuture;

public class ModStructureTagsProvider extends StructureTagsProvider {
    public ModStructureTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider, EEEABMobs.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTagKey.EYE_OF_COREFORGE_RUINS).addOptional(ModResourceKey.COREFORGE_RUINS);
        tag(ModTagKey.EYE_OF_GULING).addOptional(ModResourceKey.GULING);
        tag(ModTagKey.EYE_OF_BLOODY_ALTAR).addOptional(ModResourceKey.BLOODY_ALTAR);
    }
}
