package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.render.util.ModItemStackRender;
import com.eeeab.eeeabsmobs.server.block.BlockGalacticAlphabet;
import com.eeeab.eeeabsmobs.server.block.properties.SGACharacter;
import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * 26.1.2 原生方块与物品模型数据生成器
 */
public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, EEEABMobs.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        // 标准六面同贴图方块
        blockModels.createTrivialCube(BlockInit.DUNGEON_BRICK.get());
        blockModels.createTrivialCube(BlockInit.ANCIENT_BOUNDARY_STONE.get());
        blockModels.createTrivialCube(BlockInit.CRACKED_ROUGH_BOUNDARY_BRICKS.get());
        blockModels.createTrivialCube(BlockInit.CHISELED_ROUGH_BOUNDARY_BRICKS.get());
        blockModels.createTrivialCube(BlockInit.STEPPING_SHOCK_TRAP.get());
        blockModels.createTrivialCube(BlockInit.CRACKED_POLISHED_BOUNDARY_BRICKS.get());
        blockModels.createTrivialCube(BlockInit.CHISELED_POLISHED_BOUNDARY_BRICKS.get());
        blockModels.createTrivialCube(BlockInit.IMMORTAL_BLOCK.get());
        blockModels.createTrivialCube(BlockInit.GHOST_STEEL_BLOCK.get());
        blockModels.createTrivialCube(BlockInit.EROSION_DEEPSLATE_BRICKS.get());
        blockModels.createTrivialCube(BlockInit.BOUNDARY_LAMP.get());
        blockModels.createTrivialCube(BlockInit.SOUL_LIGHT.get());
        blockModels.createTrivialCube(BlockInit.EROSION_ROCK_BRICKS.get());
        blockModels.createTrivialCube(BlockInit.ERODED_SOIL.get());
        blockModels.createTrivialCube(BlockInit.DARKENED_COAL_ORE.get());
        blockModels.createTrivialCube(BlockInit.DARKENED_IRON_ORE.get());
        blockModels.createTrivialCube(BlockInit.DARK_EROSION_ROCK.get());
        blockModels.createTrivialCube(BlockInit.CHISELED_DARK_EROSION_ROCK.get());
        blockModels.createTrivialCube(BlockInit.CRACKED_DARK_EROSION_ROCK_BRICKS.get());
        blockModels.createTrivialCube(BlockInit.IRON_GRATE.get());

        // 水平朝向与银河字母方块
        blockModels.createHorizontallyRotatedBlock(BlockInit.UNCARVED_BOUNDARY_STONE.get(), TexturedModel.CUBE);
        blockModels.createHorizontallyRotatedBlock(BlockInit.BOUNDARY_CORE.get(), TexturedModel.CUBE);
        createGalacticAlphabetBlock(blockModels, (BlockGalacticAlphabet) BlockInit.RUNIC_BOUNDARY_STONE.get());

        // 踩踏陷阱开关变体方块
        createVariantCubeBottomTop(blockModels, BlockInit.STEPPING_FLAME_TRAP.get(), BlockInit.POLISHED_BOUNDARY_STONE.get(), BlockStateProperties.OPEN, "_on", "_off");
        createVariantCubeBottomTop(blockModels, BlockInit.STEPPING_POISON_TRAP.get(), BlockInit.DARK_EROSION_ROCK_BRICKS.get(), BlockStateProperties.OPEN, "_on", "_off");
        createVariantCubeBottomTop(blockModels, BlockInit.STEPPING_SKELETON_TRAP.get(), null, BlockStateProperties.OPEN, "_on", "_off");

        // 柱状与原木类方块
        blockModels.createAxisAlignedPillarBlock(BlockInit.ROUGH_BOUNDARY_STONE_PILLAR.get(), TexturedModel.COLUMN);
        blockModels.createAxisAlignedPillarBlock(BlockInit.POLISHED_BOUNDARY_STONE_PILLAR.get(), TexturedModel.COLUMN);
        blockModels.createAxisAlignedPillarBlock(BlockInit.DARK_EROSION_ROCK_PILLAR.get(), TexturedModel.COLUMN);

        blockModels.woodProvider(BlockInit.BLIGHTED_OAK_LOG.get())
                .logWithHorizontal(BlockInit.BLIGHTED_OAK_LOG.get())
                .wood(BlockInit.BLIGHTED_OAK_WOOD.get());
        blockModels.woodProvider(BlockInit.STRIPPED_BLIGHTED_OAK_LOG.get())
                .logWithHorizontal(BlockInit.STRIPPED_BLIGHTED_OAK_LOG.get())
                .wood(BlockInit.STRIPPED_BLIGHTED_OAK_WOOD.get());

        // 方块家族（主块 + 楼梯/台阶/墙/门/栅栏/压力板/按钮）
        blockModels.family(BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get())
                .stairs(BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_STAIRS.get())
                .slab(BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_SLAB.get());
        blockModels.family(BlockInit.ROUGH_BOUNDARY_BRICKS.get())
                .stairs(BlockInit.ROUGH_BOUNDARY_BRICK_STAIRS.get())
                .slab(BlockInit.ROUGH_BOUNDARY_BRICK_SLAB.get())
                .wall(BlockInit.ROUGH_BOUNDARY_BRICK_WALL.get());

        blockModels.family(BlockInit.POLISHED_BOUNDARY_STONE.get())
                .stairs(BlockInit.POLISHED_BOUNDARY_STONE_STAIRS.get())
                .slab(BlockInit.POLISHED_BOUNDARY_STONE_SLAB.get());
        blockModels.family(BlockInit.POLISHED_BOUNDARY_BRICKS.get())
                .stairs(BlockInit.POLISHED_BOUNDARY_BRICK_STAIRS.get())
                .slab(BlockInit.POLISHED_BOUNDARY_BRICK_SLAB.get())
                .wall(BlockInit.POLISHED_BOUNDARY_BRICK_WALL.get());

        blockModels.family(BlockInit.BLIGHTED_OAK_PLANKS.get())
                .stairs(BlockInit.BLIGHTED_OAK_STAIRS.get())
                .slab(BlockInit.BLIGHTED_OAK_SLAB.get())
                .pressurePlate(BlockInit.BLIGHTED_OAK_PRESSURE_PLATE.get())
                .button(BlockInit.BLIGHTED_OAK_BUTTON.get())
                .fence(BlockInit.BLIGHTED_OAK_FENCE.get())
                .fenceGate(BlockInit.BLIGHTED_OAK_FENCE_GATE.get());

        blockModels.family(BlockInit.BLIGHTED_STONE.get())
                .stairs(BlockInit.BLIGHTED_STONE_STAIRS.get())
                .slab(BlockInit.BLIGHTED_STONE_SLAB.get())
                .pressurePlate(BlockInit.BLIGHTED_STONE_PRESSURE_PLATE.get())
                .button(BlockInit.BLIGHTED_STONE_BUTTON.get());
        blockModels.family(BlockInit.BLIGHTED_COBBLESTONE.get())
                .stairs(BlockInit.BLIGHTED_COBBLESTONE_STAIRS.get())
                .slab(BlockInit.BLIGHTED_COBBLESTONE_SLAB.get())
                .wall(BlockInit.BLIGHTED_COBBLESTONE_WALL.get());

        blockModels.family(BlockInit.POLISHED_DARK_EROSION_ROCK.get())
                .stairs(BlockInit.POLISHED_DARK_EROSION_ROCK_STAIRS.get())
                .slab(BlockInit.POLISHED_DARK_EROSION_ROCK_SLAB.get())
                .wall(BlockInit.POLISHED_DARK_EROSION_ROCK_WALL.get());
        blockModels.family(BlockInit.DARK_EROSION_ROCK_BRICKS.get())
                .stairs(BlockInit.DARK_EROSION_ROCK_BRICKS_STAIRS.get())
                .slab(BlockInit.DARK_EROSION_ROCK_BRICKS_SLAB.get())
                .wall(BlockInit.DARK_EROSION_ROCK_BRICKS_WALL.get());

        blockModels.family(BlockInit.VOIDSHARD.get())
                .stairs(BlockInit.VOIDSHARD_STAIRS.get())
                .slab(BlockInit.VOIDSHARD_SLAB.get())
                .wall(BlockInit.VOIDSHARD_WALL.get());
        blockModels.family(BlockInit.POLISHED_VOIDSHARD.get())
                .stairs(BlockInit.POLISHED_VOIDSHARD_STAIRS.get())
                .slab(BlockInit.POLISHED_VOIDSHARD_SLAB.get());
        blockModels.family(BlockInit.CUT_GHOST_STEEL_BLOCK.get())
                .stairs(BlockInit.CUT_GHOST_STEEL_BLOCK_STAIRS.get())
                .slab(BlockInit.CUT_GHOST_STEEL_BLOCK_SLAB.get());

        // 门、活板门与树苗
        blockModels.createDoor(BlockInit.BLIGHTED_OAK_DOOR.get());
        blockModels.createOrientableTrapdoor(BlockInit.BLIGHTED_OAK_TRAPDOOR.get());
        blockModels.createCrossBlockWithDefaultItem(BlockInit.BLIGHTED_OAK_SAPLING.get(), BlockModelGenerators.PlantType.NOT_TINTED);

        // 杂项与材料物品
        registerFlatItems(itemModels,
                ItemInit.LOGO_ITEM.get(),
                ItemInit.REMOVE_MOB.get(),
                ItemInit.ANIMATION_CONTROLLER.get(),
                ItemInit.COREFORGE_RUINS_EYE.get(),
                ItemInit.GULING_EYE.get(),
                ItemInit.BLOODY_ALTAR_EYE.get(),
                ItemInit.GUARDIANS_MUSIC_DISC.get(),
                ItemInit.THE_ONLY_EDICT_MUSIC_DISC.get(),
                ItemInit.THE_ARMY_OF_MINOTAUR_MUSIC_DISC.get(),
                ItemInit.HEART_OF_PAGAN.get(),
                ItemInit.ANCIENT_DRIVE_CRYSTAL.get(),
                ItemInit.BOUNDARY_BRICK.get(),
                ItemInit.CHAIN_GEAR.get(),
                ItemInit.GUARDIAN_CUBE.get(),
                ItemInit.IMMORTAL_INGOT.get(),
                ItemInit.GHOST_STEEL_INGOT.get(),
                ItemInit.RELICRON_UPGRADE_SMITHING_TEMPLATE.get(),
                ItemInit.GHOST_WARRIOR_UPGRADE_SMITHING_TEMPLATE.get(),
                ItemInit.SOUL_SUMMON_NECKLACE.get(),
                ItemInit.IMMORTAL_DEBRIS.get(),
                ItemInit.GHOST_WARRIOR_HELMET.get(),
                ItemInit.GHOST_WARRIOR_CHESTPLATE.get(),
                ItemInit.GHOST_WARRIOR_LEGGINGS.get(),
                ItemInit.GHOST_WARRIOR_BOOTS.get()
        );

        // 手持平铺武器
        itemModels.generateFlatItem(ItemInit.IMMORTAL_BONE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ItemInit.IMMORTAL_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ItemInit.IMMORTAL_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);

        // 3D 自定义特殊渲染武器与手持切换模型
        itemModels.itemModelOutput.accept(
                ItemInit.BUSTER_GAUNTLET.get(),
                ItemModelUtils.specialModel(
                        ModelLocationUtils.getModelLocation(ItemInit.BUSTER_GAUNTLET.get()),
                        new ModItemStackRender.BusterGauntletSpecialRenderer.Unbaked()
                )
        );
        registerFlatAndSpecialInHand(itemModels, ItemInit.GUARDIAN_AXE.get(), new ModItemStackRender.GuardianAxeSpecialRenderer.Unbaked());
        registerFlatAndSpecialInHand(itemModels, ItemInit.THE_NETHERWORLD_KATANA.get(), new ModItemStackRender.NetherworldKatanaSpecialRenderer.Unbaked());

        ItemModel.Unbaked staffFlat = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ItemInit.IMMORTAL_STAFF.get()));
        ItemModel.Unbaked staffInHand = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ItemInit.IMMORTAL_STAFF.get(), "_in_hand"));
        itemModels.itemModelOutput.accept(ItemInit.IMMORTAL_STAFF.get(), ItemModelGenerators.createFlatModelDispatch(staffFlat, staffInHand));
    }

    private static void registerFlatItems(ItemModelGenerators itemModels, Item... items) {
        for (Item item : items) {
            itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
    }

    private static void registerFlatAndSpecialInHand(ItemModelGenerators itemModels, Item item, net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<?> special) {
        ItemModel.Unbaked flatModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item));
        ItemModel.Unbaked inHandModel = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(item, "_in_hand"), special);
        itemModels.itemModelOutput.accept(item, ItemModelGenerators.createFlatModelDispatch(flatModel, inHandModel));
    }

    private static void createVariantCubeBottomTop(BlockModelGenerators blockModels, Block top, @Nullable Block other, BooleanProperty property, String trueSuffix, String falseSuffix) {
        Identifier onModel = createTrapCubeModel(blockModels, trueSuffix, top, other);
        Identifier offModel = createTrapCubeModel(blockModels, falseSuffix, top, other);
        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(top)
                        .with(BlockModelGenerators.createBooleanModelDispatch(property, BlockModelGenerators.plainVariant(onModel), BlockModelGenerators.plainVariant(offModel)))
        );
        blockModels.registerSimpleItemModel(top, offModel);
    }

    private static Identifier createTrapCubeModel(BlockModelGenerators blockModels, String suffix, Block top, @Nullable Block other) {
        boolean selfRef = other == null;
        Block base = selfRef ? top : other;
        Material sideTex = selfRef ? TextureMapping.getBlockTexture(base, "_side") : TextureMapping.getBlockTexture(base);
        Material bottomTex = selfRef ? TextureMapping.getBlockTexture(base, "_bottom") : TextureMapping.getBlockTexture(base);
        Material topTex = TextureMapping.getBlockTexture(top, selfRef ? "_top" + suffix : suffix);
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.SIDE, sideTex)
                .put(TextureSlot.BOTTOM, bottomTex)
                .put(TextureSlot.TOP, topTex);
        return ModelTemplates.CUBE_BOTTOM_TOP.createWithSuffix(top, suffix, mapping, blockModels.modelOutput);
    }

    private static void createGalacticAlphabetBlock(BlockModelGenerators blockModels, BlockGalacticAlphabet block) {
        EnumSet<SGACharacter> supportedChars = block.getCharacters();
        SGACharacter defaultChar = supportedChars.iterator().next();
        Map<SGACharacter, Identifier> modelCache = new HashMap<>();
        for (SGACharacter character : supportedChars) {
            String suffix = "_" + character;
            Material texture = TextureMapping.getBlockTexture(block, suffix);
            Identifier modelId = ModelTemplates.CUBE_ALL.createWithSuffix(block, suffix, new TextureMapping().put(TextureSlot.ALL, texture), blockModels.modelOutput);
            modelCache.put(character, modelId);
        }
        Identifier defaultModelId = modelCache.get(defaultChar);
        PropertyDispatch.C1<MultiVariant, SGACharacter> charDispatch = PropertyDispatch.initial(BlockGalacticAlphabet.CHARACTER);
        for (SGACharacter character : SGACharacter.values()) {
            Identifier modelId = supportedChars.contains(character) ? modelCache.get(character) : defaultModelId;
            charDispatch.select(character, BlockModelGenerators.plainVariant(modelId));
        }
        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block)
                        .with(charDispatch)
                        .with(PropertyDispatch.modify(BlockGalacticAlphabet.FACING)
                                .select(Direction.NORTH, BlockModelGenerators.NOP)
                                .select(Direction.EAST, BlockModelGenerators.Y_ROT_90)
                                .select(Direction.SOUTH, BlockModelGenerators.Y_ROT_180)
                                .select(Direction.WEST, BlockModelGenerators.Y_ROT_270))
        );
        blockModels.registerSimpleItemModel(block, defaultModelId);
    }
}
