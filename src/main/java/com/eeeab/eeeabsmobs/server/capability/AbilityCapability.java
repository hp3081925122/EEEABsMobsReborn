package com.eeeab.eeeabsmobs.server.capability;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.ability.Ability;
import com.eeeab.eeeabsmobs.server.ability.AbilityHandler;
import com.eeeab.eeeabsmobs.server.ability.AbilityType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

import java.util.*;

// 能力处理器
public class AbilityCapability {
    public static Identifier ID = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "ability_processor_cap");

    public interface IAbilityCapability extends ValueIOSerializable {
        void onActive(LivingEntity entity, AbilityType<?, ?> type);

        // 能力初始化数据
        void onInit(LivingEntity entity);

        void tick(LivingEntity entity);

        AbilityType<?, ?>[] getAbilityTypeByEntity(LivingEntity entity);

        Map<AbilityType<?, ?>, Ability<?>> getAbilitiesMap();

        Collection<Ability<?>> getAbilities();

        Ability<?> getAbility();

        void setAbility(Ability<?> ability);

        boolean checkConflicting();
    }

    public static class AbilityCapabilityImp implements IAbilityCapability {
        TreeMap<AbilityType<?, ?>, Ability<?>> abilitiesInstances = new TreeMap<>();
        Ability<?> ability = null;
        Map<String, Tag> nbtMap = new HashMap<>();

        @Override
        public void onInit(LivingEntity entity) {
            for (AbilityType<? extends LivingEntity, ?> abilityType : getAbilityTypeByEntity(entity)) {
                Ability<? extends LivingEntity> instance = abilityType.getInstance(entity);
                abilitiesInstances.put(abilityType, instance);
                // 读取nbt
                if (nbtMap.containsKey(abilityType.getName())) instance.readNBT(nbtMap.get(abilityType.getName()));
            }
        }

        @Override
        public void onActive(LivingEntity entity, AbilityType<?, ?> type) {
            Ability<?> ability = abilitiesInstances.get(type);
            if (ability != null && !ability.isPassive()) {
                ability.start();
            }
        }

        @Override
        public void tick(LivingEntity entity) {
            // 遍历能力
            for (Ability<?> ability : abilitiesInstances.values()) {
                ability.tick();
            }
        }

        // 获取能力
        @Override
        public AbilityType<?, ?>[] getAbilityTypeByEntity(LivingEntity entity) {
            // 获取玩家能力
            if (entity instanceof Player) {
                return AbilityHandler.PLAYER_ABILITY_TYPES;
            }
            return new AbilityType[0];
        }

        @Override
        public Map<AbilityType<?, ?>, Ability<?>> getAbilitiesMap() {
            return abilitiesInstances;
        }

        @Override
        public Collection<Ability<?>> getAbilities() {
            return abilitiesInstances.values();
        }

        @Override
        public Ability<?> getAbility() {
            return ability;
        }

        @Override
        public void setAbility(Ability<?> ability) {
            this.ability = ability;
        }

        @Override
        public boolean checkConflicting() {
            return getAbility() != null;
        }

        @Override
        public void serialize(ValueOutput output) {
            CompoundTag compound = new CompoundTag();
            for (Map.Entry<AbilityType<?, ?>, Ability<?>> abilityNbt : getAbilitiesMap().entrySet()) {
                CompoundTag writeNbt = abilityNbt.getValue().writeNBT();
                if (!writeNbt.isEmpty()) {
                    compound.put(abilityNbt.getKey().getName(), writeNbt);
                }
            }
            if (!compound.isEmpty()) {
                output.store("abilities", CompoundTag.CODEC, compound);
            }
        }

        @Override
        public void deserialize(ValueInput input) {
            input.read("abilities", CompoundTag.CODEC).ifPresent(nbt -> {
                for (String key : nbt.keySet()) {
                    Tag tag = nbt.get(key);
                    if (tag != null) {
                        nbtMap.put(key, tag);
                    }
                }
            });
        }
    }
}
