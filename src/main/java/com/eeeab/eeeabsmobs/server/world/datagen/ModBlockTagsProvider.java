package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.util.ModTagKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, EEEABMobs.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        //挖掘相关
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                BlockInit.ANCIENT_BOUNDARY_STONE.getKey(),
                BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.getKey(),
                BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_STAIRS.getKey(),
                BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_SLAB.getKey(),
                BlockInit.ROUGH_BOUNDARY_BRICKS.getKey(),
                BlockInit.ROUGH_BOUNDARY_BRICK_STAIRS.getKey(),
                BlockInit.ROUGH_BOUNDARY_BRICK_SLAB.getKey(),
                BlockInit.ROUGH_BOUNDARY_BRICK_WALL.getKey(),
                BlockInit.CRACKED_ROUGH_BOUNDARY_BRICKS.getKey(),
                BlockInit.CHISELED_ROUGH_BOUNDARY_BRICKS.getKey(),
                BlockInit.ROUGH_BOUNDARY_STONE_PILLAR.getKey(),
                BlockInit.POLISHED_BOUNDARY_STONE.getKey(),
                BlockInit.POLISHED_BOUNDARY_STONE_STAIRS.getKey(),
                BlockInit.POLISHED_BOUNDARY_STONE_SLAB.getKey(),
                BlockInit.POLISHED_BOUNDARY_BRICKS.getKey(),
                BlockInit.POLISHED_BOUNDARY_BRICK_STAIRS.getKey(),
                BlockInit.POLISHED_BOUNDARY_BRICK_SLAB.getKey(),
                BlockInit.POLISHED_BOUNDARY_BRICK_WALL.getKey(),
                BlockInit.CRACKED_POLISHED_BOUNDARY_BRICKS.getKey(),
                BlockInit.CHISELED_POLISHED_BOUNDARY_BRICKS.getKey(),
                BlockInit.POLISHED_BOUNDARY_STONE_PILLAR.getKey(),
                BlockInit.REDSTONE_POISON_DART_TRAP.getKey(),
                BlockInit.STEPPING_FLAME_TRAP.getKey(),
                BlockInit.STEPPING_SHOCK_TRAP.getKey(),
                BlockInit.STEPPING_POISON_TRAP.getKey(),
                BlockInit.STEPPING_SKELETON_TRAP.getKey(),
                BlockInit.IMMORTAL_BLOCK.getKey(),
                BlockInit.GHOST_STEEL_BLOCK.getKey(),
                BlockInit.CUT_GHOST_STEEL_BLOCK.getKey(),
                BlockInit.CUT_GHOST_STEEL_BLOCK_STAIRS.getKey(),
                BlockInit.CUT_GHOST_STEEL_BLOCK_SLAB.getKey(),
                BlockInit.EROSION_ROCK_BRICKS.getKey(),
                BlockInit.BLIGHTED_STONE.getKey(),
                BlockInit.DARKENED_COAL_ORE.getKey(),
                BlockInit.DARKENED_IRON_ORE.getKey(),
                BlockInit.BLIGHTED_STONE_STAIRS.getKey(),
                BlockInit.BLIGHTED_STONE_SLAB.getKey(),
                BlockInit.BLIGHTED_COBBLESTONE.getKey(),
                BlockInit.BLIGHTED_COBBLESTONE_STAIRS.getKey(),
                BlockInit.BLIGHTED_COBBLESTONE_SLAB.getKey(),
                BlockInit.BLIGHTED_COBBLESTONE_WALL.getKey(),
                BlockInit.POLISHED_DARK_EROSION_ROCK_STAIRS.getKey(),
                BlockInit.POLISHED_DARK_EROSION_ROCK_SLAB.getKey(),
                BlockInit.POLISHED_DARK_EROSION_ROCK_WALL.getKey(),
                BlockInit.VOIDSHARD.getKey(),
                BlockInit.VOIDSHARD_STAIRS.getKey(),
                BlockInit.VOIDSHARD_SLAB.getKey(),
                BlockInit.VOIDSHARD_WALL.getKey(),
                BlockInit.POLISHED_VOIDSHARD.getKey(),
                BlockInit.POLISHED_VOIDSHARD_STAIRS.getKey(),
                BlockInit.POLISHED_VOIDSHARD_SLAB.getKey(),
                BlockInit.DARK_EROSION_ROCK.getKey(),
                BlockInit.CHISELED_DARK_EROSION_ROCK.getKey(),
                BlockInit.POLISHED_DARK_EROSION_ROCK.getKey(),
                BlockInit.DARK_EROSION_ROCK_BRICKS.getKey(),
                BlockInit.DARK_EROSION_ROCK_PILLAR.getKey(),
                BlockInit.CRACKED_DARK_EROSION_ROCK_BRICKS.getKey(),
                BlockInit.DARK_EROSION_ROCK_BRICKS_STAIRS.getKey(),
                BlockInit.DARK_EROSION_ROCK_BRICKS_SLAB.getKey(),
                BlockInit.DARK_EROSION_ROCK_BRICKS_WALL.getKey()
        );
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(
                BlockInit.ERODED_SOIL.getKey()
        );
        tag(BlockTags.MINEABLE_WITH_HOE).add(
                BlockInit.SOUL_LIGHT.getKey()
        );
        tag(BlockTags.NEEDS_IRON_TOOL).add(
                BlockInit.IMMORTAL_BLOCK.getKey());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(
                BlockInit.GHOST_STEEL_BLOCK.getKey(),
                BlockInit.CUT_GHOST_STEEL_BLOCK.getKey(),
                BlockInit.CUT_GHOST_STEEL_BLOCK_STAIRS.getKey(),
                BlockInit.CUT_GHOST_STEEL_BLOCK_SLAB.getKey(),
                BlockInit.REDSTONE_POISON_DART_TRAP.getKey(),
                BlockInit.STEPPING_FLAME_TRAP.getKey(),
                BlockInit.STEPPING_SHOCK_TRAP.getKey(),
                BlockInit.STEPPING_POISON_TRAP.getKey(),
                BlockInit.STEPPING_SKELETON_TRAP.getKey());
        tag(BlockTags.MINEABLE_WITH_AXE).add(
                BlockInit.BLIGHTED_OAK_LOG.getKey(),
                BlockInit.BLIGHTED_OAK_WOOD.getKey(),
                BlockInit.STRIPPED_BLIGHTED_OAK_LOG.getKey(),
                BlockInit.STRIPPED_BLIGHTED_OAK_WOOD.getKey()
        );
        //方块标签相关
        tag(ModTagKey.MOB_IMMUNE).add(
                BlockInit.DUNGEON_BRICK.getKey(),
                BlockInit.UNCARVED_BOUNDARY_STONE.getKey(),
                BlockInit.RUNIC_BOUNDARY_STONE.getKey(),
                BlockInit.BOUNDARY_CORE.getKey(),
                BlockInit.VOID_CRACK_PORTAL.getKey()
        );
        tag(Tags.Blocks.ENDERMAN_PLACE_ON_BLACKLIST).addTag(ModTagKey.MOB_IMMUNE);
        tag(BlockTags.FEATURES_CANNOT_REPLACE).addTag(ModTagKey.MOB_IMMUNE);
        tag(BlockTags.DRAGON_IMMUNE).addTag(ModTagKey.MOB_IMMUNE);
        tag(BlockTags.WITHER_IMMUNE).addTag(ModTagKey.MOB_IMMUNE);
        tag(BlockTags.GEODE_INVALID_BLOCKS).addTag(ModTagKey.MOB_IMMUNE);
        tag(BlockTags.DIRT).add(
                BlockInit.ERODED_SOIL.getKey()
        );
        tag(Tags.Blocks.STONES).add(
                BlockInit.ANCIENT_BOUNDARY_STONE.getKey(),
                BlockInit.BLIGHTED_STONE.getKey(),
                BlockInit.BLIGHTED_COBBLESTONE.getKey(),
                BlockInit.VOIDSHARD.getKey(),
                BlockInit.DARK_EROSION_ROCK.getKey()
        );
        tag(BlockTags.STONE_ORE_REPLACEABLES).add(BlockInit.BLIGHTED_STONE.getKey());
        //tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(
        //        BlockInit.DARKENED_COAL_ORE.getKey(),
        //        BlockInit.DARKENED_IRON_ORE.getKey()
        //);
        //tag(Tags.Blocks.ORES).add(
        //        BlockInit.DARKENED_COAL_ORE.getKey(),
        //        BlockInit.DARKENED_IRON_ORE.getKey()
        //);
        //tag(Tags.Blocks.ORES_COAL).add(BlockInit.DARKENED_COAL_ORE.getKey());
        //tag(Tags.Blocks.ORES_IRON).add(BlockInit.DARKENED_IRON_ORE.getKey());
        tag(BlockItemTags.LOGS_THAT_BURN.block()).add(
                BlockInit.BLIGHTED_OAK_LOG.getKey(),
                BlockInit.STRIPPED_BLIGHTED_OAK_LOG.getKey(),
                BlockInit.STRIPPED_BLIGHTED_OAK_WOOD.getKey()
        );
        tag(BlockTags.STAIRS).add(
                BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_STAIRS.getKey(),
                BlockInit.ROUGH_BOUNDARY_BRICK_STAIRS.getKey(),
                BlockInit.POLISHED_BOUNDARY_STONE_STAIRS.getKey(),
                BlockInit.POLISHED_BOUNDARY_BRICK_STAIRS.getKey(),
                BlockInit.BLIGHTED_OAK_STAIRS.getKey(),
                BlockInit.BLIGHTED_STONE_STAIRS.getKey(),
                BlockInit.BLIGHTED_COBBLESTONE_STAIRS.getKey(),
                BlockInit.POLISHED_DARK_EROSION_ROCK_STAIRS.getKey(),
                BlockInit.VOIDSHARD_STAIRS.getKey(),
                BlockInit.POLISHED_VOIDSHARD_STAIRS.getKey(),
                BlockInit.DARK_EROSION_ROCK_BRICKS_STAIRS.getKey(),
                BlockInit.CUT_GHOST_STEEL_BLOCK_STAIRS.getKey()
        );
        tag(BlockTags.SLABS).add(
                BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_SLAB.getKey(),
                BlockInit.ROUGH_BOUNDARY_BRICK_SLAB.getKey(),
                BlockInit.POLISHED_BOUNDARY_STONE_SLAB.getKey(),
                BlockInit.POLISHED_BOUNDARY_BRICK_SLAB.getKey(),
                BlockInit.BLIGHTED_OAK_SLAB.getKey(),
                BlockInit.BLIGHTED_STONE_SLAB.getKey(),
                BlockInit.BLIGHTED_COBBLESTONE_SLAB.getKey(),
                BlockInit.POLISHED_DARK_EROSION_ROCK_SLAB.getKey(),
                BlockInit.VOIDSHARD_SLAB.getKey(),
                BlockInit.POLISHED_VOIDSHARD_SLAB.getKey(),
                BlockInit.DARK_EROSION_ROCK_BRICKS_SLAB.getKey(),
                BlockInit.CUT_GHOST_STEEL_BLOCK_SLAB.getKey()
        );
        tag(BlockTags.WALLS).add(
                BlockInit.ROUGH_BOUNDARY_BRICK_WALL.getKey(),
                BlockInit.POLISHED_BOUNDARY_BRICK_WALL.getKey(),
                BlockInit.BLIGHTED_COBBLESTONE_WALL.getKey(),
                BlockInit.POLISHED_DARK_EROSION_ROCK_WALL.getKey(),
                BlockInit.VOIDSHARD_WALL.getKey(),
                BlockInit.DARK_EROSION_ROCK_BRICKS_WALL.getKey()
        );
        tag(BlockTags.FENCES).add(
                BlockInit.BLIGHTED_OAK_FENCE.getKey()
        );
        tag(BlockTags.FENCE_GATES).add(
                BlockInit.BLIGHTED_OAK_FENCE_GATE.getKey()
        );
        tag(BlockTags.DOORS).add(
                BlockInit.BLIGHTED_OAK_DOOR.getKey()
        );
        tag(BlockTags.TRAPDOORS).add(
                BlockInit.BLIGHTED_OAK_TRAPDOOR.getKey()
        );
        tag(BlockTags.PRESSURE_PLATES).add(
                BlockInit.BLIGHTED_OAK_PRESSURE_PLATE.getKey(),
                BlockInit.BLIGHTED_STONE_PRESSURE_PLATE.getKey()
        );
        tag(BlockTags.BUTTONS).add(
                BlockInit.BLIGHTED_OAK_BUTTON.getKey(),
                BlockInit.BLIGHTED_STONE_BUTTON.getKey()
        );
    }
}