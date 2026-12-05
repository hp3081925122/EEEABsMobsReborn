package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.init.ArmorMaterialInit;
import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import com.eeeab.eeeabsmobs.server.item.util.ModToolsTier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, EEEABMobs.MOD_ID);
    }

    private static ResourceKey<Item> blockItemKey(DeferredHolder<Block, ?> blockHolder) {
        return ResourceKey.create(Registries.ITEM, blockHolder.getId());
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.LOGS_THAT_BURN).add(
                blockItemKey(BlockInit.BLIGHTED_OAK_LOG),
                blockItemKey(BlockInit.STRIPPED_BLIGHTED_OAK_LOG),
                blockItemKey(BlockInit.STRIPPED_BLIGHTED_OAK_WOOD)
        );
        tag(ItemTags.STONE_CRAFTING_MATERIALS).add(
                blockItemKey(BlockInit.BLIGHTED_COBBLESTONE),
                blockItemKey(BlockInit.DARK_EROSION_ROCK)
        );
        tag(ItemTags.STONE_TOOL_MATERIALS).add(
                blockItemKey(BlockInit.BLIGHTED_COBBLESTONE),
                blockItemKey(BlockInit.DARK_EROSION_ROCK)
        );

        // 1.21+ 附魔资格按物品标签判定，必须补全自定义武器、工具与盔甲的原版标签
        tag(ItemTags.SWORDS).add(
                ItemInit.BUSTER_GAUNTLET.getKey(),
                ItemInit.CHAINSWORD.getKey(),
                ItemInit.IMMORTAL_SWORD.getKey(),
                ItemInit.THE_NETHERWORLD_KATANA.getKey()
        );
        tag(ItemTags.AXES).add(
                ItemInit.DOOMBOLT_AXE.getKey(),
                ItemInit.GUARDIAN_AXE.getKey(),
                ItemInit.IMMORTAL_AXE.getKey()
        );
        tag(ItemTags.PICKAXES).add(
                ItemInit.SKYFALL_HAMMER.getKey()
        );
        tag(ItemTags.HEAD_ARMOR).add(
                ItemInit.GHOST_WARRIOR_HELMET.getKey()
        );
        tag(ItemTags.CHEST_ARMOR).add(
                ItemInit.GHOST_WARRIOR_CHESTPLATE.getKey()
        );
        tag(ItemTags.LEG_ARMOR).add(
                ItemInit.GHOST_WARRIOR_LEGGINGS.getKey()
        );
        tag(ItemTags.FOOT_ARMOR).add(
                ItemInit.GHOST_WARRIOR_BOOTS.getKey()
        );

        // 26.2 工具与盔甲修理材料标签
        tag(ArmorMaterialInit.REPAIRS_GHOST_WARRIOR_ARMOR).add(
                ItemInit.GHOST_STEEL_INGOT.getKey()
        );
        tag(ModToolsTier.REPAIRS_RELICRON_TOOL).add(
                ItemInit.ANCIENT_DRIVE_CRYSTAL.getKey()
        );
        tag(ModToolsTier.REPAIRS_IMMORTAL_TOOL).add(
                ItemInit.IMMORTAL_INGOT.getKey()
        );
        tag(ModToolsTier.REPAIRS_GHOST_STEEL_TOOL).add(
                ItemInit.GHOST_STEEL_INGOT.getKey()
        );
    }
}
