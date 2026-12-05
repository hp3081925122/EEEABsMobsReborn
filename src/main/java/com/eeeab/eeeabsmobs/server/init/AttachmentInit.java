package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.capability.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * NeoForge 实体数据附件注册（替代旧版 Forge Entity Capability）
 */
public class AttachmentInit {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EEEABMobs.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<StunCapability.StunCapabilityImp>> STUN =
            ATTACHMENTS.register("stun_processor_cap", () -> AttachmentType.serializable(StunCapability.StunCapabilityImp::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FrenzyCapability.FrenzyCapabilityImpl>> FRENZY =
            ATTACHMENTS.register("frenzy_cap", () -> AttachmentType.serializable(FrenzyCapability.FrenzyCapabilityImpl::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ElectricityCapability.IElectricityCapabilityImpl>> ELECTRICITY =
            ATTACHMENTS.register("electricity_cap", () -> AttachmentType.serializable(ElectricityCapability.IElectricityCapabilityImpl::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AbilityCapability.AbilityCapabilityImp>> ABILITY =
            ATTACHMENTS.register("ability_processor_cap", () -> AttachmentType.serializable(AbilityCapability.AbilityCapabilityImp::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ThreatMemoryCapability.IThreatMemoryCapabilityImpl>> THREAT_MEMORY =
            ATTACHMENTS.register("threat_memory_cap", () -> AttachmentType.builder(ThreatMemoryCapability.IThreatMemoryCapabilityImpl::new).build());

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }
}
