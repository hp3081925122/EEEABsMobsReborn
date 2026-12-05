package com.eeeab.eeeabsmobs.server.world.datagen.loot;

import com.eeeab.eeeabsmobs.server.init.EntityInit;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.stream.Stream;

public class ModEntityLootTables extends EntityLootSubProvider {
    public ModEntityLootTables(LootTableSubProvider.Context context) {
        super(FeatureFlags.REGISTRY.allFlags(), context);
    }

    @Override
    public void generate() {
        add(EntityInit.RELIC_OBSERVER.get(), LootTable.lootTable().withPool(getBoundaryBrickLootTable(0, 1, 0.75F)));
        add(EntityInit.RELIC_RIPPER.get(), LootTable.lootTable().withPool(getBoundaryBrickLootTable(0, 1, 1)));
        UniformContainerBase.Builder<?> ancientDriveCrystalBuilder = LootItem.lootTableItem(ItemInit.ANCIENT_DRIVE_CRYSTAL.get());
        add(EntityInit.RELIC_EARTHSHAKER.get(), LootTable.lootTable().withPool(getBoundaryBrickLootTable(1, 2, 1))
                .withPool(LootPool.lootPool().add(ancientDriveCrystalBuilder
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))
                )));
        add(EntityInit.RELIC_ANNIHILATOR.get(), LootTable.lootTable().withPool(getBoundaryBrickLootTable(1, 3, 1))
                .withPool(LootPool.lootPool().add(ancientDriveCrystalBuilder
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0.0F, 0.5F)))
                ))
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ItemInit.CHAIN_GEAR.get())
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))
                )).withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(ItemInit.RELICRON_UPGRADE_SMITHING_TEMPLATE.get()))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.enchantments, 0.025F, 0.01F))
                )
        );
        add(EntityInit.REALM_WARDEN.get(), LootTable.lootTable().withPool(getBoundaryBrickLootTable(2, 3, 1))
                .withPool(LootPool.lootPool().add(ancientDriveCrystalBuilder
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(2)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0.0F, 1.0F)))
                ))
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ItemInit.GUARDIAN_CUBE.get())
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))
                ))
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ItemInit.THE_ONLY_EDICT_MUSIC_DISC.get())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.enchantments, 0.5F, 0.1F))
                )).withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemInit.RELICRON_UPGRADE_SMITHING_TEMPLATE.get()))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.enchantments, 0.025F, 0.01F))
                )
        );
        // 古陵哨兵掉落深板岩砖或裂纹深板岩砖
        add(EntityInit.GULING_SENTINEL.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(Items.DEEPSLATE_BRICKS))
                        .add(LootItem.lootTableItem(Items.CRACKED_DEEPSLATE_BRICKS))
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))
                )
        );
        // 重型古陵哨兵掉落深板岩砖与裂纹深板岩砖（古代驱动核心在 dropCustomDeathLoot 必掉）
        add(EntityInit.GULING_SENTINEL_HEAVY.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(Items.CRACKED_DEEPSLATE_BRICKS))
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 5)))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(Items.DEEPSLATE_BRICKS))
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 5)))
                )
        );
        // 无名守卫者被玩家击杀时 50% 概率掉落主题音乐唱片（守卫者巨斧与核心在 dropCustomDeathLoot 掉落）
        add(EntityInit.NAMELESS_GUARDIAN.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(ItemInit.GUARDIANS_MUSIC_DISC.get())
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))
                                .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                .when(LootItemRandomChanceCondition.randomChance(0.5F))
                        )
                )
        );
    }

    public LootPool.Builder getBoundaryBrickLootTable(int minCount, int maxCount, float maxEnchantMultiplier) {
        return LootPool.lootPool()
                .add(LootItem.lootTableItem(ItemInit.BOUNDARY_BRICK.get())
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(minCount, maxCount)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0.0F, maxEnchantMultiplier)))
                );
    }

    @Override
    protected Stream<EntityType<?>> getKnownEntityTypes() {
        return Stream.of(
                EntityInit.RELIC_OBSERVER.get(),
                EntityInit.RELIC_RIPPER.get(),
                EntityInit.RELIC_EARTHSHAKER.get(),
                EntityInit.RELIC_ANNIHILATOR.get(),
                EntityInit.REALM_WARDEN.get(),
                EntityInit.GULING_SENTINEL.get(),
                EntityInit.GULING_SENTINEL_HEAVY.get(),
                EntityInit.NAMELESS_GUARDIAN.get()
        );
    }
}
