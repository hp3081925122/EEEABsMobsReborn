package com.eeeab.eeeabsmobs.server;

import com.eeeab.eeeabsmobs.server.entity.EEEABMobEntity;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityImmortalLaser;
import com.eeeab.eeeabsmobs.server.handler.ModConfigHandler;
import com.eeeab.eeeabsmobs.server.init.AttributeInit;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ServerProxy {

    public void initMod(IEventBus bus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, ModConfigHandler.COMMON_SPEC);
        bus.addListener(this::onEntityAttributeModification);
    }

    public void initForge(IEventBus bus) {
        bus.addListener(this::onCommandRegister);
    }

    public void loadComplete() {
    }

    public Object getISTERProperties() {
        return null;
    }

    public Object getASTEProperties() {
        return null;
    }

    public void playImmortalLaserSound(EntityImmortalLaser laser) {
    }

    public void playTickableSound(Entity entity, int id) {
    }

    public void stopTickableSound(Entity entity) {
    }

    public void updateBossBar(UUID bossId, @Nullable Identifier registryName) {
    }

    public void showPopupNotification(Identifier id, int level) {
    }

    public void sendToServer(CustomPacketPayload payload) {
    }

    public void playBossMusic(EEEABMobEntity entity) {
    }

    public void stopBossMusic(EEEABMobEntity entity) {
    }

    public void onCommandRegister(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        CommandBuildContext context = event.getBuildContext();
        // 发布时注释调试命令
        // CombatHintHudCommand.register(dispatcher, context);
    }

    public void onEntityAttributeModification(final EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            event.add(type, AttributeInit.CRIT_CHANCE);
        }
    }
}
