package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.item.*;
import com.eeeab.eeeabsmobs.server.item.eye.ItemBloodyAltarEye;
import com.eeeab.eeeabsmobs.server.item.eye.ItemCoreforgeRuinsEye;
import com.eeeab.eeeabsmobs.server.item.eye.ItemGulingEye;
import com.eeeab.eeeabsmobs.server.item.util.ModSmithingTemplate;
import com.eeeab.eeeabsmobs.server.item.util.ModToolsTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;

public class ItemInit {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, EEEABMobs.MOD_ID);

    // 刷怪蛋（颜色定义已迁移至 assets/eeeabsmobs/items/*_egg.json 的 tints 字段）
    public static final DeferredHolder<Item, Item> RELIC_OBSERVER_EGG = registerEgg("relic_observer_egg", EntityInit.RELIC_OBSERVER, rgb2dec(35, 35, 35), rgb2dec(113, 113, 113));
    public static final DeferredHolder<Item, Item> RELIC_RIPPER_EGG = registerEgg("relic_ripper_egg", EntityInit.RELIC_RIPPER, rgb2dec(126, 126, 126), rgb2dec(59, 59, 59));
    public static final DeferredHolder<Item, Item> RELIC_EARTHSHAKER_EGG = registerEgg("relic_earthshaker_egg", EntityInit.RELIC_EARTHSHAKER, rgb2dec(35, 35, 35), rgb2dec(43, 101, 131));
    public static final DeferredHolder<Item, Item> RELIC_ANNIHILATOR_EGG = registerEgg("relic_annihilator_egg", EntityInit.RELIC_ANNIHILATOR, rgb2dec(48, 48, 48), rgb2dec(59, 132, 167));
    public static final DeferredHolder<Item, Item> REALM_WARDEN_EGG = registerEgg("realm_warden_egg", EntityInit.REALM_WARDEN, rgb2dec(48, 48, 48), rgb2dec(162, 162, 162));
    public static final DeferredHolder<Item, Item> NAMELESS_GUARDIAN_EGG = registerEgg("nameless_guardian_egg", EntityInit.NAMELESS_GUARDIAN, rgb2dec(15, 15, 15), rgb2dec(100, 100, 105));
    public static final DeferredHolder<Item, Item> GULING_SENTINEL_EGG = registerEgg("guling_sentinel_egg", EntityInit.GULING_SENTINEL, rgb2dec(25, 25, 25), rgb2dec(110, 130, 160));
    public static final DeferredHolder<Item, Item> GULING_SENTINEL_HEAVY_EGG = registerEgg("guling_sentinel_heavy_egg", EntityInit.GULING_SENTINEL_HEAVY, rgb2dec(15, 15, 15), rgb2dec(100, 120, 150));

    public static final DeferredHolder<Item, Item> CORPSE_EGG = registerEgg("corpse_egg", EntityInit.CORPSE, rgb2dec(28, 47, 49), rgb2dec(72, 135, 115));
    public static final DeferredHolder<Item, Item> CORPSE_VILLAGER_EGG = registerEgg("corpse_villager_egg", EntityInit.CORPSE_VILLAGER, rgb2dec(28, 47, 49), rgb2dec(72, 129, 125));
    public static final DeferredHolder<Item, Item> CORPSE_WARLOCK_EGG = registerEgg("corpse_warlock_egg", EntityInit.CORPSE_WARLOCK, rgb2dec(49, 47, 50), rgb2dec(222, 16, 16));
    public static final DeferredHolder<Item, Item> TESTER_EGG = registerEgg("tester_egg", EntityInit.TESTER, rgb2dec(70, 145, 190), rgb2dec(95, 195, 255));

    public static final DeferredHolder<Item, Item> IMMORTAL_SKELETON_EGG = registerEgg("immortal_skeleton_egg", EntityInit.IMMORTAL_SKELETON, rgb2dec(147, 147, 143), rgb2dec(83, 83, 77));
    public static final DeferredHolder<Item, Item> IMMORTAL_ARCHER_EGG = registerEgg("immortal_archer_egg", EntityInit.IMMORTAL_ARCHER, rgb2dec(62, 53, 43), rgb2dec(131, 136, 135));
    public static final DeferredHolder<Item, Item> IMMORTAL_KNIGHT_EGG = registerEgg("immortal_knight_egg", EntityInit.IMMORTAL_KNIGHT, rgb2dec(30, 41, 47), rgb2dec(151, 155, 154));
    public static final DeferredHolder<Item, Item> IMMORTAL_MAGE_EGG = registerEgg("immortal_mage_egg", EntityInit.IMMORTAL_MAGE, rgb2dec(97, 108, 116), rgb2dec(46, 54, 59));
    public static final DeferredHolder<Item, Item> IMMORTAL_WARRIOR_EGG = registerEgg("immortal_warrior_egg", EntityInit.IMMORTAL_WARRIOR, rgb2dec(75, 81, 84), rgb2dec(151, 155, 154));
    public static final DeferredHolder<Item, Item> IMMORTAL_SHAMAN_EGG = registerEgg("immortal_shaman_egg", EntityInit.IMMORTAL_SHAMAN, rgb2dec(117, 143, 146), rgb2dec(56, 67, 69));
    public static final DeferredHolder<Item, Item> IMMORTAL_GOLEM_EGG = registerEgg("immortal_golem_egg", EntityInit.MAGIC_GOLEM, rgb2dec(150, 163, 143), rgb2dec(90, 97, 84));
    public static final DeferredHolder<Item, Item> IMMORTAL_EXECUTIONER_EGG = registerEgg("immortal_executioner_egg", EntityInit.IMMORTAL_EXECUTIONER, rgb2dec(32, 35, 36), rgb2dec(131, 151, 161));
    public static final DeferredHolder<Item, Item> IMMORTAL_BOSS_EGG = registerEgg("immortal_boss_egg", EntityInit.IMMORTAL_BOSS, rgb2dec(16, 37, 51), rgb2dec(116, 175, 216));

    // 物品
    public static final DeferredHolder<Item, Item> LOGO_ITEM = registerItem("logo_item", ItemLogo::new);
    public static final DeferredHolder<Item, Item> REMOVE_MOB = registerItem("remove_mob", ItemRemoveMob::new);
    public static final DeferredHolder<Item, Item> ANIMATION_CONTROLLER = registerItem("animation_controller", ItemAnimationController::new);
    public static final DeferredHolder<Item, Item> BLOODY_ALTAR_EYE = registerItem("bloody_altar_eye", ItemBloodyAltarEye::new);
    public static final DeferredHolder<Item, Item> HEART_OF_PAGAN = registerItem("heart_of_pagan", props -> new ItemHeartOfPagan(props.stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredHolder<Item, Item> SOUL_SUMMON_NECKLACE = registerItem("soul_summon_necklace", props -> new ItemSoulSummonNecklace(props.stacksTo(1).rarity(Rarity.RARE).fireResistant()));
    public static final DeferredHolder<Item, Item> COREFORGE_RUINS_EYE = registerItem("coreforge_ruins_eye", ItemCoreforgeRuinsEye::new);
    public static final DeferredHolder<Item, Item> GULING_EYE = registerItem("guling_eye", ItemGulingEye::new);
    public static final DeferredHolder<Item, Item> ANCIENT_DRIVE_CRYSTAL = registerItem("ancient_drive_crystal", props -> new Item(props.rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredHolder<Item, Item> BOUNDARY_BRICK = registerItem("boundary_brick", Item::new);
    public static final DeferredHolder<Item, Item> CHAIN_GEAR = registerItem("chain_gear", props -> new ItemSlidingDoorKey(props.rarity(Rarity.EPIC).fireResistant(), 1));
    public static final DeferredHolder<Item, Item> GUARDIAN_CUBE = registerItem("guardian_cube", props -> new ItemSlidingDoorKey(props.rarity(Rarity.EPIC).fireResistant(), 2));
    public static final DeferredHolder<Item, Item> GUARDIAN_CORE = registerItem("guardian_core", ItemGuardianCore::new);
    public static final DeferredHolder<Item, ItemBusterGauntlet> BUSTER_GAUNTLET = registerItem("buster_gauntlet", props -> new ItemBusterGauntlet(ModToolsTier.RELICRON_TIER, props.rarity(Rarity.RARE).fireResistant()));
    public static final DeferredHolder<Item, ItemChainsword> CHAINSWORD = registerItem("chainsword", props -> new ItemChainsword(ModToolsTier.RELICRON_TIER, props.rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, ItemSkyfallHammer> SKYFALL_HAMMER = registerItem("skyfall_hammer", props -> new ItemSkyfallHammer(ModToolsTier.RELICRON_TIER, props.rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, ItemDoomboltAxe> DOOMBOLT_AXE = registerItem("doombolt_battleaxe", props -> new ItemDoomboltAxe(ModToolsTier.RELICRON_TIER, props.rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, ItemGuardianAxe> GUARDIAN_AXE = registerItem("guardian_axe", props -> new ItemGuardianAxe(ModToolsTier.RELICRON_TIER, props.rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, Item> RELICRON_UPGRADE_SMITHING_TEMPLATE = registerItem("relicron_upgrade_smithing_template", ModSmithingTemplate::createRelicronUpgradeTemplate);
    public static final DeferredHolder<Item, Item> IMMORTAL_BONE = registerItem("immortal_bone", Item::new);
    public static final DeferredHolder<Item, Item> IMMORTAL_STAFF = registerItem("immortal_staff", ItemImmortalStaff::new);
    public static final DeferredHolder<Item, Item> IMMORTAL_DEBRIS = registerItem("immortal_debris", Item::new);
    public static final DeferredHolder<Item, Item> IMMORTAL_INGOT = registerItem("immortal_ingot", Item::new);
    public static final DeferredHolder<Item, Item> GHOST_STEEL_INGOT = registerItem("ghost_steel_ingot", props -> new Item(props.rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, Item> GHOST_WARRIOR_HELMET = registerItem("ghost_warrior_helmet", props -> new ItemGhostWarriorArmor(ArmorType.HELMET, props));
    public static final DeferredHolder<Item, Item> GHOST_WARRIOR_CHESTPLATE = registerItem("ghost_warrior_chestplate", props -> new ItemGhostWarriorArmor(ArmorType.CHESTPLATE, props));
    public static final DeferredHolder<Item, Item> GHOST_WARRIOR_BOOTS = registerItem("ghost_warrior_boots", props -> new ItemGhostWarriorArmor(ArmorType.BOOTS, props));
    public static final DeferredHolder<Item, Item> GHOST_WARRIOR_LEGGINGS = registerItem("ghost_warrior_leggings", props -> new ItemGhostWarriorArmor(ArmorType.LEGGINGS, props));
    public static final DeferredHolder<Item, Item> GHOST_WARRIOR_UPGRADE_SMITHING_TEMPLATE = registerItem("ghost_warrior_upgrade_smithing_template", ModSmithingTemplate::createGhostWarriorUpgradeTemplate);
    public static final DeferredHolder<Item, Item> IMMORTAL_AXE = registerItem("immortal_axe", props -> new Item(props.axe(ModToolsTier.IMMORTAL_TIER, 6.0F, -3.1F)));
    public static final DeferredHolder<Item, Item> IMMORTAL_SWORD = registerItem("immortal_sword", props -> new ItemImmortalSword(ModToolsTier.IMMORTAL_TIER, 4.0F, -2.4F, props));
    public static final DeferredHolder<Item, ItemNetherworldKatana> THE_NETHERWORLD_KATANA = registerItem("netherworld_katana", props -> new ItemNetherworldKatana(ModToolsTier.GHOST_STEEL_TIER, props.rarity(Rarity.EPIC).fireResistant()));

    // 唱片（数据驱动 jukebox_song）
    public static final DeferredHolder<Item, Item> GUARDIANS_MUSIC_DISC = registerItem("nameless_guardian_theme_music_disc", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).fireResistant().jukeboxPlayable(ModJukeboxSongs.NAMELESS_GUARDIAN_THEME)));
    public static final DeferredHolder<Item, Item> THE_ONLY_EDICT_MUSIC_DISC = registerItem("realm_warden_theme_music_disc", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).fireResistant().jukeboxPlayable(ModJukeboxSongs.REALM_WARDEN_THEME)));
    public static final DeferredHolder<Item, Item> THE_ARMY_OF_MINOTAUR_MUSIC_DISC = registerItem("the_immortal_theme_music_disc", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).fireResistant().jukeboxPlayable(ModJukeboxSongs.THE_IMMORTAL_THEME)));

    private static <T extends Item> DeferredHolder<Item, T> registerItem(String name, Function<Item.Properties, T> factory) {
        return ITEMS.register(name, id -> factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
    }

    public static DeferredHolder<Item, Item> registerEgg(String name, Supplier<? extends EntityType<? extends Mob>> eggObject, int backgroundColor, int highlightColor) {
        return ITEMS.register(name, id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(eggObject.get())));
    }

    public static ItemStack findBlockItemToStack(Supplier<? extends Block> block) {
        return block.get().asItem().getDefaultInstance();
    }

    private static int rgb2dec(int r, int g, int b) {
        return (r << 16) | (g << 8) | b;
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    public static void initializeAttributes() {
        BUSTER_GAUNTLET.get().refreshAttributesFromConfig();
        CHAINSWORD.get().refreshAttributesFromConfig();
        DOOMBOLT_AXE.get().refreshAttributesFromConfig();
        GUARDIAN_AXE.get().refreshAttributesFromConfig();
    }
}
