package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.block.*;
import com.eeeab.eeeabsmobs.server.block.grower.BlightedOakGrower;
import com.eeeab.eeeabsmobs.server.block.properties.SGACharacter;
import com.eeeab.eeeabsmobs.server.block.trapImpl.*;
import com.eeeab.eeeabsmobs.server.item.util.ModBlockEntityItemRender;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumSet;
import java.util.function.Function;
import java.util.function.Supplier;

public class BlockInit {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, EEEABMobs.MOD_ID);

    public static final DeferredHolder<Block, Block> DUNGEON_BRICK = registryBlock("dungeon_brick", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.BEDROCK).noLootTable(), false);

    public static final DeferredHolder<Block, Block> IRON_GRATE = registryBlock("iron_grate", BlockIronGrate::new, () -> BlockBehaviour.Properties
            .of().strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion().isValidSpawn(BlockInit::never)
            .isRedstoneConductor(BlockInit::never).isSuffocating(BlockInit::never).isViewBlocking(BlockInit::never), false);
    public static final DeferredHolder<Block, Block> BOUNDARY_LAMP = registryBlock("boundary_lamp", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.REDSTONE_LAMP).lightLevel((blockState) -> 15), false);
    public static final DeferredHolder<Block, Block> SOUL_LIGHT = registryBlock("soul_light", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.SHROOMLIGHT).lightLevel((blockState) -> 13), false);
    public static final DeferredHolder<Block, Block> ANCIENT_BOUNDARY_STONE = registryBlock("ancient_boundary_stone", props -> new DropExperienceBlock(UniformInt.of(1, 2), props), () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.COBBLED_DEEPSLATE).strength(4F, 6F).requiresCorrectToolForDrops(), false);

    public static final DeferredHolder<Block, Block> POLISHED_ROUGH_BOUNDARY_STONE = registryBlock("polished_rough_boundary_stone", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.ANCIENT_BOUNDARY_STONE.get()).strength(4F, 6.0F).sound(SoundType.DEEPSLATE_BRICKS), false);
    public static final DeferredHolder<Block, Block> POLISHED_ROUGH_BOUNDARY_STONE_STAIRS = registryBlock("polished_rough_boundary_stone_stairs", props -> new StairBlock(POLISHED_ROUGH_BOUNDARY_STONE.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_ROUGH_BOUNDARY_STONE.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_ROUGH_BOUNDARY_STONE_SLAB = registryBlock("polished_rough_boundary_stone_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_ROUGH_BOUNDARY_STONE.get()), false);

    public static final DeferredHolder<Block, Block> ROUGH_BOUNDARY_BRICKS = registryBlock("rough_boundary_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get()), false);
    public static final DeferredHolder<Block, Block> CRACKED_ROUGH_BOUNDARY_BRICKS = registryBlock("cracked_rough_boundary_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.ROUGH_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> CHISELED_ROUGH_BOUNDARY_BRICKS = registryBlock("chiseled_rough_boundary_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.ROUGH_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> ROUGH_BOUNDARY_STONE_PILLAR = registryBlock("rough_boundary_stone_pillar", BlockRotatedPillar::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.ROUGH_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> ROUGH_BOUNDARY_BRICK_STAIRS = registryBlock("rough_boundary_brick_stairs", props -> new StairBlock(ROUGH_BOUNDARY_BRICKS.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(ROUGH_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> ROUGH_BOUNDARY_BRICK_SLAB = registryBlock("rough_boundary_brick_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(ROUGH_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> ROUGH_BOUNDARY_BRICK_WALL = registryBlock("rough_boundary_brick_wall", WallBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(ROUGH_BOUNDARY_BRICKS.get()), false);

    public static final DeferredHolder<Block, Block> POLISHED_BOUNDARY_STONE = registryBlock("polished_boundary_stone", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.ROUGH_BOUNDARY_BRICKS.get()).strength(4.0F, 6.0F), false);
    public static final DeferredHolder<Block, Block> POLISHED_BOUNDARY_STONE_STAIRS = registryBlock("polished_boundary_stone_stairs", props -> new StairBlock(ROUGH_BOUNDARY_BRICKS.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_BOUNDARY_STONE.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_BOUNDARY_STONE_SLAB = registryBlock("polished_boundary_stone_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_BOUNDARY_STONE.get()), false);

    public static final DeferredHolder<Block, Block> POLISHED_BOUNDARY_BRICKS = registryBlock("polished_boundary_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.POLISHED_BOUNDARY_STONE.get()), false);
    public static final DeferredHolder<Block, Block> CRACKED_POLISHED_BOUNDARY_BRICKS = registryBlock("cracked_polished_boundary_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.POLISHED_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> CHISELED_POLISHED_BOUNDARY_BRICKS = registryBlock("chiseled_polished_boundary_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.POLISHED_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_BOUNDARY_STONE_PILLAR = registryBlock("polished_boundary_stone_pillar", BlockRotatedPillar::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.POLISHED_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_BOUNDARY_BRICK_STAIRS = registryBlock("polished_boundary_brick_stairs", props -> new StairBlock(POLISHED_BOUNDARY_BRICKS.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_BOUNDARY_BRICK_SLAB = registryBlock("polished_boundary_brick_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_BOUNDARY_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_BOUNDARY_BRICK_WALL = registryBlock("polished_boundary_brick_wall", WallBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_BOUNDARY_BRICKS.get()), false);

    public static final DeferredHolder<Block, Block> REDSTONE_POISON_DART_TRAP = registryBlock("redstone_poison_dart_trap", BlockTomeArrowsTrap::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.DEEPSLATE_BRICKS).strength(50.0F, 1200.0F), false);
    public static final DeferredHolder<Block, Block> STEPPING_FLAME_TRAP = registryBlock("stepping_flame_trap", BlockSteppingFlameTrap::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.DEEPSLATE_BRICKS).strength(50.0F, 1200.0F).randomTicks().lightLevel(state -> state.getValue(BlockStateProperties.OPEN) ? 7 : 0), false);
    public static final DeferredHolder<Block, Block> STEPPING_SHOCK_TRAP = registryBlock("stepping_shock_trap", BlockSteppingShockTrap::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.DEEPSLATE_BRICKS).strength(50.0F, 1200.0F).randomTicks().lightLevel(state -> state.getValue(BlockStateProperties.OPEN) ? 2 : 0), false);
    public static final DeferredHolder<Block, Block> UNCARVED_BOUNDARY_STONE = registryBlock("uncarved_boundary_stone", UncarvedBoundaryStoneBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.REINFORCED_DEEPSLATE).strength(-1.0F, 3600000.0F).noLootTable().lightLevel(value -> 3).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> RUNIC_BOUNDARY_STONE = registryBlock("runic_boundary_stone", props -> new BlockGalacticAlphabet(props, EnumSet.of(SGACharacter.V, SGACharacter.O, SGACharacter.I, SGACharacter.D)), () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.UNCARVED_BOUNDARY_STONE.get()).noLootTable(), false);
    public static final DeferredHolder<Block, Block> BOUNDARY_CORE = registryBlock("boundary_core", BlockVoidCrackPortalLock::new, () -> BlockBehaviour.Properties.of()
            .randomTicks().pushReaction(PushReaction.BLOCK).strength(-1.0F).sound(SoundType.STONE).lightLevel(s -> 3).noLootTable(), false);
    public static final DeferredHolder<Block, Block> VOID_CRACK_PORTAL = registryBlock("void_crack_portal", BlockVoidCrackPortal::new, () -> BlockBehaviour.Properties.of()
            .noCollision().randomTicks().pushReaction(PushReaction.BLOCK).strength(-1.0F).isValidSpawn(BlockInit::never).sound(SoundType.GLASS).lightLevel(s -> 11).noLootTable(), false);
    public static final DeferredHolder<Block, Block> EROSION_DEEPSLATE_BRICKS = registryBlock("erosion_deepslate_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.DEEPSLATE_BRICKS).lightLevel(s -> 7).noLootTable(), false);

    public static final DeferredHolder<Block, Block> SLIDING_DOOR = registryBlock("sliding_door", BlockSlidingDoor::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .noOcclusion()
            .dynamicShape()
            .strength(-1.0F, 3600000.0F)
            .noLootTable()
            .lightLevel(value -> 10)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL), true);
    public static final DeferredHolder<Block, Block> TOMBSTONE = registryBlock("tombstone", BlockTombstone::new, () -> BlockBehaviour.Properties.of()
            .lightLevel(state -> state.getValue(BlockTombstone.POWER))
            .emissiveRendering((state, level, pos) -> state.getValue(BlockTombstone.POWER) > 0)
            .strength(-1.0F, 3600000.0F)
            .sound(SoundType.STONE)
            .noLootTable(), true);
    public static final DeferredHolder<Block, Block> EROSION_ROCK_BRICKS = registryBlock("erosion_rock_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.DEEPSLATE_BRICKS).strength(10.0F, 1200.0F), false);
    public static final DeferredHolder<Block, Block> IMMORTAL_BLOCK = registryBlock("immortal_block", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.IRON_BLOCK).sound(SoundType.METAL), false);
    public static final DeferredHolder<Block, Block> GHOST_STEEL_BLOCK = registryBlock("ghost_steel_block", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.NETHERITE_BLOCK).sound(SoundType.METAL), false, () -> new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    public static final DeferredHolder<Block, Block> CUT_GHOST_STEEL_BLOCK = registryBlock("cut_ghost_steel", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BlockInit.GHOST_STEEL_BLOCK.get()), false, () -> new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    public static final DeferredHolder<Block, Block> CUT_GHOST_STEEL_BLOCK_STAIRS = registryBlock("cut_ghost_steel_stairs", props -> new StairBlock(CUT_GHOST_STEEL_BLOCK.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(CUT_GHOST_STEEL_BLOCK.get()), false, () -> new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    public static final DeferredHolder<Block, Block> CUT_GHOST_STEEL_BLOCK_SLAB = registryBlock("cut_ghost_steel_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(CUT_GHOST_STEEL_BLOCK.get()), false, () -> new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    public static final DeferredHolder<Block, Block> ERODED_SOIL = registryBlock("eroded_soil", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.MUD).sound(SoundType.MUD), false);
    public static final DeferredHolder<Block, Block> DARKENED_COAL_ORE = registryBlock("darkened_coal_ore", props -> new DropExperienceBlock(UniformInt.of(0, 2), props), () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.COAL_ORE), false);
    public static final DeferredHolder<Block, Block> DARKENED_IRON_ORE = registryBlock("darkened_iron_ore", props -> new DropExperienceBlock(ConstantInt.of(0), props), () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.IRON_ORE), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_STONE = registryBlock("blighted_stone", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.STONE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_STONE_STAIRS = registryBlock("blighted_stone_stairs", props -> new StairBlock(BLIGHTED_STONE.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_STONE.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_STONE_SLAB = registryBlock("blighted_stone_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_STONE.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_STONE_PRESSURE_PLATE = registryBlock("blighted_stone_pressure_plate", props -> new PressurePlateBlock(BlockSetType.STONE, props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_STONE.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_STONE_BUTTON = registryBlock("blighted_stone_button", props -> new ButtonBlock(BlockSetType.STONE, 20, props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_STONE.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_COBBLESTONE = registryBlock("blighted_cobblestone", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.COBBLESTONE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_COBBLESTONE_STAIRS = registryBlock("blighted_cobblestone_stairs", props -> new StairBlock(BLIGHTED_COBBLESTONE.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_COBBLESTONE.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_COBBLESTONE_SLAB = registryBlock("blighted_cobblestone_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_COBBLESTONE.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_COBBLESTONE_WALL = registryBlock("blighted_cobblestone_wall", WallBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_COBBLESTONE.get()), false);
    public static final DeferredHolder<Block, Block> VOIDSHARD = registryBlock("voidshard", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.GRANITE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> VOIDSHARD_STAIRS = registryBlock("voidshard_stairs", props -> new StairBlock(VOIDSHARD.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(VOIDSHARD.get()), false);
    public static final DeferredHolder<Block, Block> VOIDSHARD_SLAB = registryBlock("voidshard_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(VOIDSHARD.get()), false);
    public static final DeferredHolder<Block, Block> VOIDSHARD_WALL = registryBlock("voidshard_wall", WallBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(VOIDSHARD.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_VOIDSHARD = registryBlock("polished_voidshard", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.POLISHED_GRANITE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> POLISHED_VOIDSHARD_STAIRS = registryBlock("polished_voidshard_stairs", props -> new StairBlock(POLISHED_VOIDSHARD.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_VOIDSHARD.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_VOIDSHARD_SLAB = registryBlock("polished_voidshard_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_VOIDSHARD.get()), false);
    public static final DeferredHolder<Block, Block> DARK_EROSION_ROCK = registryBlock("dark_erosion_rock", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> POLISHED_DARK_EROSION_ROCK = registryBlock("polished_dark_erosion_rock", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.COBBLED_DEEPSLATE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> POLISHED_DARK_EROSION_ROCK_STAIRS = registryBlock("polished_dark_erosion_rock_stairs", props -> new StairBlock(POLISHED_DARK_EROSION_ROCK.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_DARK_EROSION_ROCK.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_DARK_EROSION_ROCK_SLAB = registryBlock("polished_dark_erosion_rock_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_DARK_EROSION_ROCK.get()), false);
    public static final DeferredHolder<Block, Block> POLISHED_DARK_EROSION_ROCK_WALL = registryBlock("polished_dark_erosion_rock_wall", WallBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(POLISHED_DARK_EROSION_ROCK.get()), false);
    public static final DeferredHolder<Block, Block> CHISELED_DARK_EROSION_ROCK = registryBlock("chiseled_dark_erosion_rock", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.COBBLED_DEEPSLATE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> DARK_EROSION_ROCK_BRICKS = registryBlock("dark_erosion_rock_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.COBBLED_DEEPSLATE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> DARK_EROSION_ROCK_PILLAR = registryBlock("dark_erosion_rock_pillar", BlockRotatedPillar::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.COBBLED_DEEPSLATE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> CRACKED_DARK_EROSION_ROCK_BRICKS = registryBlock("cracked_dark_erosion_rock_bricks", Block::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.COBBLED_DEEPSLATE).sound(SoundType.STONE), false);
    public static final DeferredHolder<Block, Block> DARK_EROSION_ROCK_BRICKS_STAIRS = registryBlock("dark_erosion_rock_bricks_stairs", props -> new StairBlock(DARK_EROSION_ROCK_BRICKS.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(DARK_EROSION_ROCK_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> DARK_EROSION_ROCK_BRICKS_SLAB = registryBlock("dark_erosion_rock_bricks_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(DARK_EROSION_ROCK_BRICKS.get()), false);
    public static final DeferredHolder<Block, Block> DARK_EROSION_ROCK_BRICKS_WALL = registryBlock("dark_erosion_rock_bricks_wall", WallBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(DARK_EROSION_ROCK_BRICKS.get()), false);

    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_LOG = registryBlock("blighted_oak_log", BlockRotatedPillar::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG), false);
    public static final DeferredHolder<Block, Block> STRIPPED_BLIGHTED_OAK_LOG = registryBlock("stripped_blighted_oak", props -> new BlockRotatedPillar(props, 5, 5), () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_WOOD = registryBlock("blighted_oak_wood", BlockRotatedPillar::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD), false);
    public static final DeferredHolder<Block, Block> STRIPPED_BLIGHTED_OAK_WOOD = registryBlock("stripped_blighted_oak_wood", props -> new BlockRotatedPillar(props, 5, 5), () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_SAPLING = registryBlock("blighted_oak_sapling", props -> new SaplingBlock(BlightedOakGrower.BLIGHTED_OAK, props), () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_PLANKS = registryBlock("blighted_oak_planks", Block::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_STAIRS = registryBlock("blighted_oak_stairs", props -> new StairBlock(BLIGHTED_OAK_PLANKS.get().defaultBlockState(), props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_OAK_PLANKS.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_SLAB = registryBlock("blighted_oak_slab", SlabBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_OAK_PLANKS.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_FENCE = registryBlock("blighted_oak_fence", FenceBlock::new, () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_OAK_PLANKS.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_FENCE_GATE = registryBlock("blighted_oak_fence_gate", props -> new FenceGateBlock(WoodType.OAK, props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_OAK_PLANKS.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_DOOR = registryBlock("blighted_oak_door", props -> new DoorBlock(BlockSetType.OAK, props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_OAK_PLANKS.get()).noOcclusion(), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_TRAPDOOR = registryBlock("blighted_oak_trapdoor", props -> new TrapDoorBlock(BlockSetType.OAK, props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_OAK_PLANKS.get()).noOcclusion(), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_PRESSURE_PLATE = registryBlock("blighted_oak_pressure_plate", props -> new PressurePlateBlock(BlockSetType.OAK, props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_OAK_PLANKS.get()), false);
    public static final DeferredHolder<Block, Block> BLIGHTED_OAK_BUTTON = registryBlock("blighted_oak_button", props -> new ButtonBlock(BlockSetType.OAK, 30, props), () -> BlockBehaviour.Properties
            .ofFullCopy(BLIGHTED_OAK_PLANKS.get()), false);
    public static final DeferredHolder<Block, Block> STEPPING_POISON_TRAP = registryBlock("stepping_poison_trap", BlockSteppingPoisonTrap::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.DEEPSLATE_BRICKS).randomTicks().strength(50.0F, 1200.0F), false);
    public static final DeferredHolder<Block, Block> STEPPING_SKELETON_TRAP = registryBlock("stepping_skeleton_trap", BlockSteppingSkeletonTrap::new, () -> BlockBehaviour.Properties
            .ofFullCopy(Blocks.DEEPSLATE_BRICKS).randomTicks().strength(50.0F, 1200.0F).lightLevel(state -> state.getValue(BlockStateProperties.OPEN) ? 2 : 0), false);

    private static class UncarvedBoundaryStoneBlock extends HorizontalDirectionalBlock {
        public static final MapCodec<UncarvedBoundaryStoneBlock> CODEC = simpleCodec(UncarvedBoundaryStoneBlock::new);

        public UncarvedBoundaryStoneBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return CODEC;
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext pContext) {
            return this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection().getOpposite());
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
            pBuilder.add(FACING);
        }
    }

    private static boolean always(BlockState state, BlockGetter getter, BlockPos pos) {
        return true;
    }

    private static boolean always(BlockState state, BlockGetter getter, BlockPos pos, EntityType<?> entityType) {
        return true;
    }

    private static Boolean never(BlockState state, BlockGetter getter, BlockPos pos, EntityType<?> entityType) {
        return false;
    }

    private static boolean never(BlockState state, BlockGetter getter, BlockPos pos) {
        return false;
    }

    private static <T extends Block> DeferredHolder<Block, T> registryBlock(
            String name,
            Function<BlockBehaviour.Properties, T> factory,
            Supplier<BlockBehaviour.Properties> blockProps,
            boolean isEntity
    ) {
        return registryBlock(name, factory, blockProps, isEntity, Item.Properties::new);
    }

    private static <T extends Block> DeferredHolder<Block, T> registryBlock(
            String name,
            Function<BlockBehaviour.Properties, T> factory,
            Supplier<BlockBehaviour.Properties> blockProps,
            boolean isEntity,
            Supplier<Item.Properties> itemProps
    ) {
        DeferredHolder<Block, T> register = BLOCKS.register(name, id ->
                factory.apply(blockProps.get().setId(ResourceKey.create(Registries.BLOCK, id))));
        registerBlockItem(name, register, itemProps, isEntity);
        return register;
    }

    private static <T extends Block> void registerBlockItem(
            String name,
            DeferredHolder<Block, T> block,
            Supplier<Item.Properties> properties,
            boolean isEntityBlock
    ) {
        ItemInit.ITEMS.register(name, id -> {
            Item.Properties props = properties.get()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .useBlockDescriptionPrefix();
            return isEntityBlock ? new ModBlockEntityItemRender(block.get(), props) : new BlockItem(block.get(), props);
        });
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
