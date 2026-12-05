package com.eeeab.eeeabsmobs.server.world.datagen;

import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    protected ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            super(packOutput, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "EEEABsMobs Recipes";
        }
    }

    @Override
    protected void buildRecipes() {
        upgradeSmithingTemplate(ItemInit.ANCIENT_DRIVE_CRYSTAL.get(), ItemInit.BOUNDARY_BRICK.get(), ItemInit.RELICRON_UPGRADE_SMITHING_TEMPLATE.get());
        upgradeSmithingTemplate(Items.DIAMOND, ItemInit.IMMORTAL_INGOT.get(), ItemInit.GHOST_WARRIOR_UPGRADE_SMITHING_TEMPLATE.get());
        ghostWarriorSmithing(Items.NETHERITE_CHESTPLATE, RecipeCategory.COMBAT, ItemInit.GHOST_WARRIOR_CHESTPLATE.get());
        ghostWarriorSmithing(Items.NETHERITE_LEGGINGS, RecipeCategory.COMBAT, ItemInit.GHOST_WARRIOR_LEGGINGS.get());
        ghostWarriorSmithing(Items.NETHERITE_HELMET, RecipeCategory.COMBAT, ItemInit.GHOST_WARRIOR_HELMET.get());
        ghostWarriorSmithing(Items.NETHERITE_BOOTS, RecipeCategory.COMBAT, ItemInit.GHOST_WARRIOR_BOOTS.get());
        commonSmithing(ItemInit.RELICRON_UPGRADE_SMITHING_TEMPLATE.get(), ItemInit.CHAIN_GEAR.get(), Items.NETHERITE_SWORD, RecipeCategory.COMBAT, ItemInit.CHAINSWORD.get());
        commonSmithing(ItemInit.RELICRON_UPGRADE_SMITHING_TEMPLATE.get(), ItemInit.GUARDIAN_CUBE.get(), Items.NETHERITE_AXE, RecipeCategory.COMBAT, ItemInit.DOOMBOLT_AXE.get());

        shaped(RecipeCategory.BUILDING_BLOCKS, BlockInit.IRON_GRATE.get(), 1)
                .define('#', Blocks.IRON_BARS).pattern("###").pattern("###")
                .unlockedBy(getHasName(BlockInit.IRON_GRATE.get()), has(BlockInit.IRON_GRATE.get())).save(this.output);

        shaped(RecipeCategory.BUILDING_BLOCKS, BlockInit.BOUNDARY_LAMP.get(), 1)
                .define('I', Items.IRON_NUGGET).define('S', Blocks.SEA_LANTERN).define('B', ItemInit.BOUNDARY_BRICK.get())
                .pattern("IBI")
                .pattern("BSB")
                .pattern("IBI")
                .unlockedBy(getHasName(ItemInit.BOUNDARY_BRICK.get()), has(ItemInit.BOUNDARY_BRICK.get())).save(this.output);

        shaped(RecipeCategory.COMBAT, ItemInit.BUSTER_GAUNTLET.get(), 1)
                .define('A', ItemInit.ANCIENT_DRIVE_CRYSTAL.get()).define('B', ItemInit.BOUNDARY_BRICK.get())
                .define('D', Items.DISPENSER).define('I', Items.IRON_SWORD)
                .pattern(" BA")
                .pattern("BDB")
                .pattern("IB ")
                .unlockedBy(getHasName(ItemInit.ANCIENT_DRIVE_CRYSTAL.get()), has(ItemInit.ANCIENT_DRIVE_CRYSTAL.get())).save(this.output);

        shaped(RecipeCategory.COMBAT, ItemInit.CHAINSWORD.get(), 1)
                .define('A', ItemInit.ANCIENT_DRIVE_CRYSTAL.get()).define('B', ItemInit.BOUNDARY_BRICK.get()).define('C', Items.IRON_CHAIN)
                .define('G', ItemInit.CHAIN_GEAR.get()).define('N', Items.NETHERITE_SWORD)
                .pattern(" BA")
                .pattern("BGC")
                .pattern("NC ")
                .unlockedBy(getHasName(ItemInit.CHAIN_GEAR.get()), has(ItemInit.CHAIN_GEAR.get())).save(this.output);

        shaped(RecipeCategory.COMBAT, ItemInit.DOOMBOLT_AXE.get(), 1)
                .define('A', ItemInit.ANCIENT_DRIVE_CRYSTAL.get()).define('B', ItemInit.BOUNDARY_BRICK.get())
                .define('G', ItemInit.GUARDIAN_CUBE.get()).define('N', Items.NETHERITE_AXE)
                .pattern(" BA")
                .pattern("BGB")
                .pattern("NB ")
                .unlockedBy(getHasName(ItemInit.GUARDIAN_CUBE.get()), has(ItemInit.GUARDIAN_CUBE.get())).save(this.output);

        //古界岩→磨制粗界岩衍生
        oneByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_STONE_PILLAR.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get(), 2);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get(), ItemInit.BOUNDARY_BRICK.get(), 2, "from_boundary_brick");
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get(), BlockInit.ANCIENT_BOUNDARY_STONE.get(), 4, "from_ancient_boundary_stone");
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get(), BlockInit.ANCIENT_BOUNDARY_STONE.get());
        stairBuilder(BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_STAIRS.get(), Ingredient.of(BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get())).unlockedBy(getHasName(BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get()), has(BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get())).save(this.output);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_STAIRS.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get());
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_STONE_PILLAR.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get());
        slab(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_SLAB.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get());
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_SLAB.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get(), 2);
        oneByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BlockInit.CHISELED_ROUGH_BOUNDARY_BRICKS.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE_SLAB.get(), 1);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.CHISELED_ROUGH_BOUNDARY_BRICKS.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get());

        //磨制粗界岩→磨制粗界岩砖衍生
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_BRICKS.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get(), 4);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_BRICKS.get(), BlockInit.POLISHED_ROUGH_BOUNDARY_STONE.get());
        stairBuilder(BlockInit.ROUGH_BOUNDARY_BRICK_STAIRS.get(), Ingredient.of(BlockInit.ROUGH_BOUNDARY_BRICKS.get())).unlockedBy(getHasName(BlockInit.ROUGH_BOUNDARY_BRICKS.get()), has(BlockInit.ROUGH_BOUNDARY_BRICKS.get())).save(this.output);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_BRICK_STAIRS.get(), BlockInit.ROUGH_BOUNDARY_BRICKS.get());
        slab(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_BRICK_SLAB.get(), BlockInit.ROUGH_BOUNDARY_BRICKS.get());
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_BRICK_SLAB.get(), BlockInit.ROUGH_BOUNDARY_BRICKS.get(), 2);
        wall(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_BRICK_WALL.get(), BlockInit.ROUGH_BOUNDARY_BRICKS.get());
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.ROUGH_BOUNDARY_BRICK_WALL.get(), BlockInit.ROUGH_BOUNDARY_BRICKS.get());
        oreSmelting(ImmutableList.of(BlockInit.ROUGH_BOUNDARY_BRICKS.get()), RecipeCategory.MISC, CookingBookCategory.BLOCKS, BlockInit.CRACKED_ROUGH_BOUNDARY_BRICKS.get(), 0.1F, 200, "rough_boundary_bricks");

        //古界岩→磨制界岩衍生
        oreSmelting(ImmutableList.of(BlockInit.ANCIENT_BOUNDARY_STONE.get()), RecipeCategory.MISC, CookingBookCategory.MISC, ItemInit.BOUNDARY_BRICK.get(), 0.1F, 200, "ancient_boundary_stone");
        shaped(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_STONE.get(), 2).define('Q', Items.QUARTZ).define('B', ItemInit.BOUNDARY_BRICK.get()).pattern("BQ").pattern("QB").unlockedBy("has_boundary_brick", has(ItemInit.BOUNDARY_BRICK.get())).save(this.output);
        stairBuilder(BlockInit.POLISHED_BOUNDARY_STONE_STAIRS.get(), Ingredient.of(BlockInit.POLISHED_BOUNDARY_STONE.get())).unlockedBy(getHasName(BlockInit.POLISHED_BOUNDARY_STONE.get()), has(BlockInit.POLISHED_BOUNDARY_STONE.get())).save(this.output);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_STONE_STAIRS.get(), BlockInit.POLISHED_BOUNDARY_STONE.get());
        slab(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_STONE_SLAB.get(), BlockInit.POLISHED_BOUNDARY_STONE.get());
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_STONE_SLAB.get(), BlockInit.POLISHED_BOUNDARY_STONE.get(), 2);
        oneByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_STONE_PILLAR.get(), BlockInit.POLISHED_BOUNDARY_STONE.get(), 2);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_STONE_PILLAR.get(), BlockInit.POLISHED_BOUNDARY_STONE.get());

        //磨制界岩→磨制界岩砖衍生
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_BRICKS.get(), BlockInit.POLISHED_BOUNDARY_STONE.get(), 4);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_BRICKS.get(), BlockInit.POLISHED_BOUNDARY_STONE.get());
        stairBuilder(BlockInit.POLISHED_BOUNDARY_BRICK_STAIRS.get(), Ingredient.of(BlockInit.POLISHED_BOUNDARY_BRICKS.get())).unlockedBy(getHasName(BlockInit.POLISHED_BOUNDARY_BRICKS.get()), has(BlockInit.POLISHED_BOUNDARY_BRICKS.get())).save(this.output);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_BRICK_STAIRS.get(), BlockInit.POLISHED_BOUNDARY_BRICKS.get());
        slab(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_BRICK_SLAB.get(), BlockInit.POLISHED_BOUNDARY_BRICKS.get());
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_BRICK_SLAB.get(), BlockInit.POLISHED_BOUNDARY_BRICKS.get(), 2);
        wall(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_BRICK_WALL.get(), BlockInit.POLISHED_BOUNDARY_BRICKS.get());
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.POLISHED_BOUNDARY_BRICK_WALL.get(), BlockInit.POLISHED_BOUNDARY_BRICKS.get());
        oneByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BlockInit.CHISELED_POLISHED_BOUNDARY_BRICKS.get(), BlockInit.POLISHED_BOUNDARY_BRICK_SLAB.get(), 1);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BlockInit.CHISELED_POLISHED_BOUNDARY_BRICKS.get(), BlockInit.POLISHED_BOUNDARY_BRICKS.get());
        oreSmelting(ImmutableList.of(BlockInit.POLISHED_BOUNDARY_BRICKS.get()), RecipeCategory.MISC, CookingBookCategory.BLOCKS, BlockInit.CRACKED_POLISHED_BOUNDARY_BRICKS.get(), 0.1F, 200, "polished_boundary_bricks");

        woodFromLogs(BlockInit.BLIGHTED_OAK_WOOD.get().asItem(), BlockInit.BLIGHTED_OAK_LOG.get().asItem());
        woodFromLogs(BlockInit.STRIPPED_BLIGHTED_OAK_WOOD.get().asItem(), BlockInit.STRIPPED_BLIGHTED_OAK_LOG.get().asItem());
    }

    protected void oneByTwoPacker(RecipeCategory category, ItemLike result, ItemLike material, int count) {
        shaped(category, result, count)
                .define('#', material)
                .pattern("#")
                .pattern("#")
                .unlockedBy(getHasName(material), has(material)).save(this.output);
    }

    protected void twoByTwoPacker(RecipeCategory category, ItemLike result, ItemLike material, int count, String recipeIdSuffix) {
        shaped(category, result, count)
                .define('#', material)
                .pattern("##")
                .pattern("##")
                .unlockedBy(getHasName(material), has(material))
                .save(this.output, getItemName(result) + "_" + recipeIdSuffix);
    }

    protected void twoByTwoPacker(RecipeCategory category, ItemLike result, ItemLike material, int count) {
        String suffix = getItemName(material);
        twoByTwoPacker(category, result, material, count, suffix);
    }

    private void upgradeSmithingTemplate(Item base1, Item base2, Item result) {
        shaped(RecipeCategory.MISC, result, 1).define('N', Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE).define('X', base1).define('#', base2)
                .pattern("X#X").pattern("#N#").pattern("X#X").unlockedBy(getHasName(result), has(result)).save(this.output);
    }

    private void ghostWarriorSmithing(Item ingredientItem, RecipeCategory category, Item resultItem) {
        commonSmithing(ItemInit.GHOST_WARRIOR_UPGRADE_SMITHING_TEMPLATE.get(), ItemInit.GHOST_STEEL_INGOT.get(), ingredientItem, category, resultItem);
    }

    private void commonSmithing(Item smithingTemplate, Item ingredients, Item ingredientItem, RecipeCategory category, Item resultItem) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(smithingTemplate), Ingredient.of(ingredientItem), Ingredient.of(ingredients), category, resultItem)
                .unlocks("has_" + getItemName(ingredients), has(ingredients))
                .save(this.output, getItemName(resultItem) + "_smithing");
    }
}
