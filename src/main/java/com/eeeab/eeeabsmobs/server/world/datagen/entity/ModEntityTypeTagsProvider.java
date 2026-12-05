package com.eeeab.eeeabsmobs.server.world.datagen.entity;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.init.EntityInit;
import com.eeeab.eeeabsmobs.server.util.ModTagKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityTypeIds;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider, EEEABMobs.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(EntityTypeTags.UNDEAD)
                .add(EntityInit.CORPSE.getKey())
                .add(EntityInit.CORPSE_VILLAGER.getKey())
                .add(EntityInit.CORPSE_WARLOCK.getKey());
        tag(EntityTypeTags.FALL_DAMAGE_IMMUNE)
                .add(EntityInit.CORPSE_WARLOCK.getKey())
                .add(EntityInit.RELIC_OBSERVER.getKey())
                .add(EntityInit.RELIC_EARTHSHAKER.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.GULING_SENTINEL.getKey())
                .add(EntityInit.GULING_SENTINEL_HEAVY.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .add(EntityInit.IMMORTAL_EXECUTIONER.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
        tag(Tags.EntityTypes.BOSSES)
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
        tag(EntityTypeTags.ARROWS)
                .add(EntityInit.POISON_ARROW.getKey());
        //不朽者不主动进攻实体
        tag(ModTagKey.IMMORTAL_IGNORE_HUNT_TARGETS)
                .add(EntityTypeIds.ENDER_DRAGON)
                .add(EntityTypeIds.ARMOR_STAND)
                .add(EntityTypeIds.WOLF)
                .addTag(ModTagKey.IMMORTAL_ARMY);
        //陷阱白名单
        tag(ModTagKey.TRAP_WHITELIST)
                .add(EntityInit.MAGIC_GOLEM.getKey())
                .add(EntityInit.RELIC_OBSERVER.getKey())
                .add(EntityInit.RELIC_RIPPER.getKey())
                .add(EntityInit.RELIC_EARTHSHAKER.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.GULING_SENTINEL.getKey())
                .add(EntityInit.GULING_SENTINEL_HEAVY.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
        //免疫强制切换目标
        tag(ModTagKey.RESISTS_FORCED_CHANGE_TARGET)
                .addTag(Tags.EntityTypes.BOSSES)
                .add(EntityInit.CORPSE_WARLOCK.getKey())
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
        //不朽军团
        tag(ModTagKey.IMMORTAL_ARMY)
                .add(EntityInit.MAGIC_GOLEM.getKey())
                .add(EntityInit.IMMORTAL_SKELETON.getKey())
                .add(EntityInit.IMMORTAL_KNIGHT.getKey())
                .add(EntityInit.IMMORTAL_SHAMAN.getKey())
                .add(EntityInit.IMMORTAL_EXECUTIONER.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
        tag(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.CORPSE_WARLOCK.getKey())
                .addTag(ModTagKey.IMMORTAL_ARMY)
                .remove(EntityInit.IMMORTAL_EXECUTIONER.getKey());
        //Ice And Fire 免疫蛇发女妖石化
        tag(ModTagKey.BLINDED)
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
        tag(ModTagKey.IMMUNE_TO_GORGON_STONE)
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
        //Alex's Caves 免疫撼地龙咆哮
        tag(ModTagKey.RESISTS_TREMORSAURUS_ROAR)
                .add(EntityInit.CORPSE.getKey())
                .add(EntityInit.CORPSE_VILLAGER.getKey())
                .add(EntityInit.CORPSE_TO_PLAYER.getKey())
                .add(EntityInit.CORPSE_WARLOCK.getKey())
                .add(EntityInit.RELIC_OBSERVER.getKey())
                .add(EntityInit.RELIC_RIPPER.getKey())
                .add(EntityInit.RELIC_EARTHSHAKER.getKey())
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.GULING_SENTINEL.getKey())
                .add(EntityInit.GULING_SENTINEL_HEAVY.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .addTag(ModTagKey.IMMORTAL_ARMY);
        //免疫占有图腾
        tag(ModTagKey.RESISTS_TOTEM_OF_POSSESSION)
                .add(EntityInit.CORPSE_WARLOCK.getKey())
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
        //免疫辐射
        tag(ModTagKey.RESISTS_RADIATION)
                .add(EntityInit.CORPSE_WARLOCK.getKey())
                .add(EntityInit.NAMELESS_GUARDIAN.getKey())
                .add(EntityInit.RELIC_ANNIHILATOR.getKey())
                .add(EntityInit.REALM_WARDEN.getKey())
                .add(EntityInit.IMMORTAL_BOSS.getKey());
    }
}
