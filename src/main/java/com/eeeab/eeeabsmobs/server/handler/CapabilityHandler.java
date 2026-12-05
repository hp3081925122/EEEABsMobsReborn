package com.eeeab.eeeabsmobs.server.handler;

import com.eeeab.eeeabsmobs.server.capability.*;
import com.eeeab.eeeabsmobs.server.entity.mob.IMob;
import com.eeeab.eeeabsmobs.server.init.AttachmentInit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * 自定义能力处理器（基于 NeoForge AttachmentType 实现）
 */
public class CapabilityHandler {
    public static final Supplier<AttachmentType<StunCapability.StunCapabilityImp>> STUN_CAPABILITY = AttachmentInit.STUN;
    public static final Supplier<AttachmentType<FrenzyCapability.FrenzyCapabilityImpl>> FRENZY_CAPABILITY = AttachmentInit.FRENZY;
    public static final Supplier<AttachmentType<ElectricityCapability.IElectricityCapabilityImpl>> ELECTRICITY_CAPABILITY = AttachmentInit.ELECTRICITY;
    public static final Supplier<AttachmentType<AbilityCapability.AbilityCapabilityImp>> ABILITY_CAPABILITY = AttachmentInit.ABILITY;
    public static final Supplier<AttachmentType<ThreatMemoryCapability.IThreatMemoryCapabilityImpl>> THREATMEMORY_CAPABILITY = AttachmentInit.THREAT_MEMORY;

    public static final Supplier<? extends AttachmentType<?>>[] CAPABILITIES = new Supplier[]{
            STUN_CAPABILITY,
            FRENZY_CAPABILITY,
            ELECTRICITY_CAPABILITY,
            ABILITY_CAPABILITY,
            THREATMEMORY_CAPABILITY,
    };

    @Nullable
    public static <T> T getCapability(Entity entity, Supplier<? extends AttachmentType<? extends T>> capability) {
        if (entity == null || !entity.isAlive() || !(entity instanceof LivingEntity)) {
            return null;
        }
        if (java.util.Objects.equals(capability, ABILITY_CAPABILITY) && !(entity instanceof Player)) {
            return null;
        }
        if (java.util.Objects.equals(capability, THREATMEMORY_CAPABILITY) && !(entity instanceof IMob mob && mob.isBossLevel())) {
            return null;
        }
        return entity.getData(capability.get());
    }
}
