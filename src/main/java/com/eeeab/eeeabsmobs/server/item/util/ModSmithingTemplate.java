package com.eeeab.eeeabsmobs.server.item.util;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;

public class ModSmithingTemplate {
    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;
    private static final Identifier EMPTY_SLOT_INGOT = Identifier.withDefaultNamespace("container/slot/ingot");
    private static final Identifier EMPTY_SLOT_DIAMOND = Identifier.withDefaultNamespace("container/slot/diamond");
    private static final Identifier EMPTY_SLOT_HELMET = Identifier.withDefaultNamespace("container/slot/helmet");
    private static final Identifier EMPTY_SLOT_CHESTPLATE = Identifier.withDefaultNamespace("container/slot/chestplate");
    private static final Identifier EMPTY_SLOT_LEGGINGS = Identifier.withDefaultNamespace("container/slot/leggings");
    private static final Identifier EMPTY_SLOT_BOOTS = Identifier.withDefaultNamespace("container/slot/boots");
    private static final Identifier EMPTY_SLOT_AXE = Identifier.withDefaultNamespace("container/slot/axe");
    private static final Identifier EMPTY_SLOT_SWORD = Identifier.withDefaultNamespace("container/slot/sword");
    private static final Component NETHERITE_UPGRADE_APPLIES_TO = Component.translatable(Util.makeDescriptionId("item", Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "smithing_template.netherite_upgrade.applies_to"))).withStyle(DESCRIPTION_FORMAT);

    private static final Component RELICRON_UPGRADE_INGREDIENTS = Component.translatable(Util.makeDescriptionId("item", Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "smithing_template.relicron.ingredients"))).withStyle(DESCRIPTION_FORMAT);
    private static final Component RELICRON_UPGRADE_BASE_SLOT_DESCRIPTION = Component.translatable(Util.makeDescriptionId("item", Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "smithing_template.relicron.base_slot_description")));
    private static final Component RELICRON_UPGRADE_ADDITIONS_SLOT_DESCRIPTION = Component.translatable(Util.makeDescriptionId("item", Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "smithing_template.relicron.additions_slot_description")));

    private static final Component GHOST_WARRIOR_UPGRADE_INGREDIENTS = Component.translatable(Util.makeDescriptionId("item", Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "smithing_template.ghost_warrior.ingredients"))).withStyle(DESCRIPTION_FORMAT);
    private static final Component GHOST_WARRIOR_UPGRADE_BASE_SLOT_DESCRIPTION = Component.translatable(Util.makeDescriptionId("item", Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "smithing_template.ghost_warrior.base_slot_description")));
    private static final Component GHOST_WARRIOR_UPGRADE_ADDITIONS_SLOT_DESCRIPTION = Component.translatable(Util.makeDescriptionId("item", Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "smithing_template.ghost_warrior.additions_slot_description")));

    public static SmithingTemplateItem createRelicronUpgradeTemplate(Item.Properties properties) {
        return new SmithingTemplateItem(NETHERITE_UPGRADE_APPLIES_TO, RELICRON_UPGRADE_INGREDIENTS,
                RELICRON_UPGRADE_BASE_SLOT_DESCRIPTION, RELICRON_UPGRADE_ADDITIONS_SLOT_DESCRIPTION,
                List.of(EMPTY_SLOT_AXE, EMPTY_SLOT_SWORD), List.of(EMPTY_SLOT_DIAMOND), properties);
    }

    public static SmithingTemplateItem createGhostWarriorUpgradeTemplate(Item.Properties properties) {
        return new SmithingTemplateItem(NETHERITE_UPGRADE_APPLIES_TO, GHOST_WARRIOR_UPGRADE_INGREDIENTS,
                GHOST_WARRIOR_UPGRADE_BASE_SLOT_DESCRIPTION, GHOST_WARRIOR_UPGRADE_ADDITIONS_SLOT_DESCRIPTION,
                List.of(EMPTY_SLOT_HELMET, EMPTY_SLOT_CHESTPLATE, EMPTY_SLOT_LEGGINGS, EMPTY_SLOT_BOOTS), List.of(EMPTY_SLOT_INGOT), properties);
    }
}
