package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.init.ArmorMaterialInit;
import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import com.eeeab.eeeabsmobs.server.item.util.ModToolsTier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, EEEABMobs.MOD_ID);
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

        // 26.1.2 工具与盔甲修理材料标签
        tag(ArmorMaterialInit.REPAIRS_GHOST_WARRIOR_ARMOR).add(
                ItemInit.GHOST_STEEL_INGOT.get()
        );
        tag(ModToolsTier.REPAIRS_RELICRON_TOOL).add(
                ItemInit.ANCIENT_DRIVE_CRYSTAL.get()
        );
        tag(ModToolsTier.REPAIRS_IMMORTAL_TOOL).add(
                ItemInit.IMMORTAL_INGOT.get()
        );
        tag(ModToolsTier.REPAIRS_GHOST_STEEL_TOOL).add(
                ItemInit.GHOST_STEEL_INGOT.get()
        );
    }
}
