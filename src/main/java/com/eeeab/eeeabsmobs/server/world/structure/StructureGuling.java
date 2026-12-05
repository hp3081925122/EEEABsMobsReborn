package com.eeeab.eeeabsmobs.server.world.structure;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.entity.mob.relicron.AbstractRelicron;
import com.eeeab.eeeabsmobs.server.init.EntityInit;
import com.eeeab.eeeabsmobs.server.init.StructuresInit;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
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
import net.minecraft.world.level.levelgen.structure.templatesystem.ProtectedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Map;
import java.util.Optional;

public class StructureGuling extends Structure {
    public static final MapCodec<StructureGuling> CODEC = simpleCodec(StructureGuling::new);
    private static final ResourceLocation ANCIENT_TOMB_1 = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guling_1");
    private static final ResourceLocation ANCIENT_TOMB_2 = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guling_2");
    private static final ResourceLocation ANCIENT_TOMB_3 = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guling_3");
    private static final ResourceLocation ANCIENT_TOMB_4 = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guling_4");
    private static final Map<ResourceLocation, BlockPos> OFFSET = new ImmutableMap.Builder<ResourceLocation, BlockPos>()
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
        start(context.structureTemplateManager(), blockPos, rotation, builder, context.random());
    }

    // 拼接古陵四象限结构模板
    private static void start(StructureTemplateManager manager, BlockPos pos, Rotation rotation, StructurePiecesBuilder builder, WorldgenRandom random) {
        int x = pos.getX();
        int z = pos.getZ();
        BlockPos rotationOffset = (new BlockPos(27, 1, 27)).rotate(rotation);
        BlockPos blockPos = rotationOffset.offset(x, pos.getY(), z);
        builder.addPiece(new Piece(manager, ANCIENT_TOMB_1, rotation, blockPos));

        rotationOffset = new BlockPos(1, 1, 27).rotate(rotation);
        blockPos = rotationOffset.offset(x, pos.getY(), z);
        builder.addPiece(new Piece(manager, ANCIENT_TOMB_2, rotation, blockPos));

        rotationOffset = new BlockPos(1, 1, 1).rotate(rotation);
        blockPos = rotationOffset.offset(x, pos.getY(), z);
        builder.addPiece(new Piece(manager, ANCIENT_TOMB_3, rotation, blockPos));

        rotationOffset = new BlockPos(27, 1, 1).rotate(rotation);
        blockPos = rotationOffset.offset(x, pos.getY(), z);
        builder.addPiece(new Piece(manager, ANCIENT_TOMB_4, rotation, blockPos));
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
        public Piece(StructureTemplateManager manager, ResourceLocation location, Rotation rotation, BlockPos blockPos) {
            super(StructuresInit.ANCIENT_GUL.get(), 0, manager, location, location.toString(), makeSettings(rotation), makePosition(location, blockPos));
        }

        public Piece(StructureTemplateManager templateManagerIn, CompoundTag tagCompound) {
            super(StructuresInit.ANCIENT_GUL.get(), tagCompound, templateManagerIn, (location) -> makeSettings(Rotation.valueOf(tagCompound.getString("Rot"))));
        }

        public Piece(StructurePieceSerializationContext context, CompoundTag tag) {
            this(context.structureTemplateManager(), tag);
        }

        private static StructurePlaceSettings makeSettings(Rotation rotation) {
            BlockIgnoreProcessor blockignoreprocessor = BlockIgnoreProcessor.STRUCTURE_BLOCK;
            return (new StructurePlaceSettings())
                    .setRotation(rotation)
                    .setMirror(Mirror.NONE)
                    .addProcessor(blockignoreprocessor)
                    .addProcessor(new ProtectedBlockProcessor(BlockTags.FEATURES_CANNOT_REPLACE))
                    .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        }

        private static BlockPos makePosition(ResourceLocation location, BlockPos blockPos) {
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
                spawnGulingEntity(EntityInit.NAMELESS_GUARDIAN.get().create(levelAccessor.getLevel()), blockPos, levelAccessor);
            }
            if ("elite_spawn".equals(function)) {
                spawnGulingEntity(EntityInit.GULING_SENTINEL_HEAVY.get().create(levelAccessor.getLevel()), blockPos, levelAccessor);
            }
            if ("normal_spawn".equals(function)) {
                spawnGulingEntity(EntityInit.GULING_SENTINEL.get().create(levelAccessor.getLevel()), blockPos, levelAccessor);
            }
        }

        private static void spawnGulingEntity(AbstractRelicron entity, BlockPos blockPos, ServerLevelAccessor levelAccessor) {
            levelAccessor.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 2);
            if (entity != null) {
                entity.moveTo(blockPos, 0, 0);
                entity.finalizeSpawn(levelAccessor, levelAccessor.getCurrentDifficultyAt(blockPos), MobSpawnType.STRUCTURE, null);
                entity.setActive(false);
                entity.setAlwaysActive(false);
                levelAccessor.addFreshEntity(entity);
            }
        }
    }
}
