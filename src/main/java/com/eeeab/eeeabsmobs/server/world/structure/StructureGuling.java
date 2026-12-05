package com.eeeab.eeeabsmobs.server.world.structure;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.AbstractRelicron;
import com.eeeab.eeeabsmobs.server.init.EntityInit;
import com.eeeab.eeeabsmobs.server.init.StructuresInit;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.NopProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProtectedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Map;
import java.util.Optional;

public class StructureGuling extends Structure {
    public static final MapCodec<StructureGuling> CODEC = simpleCodec(StructureGuling::new);
    private static final Identifier ANCIENT_TOMB_1 = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guling_1");
    private static final Identifier ANCIENT_TOMB_2 = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guling_2");
    private static final Identifier ANCIENT_TOMB_3 = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guling_3");
    private static final Identifier ANCIENT_TOMB_4 = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guling_4");
    private static final Map<Identifier, BlockPos> OFFSET = new ImmutableMap.Builder<Identifier, BlockPos>()
            .put(ANCIENT_TOMB_1, new BlockPos(0, 1, 0))
            .put(ANCIENT_TOMB_2, new BlockPos(0, 1, 0))
            .put(ANCIENT_TOMB_3, new BlockPos(0, 1, 0))
            .put(ANCIENT_TOMB_4, new BlockPos(0, 1, 0))
            .build();

    protected StructureGuling(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos blockPos = new BlockPos(context.chunkPos().getMinBlockX(), -32, context.chunkPos().getMinBlockZ());
        return Optional.of(new GenerationStub(blockPos, (value) -> generatePieces(value, context, blockPos)));
    }

    private static void generatePieces(StructurePiecesBuilder builder, GenerationContext context, BlockPos blockPos) {
        Rotation rotation = Rotation.NONE;
        start(context.registryAccess(), context.structureTemplateManager(), blockPos, rotation, builder, context.random());
    }

    // 拼接古陵四象限结构模板
    private static void start(HolderLookup.Provider registries, StructureTemplateManager manager, BlockPos pos, Rotation rotation, StructurePiecesBuilder builder, WorldgenRandom random) {
        int x = pos.getX();
        int z = pos.getZ();
        BlockPos rotationOffset = (new BlockPos(27, 1, 27)).rotate(rotation);
        BlockPos blockPos = rotationOffset.offset(x, pos.getY(), z);
        builder.addPiece(new Piece(registries, manager, ANCIENT_TOMB_1, rotation, blockPos));

        rotationOffset = new BlockPos(1, 1, 27).rotate(rotation);
        blockPos = rotationOffset.offset(x, pos.getY(), z);
        builder.addPiece(new Piece(registries, manager, ANCIENT_TOMB_2, rotation, blockPos));

        rotationOffset = new BlockPos(1, 1, 1).rotate(rotation);
        blockPos = rotationOffset.offset(x, pos.getY(), z);
        builder.addPiece(new Piece(registries, manager, ANCIENT_TOMB_3, rotation, blockPos));

        rotationOffset = new BlockPos(27, 1, 1).rotate(rotation);
        blockPos = rotationOffset.offset(x, pos.getY(), z);
        builder.addPiece(new Piece(registries, manager, ANCIENT_TOMB_4, rotation, blockPos));
    }

    @Override
    public StructureType<?> type() {
        return StructuresInit.ANCIENT_GULING_STRUCTURE.get();
    }

    @Override
    public GenerationStep.Decoration step() {
        return GenerationStep.Decoration.SURFACE_STRUCTURES;
    }

    public static class Piece extends TemplateStructurePiece {
        public Piece(HolderLookup.Provider registries, StructureTemplateManager manager, Identifier location, Rotation rotation, BlockPos blockPos) {
            super(StructuresInit.ANCIENT_GUL.get(), 0, manager, location, location.toString(), makeSettings(registries, rotation), makePosition(location, blockPos));
        }

        public Piece(HolderLookup.Provider registries, StructureTemplateManager templateManagerIn, CompoundTag tagCompound) {
            super(StructuresInit.ANCIENT_GUL.get(), tagCompound, templateManagerIn, (location) -> makeSettings(registries, Rotation.valueOf(tagCompound.getStringOr("Rot", "NONE"))));
        }

        public Piece(StructurePieceSerializationContext context, CompoundTag tag) {
            this(context.registryAccess(), context.structureTemplateManager(), tag);
        }

        // 修正旧版结构模板内物品展示框等方块附着实体的 block_pos 为放置后的实际世界坐标
        private static final StructureProcessor BLOCK_ATTACHED_ENTITY_POS_FIXER = new StructureProcessor() {
            @Override
            public MapCodec<? extends StructureProcessor> codec() {
                return NopProcessor.MAP_CODEC;
            }

            @Override
            public StructureTemplate.StructureEntityInfo processEntity(
                    LevelReader world,
                    BlockPos seedPos,
                    StructureTemplate.StructureEntityInfo rawEntityInfo,
                    StructureTemplate.StructureEntityInfo entityInfo,
                    StructurePlaceSettings placementSettings,
                    StructureTemplate template
            ) {
                if (entityInfo != null && entityInfo.nbt != null) {
                    String entityId = entityInfo.nbt.getStringOr("id", "");
                    if (entityInfo.nbt.contains("block_pos")
                            || "minecraft:item_frame".equals(entityId)
                            || "minecraft:glow_item_frame".equals(entityId)
                            || "minecraft:painting".equals(entityId)) {
                        CompoundTag fixedTag = entityInfo.nbt.copy();
                        BlockPos targetPos = entityInfo.blockPos;
                        fixedTag.putIntArray("block_pos", new int[]{targetPos.getX(), targetPos.getY(), targetPos.getZ()});
                        fixedTag.remove("TileX");
                        fixedTag.remove("TileY");
                        fixedTag.remove("TileZ");
                        return new StructureTemplate.StructureEntityInfo(entityInfo.pos, targetPos, fixedTag);
                    }
                }
                return entityInfo;
            }
        };

        private static StructurePlaceSettings makeSettings(HolderLookup.Provider registries, Rotation rotation) {
            BlockIgnoreProcessor blockignoreprocessor = BlockIgnoreProcessor.STRUCTURE_BLOCK;
            return (new StructurePlaceSettings())
                    .setRotation(rotation)
                    .setMirror(Mirror.NONE)
                    .addProcessor(blockignoreprocessor)
                    .addProcessor(new ProtectedBlockProcessor(registries.lookupOrThrow(Registries.BLOCK).getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE)))
                    .addProcessor(BLOCK_ATTACHED_ENTITY_POS_FIXER)
                    .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        }

        private static BlockPos makePosition(Identifier location, BlockPos blockPos) {
            return blockPos.offset(StructureGuling.OFFSET.get(location));
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag compoundTag) {
            super.addAdditionalSaveData(context, compoundTag);
            compoundTag.putString("Rot", this.placeSettings.getRotation().name());
        }

        @Override
        protected void handleDataMarker(String function, BlockPos blockPos, ServerLevelAccessor levelAccessor, RandomSource source, BoundingBox box) {
            if ("boss_spawn".equals(function)) {
                spawnGulingEntity(EntityInit.NAMELESS_GUARDIAN.get().create(levelAccessor.getLevel(), EntitySpawnReason.STRUCTURE), blockPos, levelAccessor);
            }
            if ("elite_spawn".equals(function)) {
                spawnGulingEntity(EntityInit.GULING_SENTINEL_HEAVY.get().create(levelAccessor.getLevel(), EntitySpawnReason.STRUCTURE), blockPos, levelAccessor);
            }
            if ("normal_spawn".equals(function)) {
                spawnGulingEntity(EntityInit.GULING_SENTINEL.get().create(levelAccessor.getLevel(), EntitySpawnReason.STRUCTURE), blockPos, levelAccessor);
            }
        }

        private static void spawnGulingEntity(AbstractRelicron entity, BlockPos blockPos, ServerLevelAccessor levelAccessor) {
            levelAccessor.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 2);
            if (entity != null) {
                entity.snapTo(blockPos, 0, 0);
                entity.finalizeSpawn(levelAccessor, levelAccessor.getCurrentDifficultyAt(blockPos), EntitySpawnReason.STRUCTURE, null);
                entity.setActive(false);
                entity.setAlwaysActive(false);
                levelAccessor.addFreshEntity(entity);
            }
        }
    }
}
