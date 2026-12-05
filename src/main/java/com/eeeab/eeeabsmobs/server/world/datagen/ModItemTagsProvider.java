package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, EEEABMobs.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.LOGS_THAT_BURN).add(
                BlockInit.BLIGHTED_OAK_LOG.get().asItem(),
                BlockInit.STRIPPED_BLIGHTED_OAK_LOG.get().asItem(),
                BlockInit.STRIPPED_BLIGHTED_OAK_WOOD.get().asItem()
        );
        tag(ItemTags.STONE_CRAFTING_MATERIALS).add(
                BlockInit.BLIGHTED_COBBLESTONE.get().asItem(),
                BlockInit.DARK_EROSION_ROCK.get().asItem()
        );
        tag(ItemTags.STONE_TOOL_MATERIALS).add(
                BlockInit.BLIGHTED_COBBLESTONE.get().asItem(),
                BlockInit.DARK_EROSION_ROCK.get().asItem()
        );

        // 1.21+ 附魔资格按物品标签判定，必须补全自定义武器、工具与盔甲的原版标签
        tag(ItemTags.SWORDS).add(
                ItemInit.BUSTER_GAUNTLET.get(),
                ItemInit.CHAINSWORD.get(),
                ItemInit.IMMORTAL_SWORD.get(),
                ItemInit.THE_NETHERWORLD_KATANA.get()
        );
        tag(ItemTags.AXES).add(
                ItemInit.DOOMBOLT_AXE.get(),
                ItemInit.GUARDIAN_AXE.get(),
                ItemInit.IMMORTAL_AXE.get()
        );
        tag(ItemTags.PICKAXES).add(
                ItemInit.SKYFALL_HAMMER.get()
        );
        tag(ItemTags.HEAD_ARMOR).add(
                ItemInit.GHOST_WARRIOR_HELMET.get()
        );
        tag(ItemTags.CHEST_ARMOR).add(
                ItemInit.GHOST_WARRIOR_CHESTPLATE.get()
        );
        tag(ItemTags.LEG_ARMOR).add(
                ItemInit.GHOST_WARRIOR_LEGGINGS.get()
        );
        tag(ItemTags.FOOT_ARMOR).add(
                ItemInit.GHOST_WARRIOR_BOOTS.get()
        );
    }
}
