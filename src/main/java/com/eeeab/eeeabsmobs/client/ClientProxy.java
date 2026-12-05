package com.eeeab.eeeabsmobs.client;

import com.eeeab.animate.client.gui.AnimationControllerScreen;
import com.eeeab.eeeabsmobs.client.gui.TipNotificationHandler;
import com.eeeab.eeeabsmobs.client.model.util.ModItemModels;
import com.eeeab.eeeabsmobs.client.render.BossBarTexReloadListener;
import com.eeeab.eeeabsmobs.client.render.LightningManager;
import com.eeeab.eeeabsmobs.client.render.util.ModArmorStackRenderProperties;
import com.eeeab.eeeabsmobs.client.render.util.ModItemStackRenderProperties;
import com.eeeab.eeeabsmobs.client.sound.ImmortalLaserSound;
import com.eeeab.eeeabsmobs.client.sound.ability.GuardianLaserSound;
import com.eeeab.eeeabsmobs.server.ServerProxy;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityImmortalLaser;
import com.eeeab.eeeabsmobs.server.handler.ClientEventHandler;
import com.eeeab.eeeabsmobs.server.handler.ModConfigHandler;
import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import com.eeeab.eeeabsmobs.server.init.MenuInit;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@OnlyIn(Dist.CLIENT)
public class ClientProxy extends ServerProxy {
    public static final Int2ObjectMap<AbstractTickableSoundInstance> ENTITY_SOUND_INSTANCE_MAP = new Int2ObjectOpenHashMap<>();
    public static final Map<UUID, ResourceLocation> BOSS_BAR_REGISTRY_NAMES = new HashMap<>();
    public static final LightningManager LIGHTNING_RENDER = new LightningManager();

    @Override
    public void initMod(IEventBus bus, ModContainer modContainer) {
        super.initMod(bus, modContainer);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ModConfigHandler.CLIENT_SPEC);
        bus.register(ModItemModels.class);
        NeoForge.EVENT_BUS.register(new ClientEventHandler());
        bus.addListener(this::onRegisterReloadListeners);
        bus.addListener(this::onRegisterMenuScreens);
        bus.addListener(this::onRegisterClientExtensions);
    }

    @Override
    public void initForge(IEventBus bus) {
        super.initForge(bus);
    }

    @Override
    public void loadComplete() {
        super.loadComplete();
    }

    @Override
    public Object getISTERProperties() {
        return new ModItemStackRenderProperties();
    }

    @Override
    public Object getASTEProperties() {
        return new ModArmorStackRenderProperties();
    }

    @Override
    public void playImmortalLaserSound(EntityImmortalLaser laser) {
        Minecraft.getInstance().getSoundManager().play(new ImmortalLaserSound(laser));
    }

    @Override
    public void playTickableSound(Entity entity, int id) {
        if (!entity.level().isClientSide) return;
        AbstractTickableSoundInstance cache = ENTITY_SOUND_INSTANCE_MAP.get(entity.getId());
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        if (id == 0) {
            if (entity instanceof Player player) {
                GuardianLaserSound sound;
                if (cache instanceof GuardianLaserSound guardianLaserSound) {
                    sound = guardianLaserSound;
                } else {
                    sound = new GuardianLaserSound(player);
                }
                if (!soundManager.isActive(sound) && sound.canPlaySound()) {
                    soundManager.queueTickingSound(sound);
                    ENTITY_SOUND_INSTANCE_MAP.put(entity.getId(), sound);
                }
            }
        }
    }

    @Override
    public void stopTickableSound(Entity entity) {
        ENTITY_SOUND_INSTANCE_MAP.remove(entity.getId());
    }

    @Override
    public void updateBossBar(UUID bossId, @Nullable ResourceLocation registryName) {
        if (registryName == null) {
            BOSS_BAR_REGISTRY_NAMES.remove(bossId);
        } else {
            BOSS_BAR_REGISTRY_NAMES.put(bossId, registryName);
        }
    }

    @Override
    public void showPopupNotification(ResourceLocation id, int level) {
        TipNotificationHandler.init(id, level);
    }

    public void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new BossBarTexReloadListener());
    }

    public void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(MenuInit.ANIMATION_CONTROLLER.get(), AnimationControllerScreen::new);
    }

    public void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        ModItemStackRenderProperties ister = new ModItemStackRenderProperties();
        ModArmorStackRenderProperties aste = new ModArmorStackRenderProperties();
        event.registerItem(ister,
                ItemInit.BUSTER_GAUNTLET.get(),
                ItemInit.DOOMBOLT_AXE.get(),
                ItemInit.GUARDIAN_AXE.get(),
                ItemInit.THE_NETHERWORLD_KATANA.get(),
                BlockInit.SLIDING_DOOR.get().asItem(),
                BlockInit.TOMBSTONE.get().asItem());
        event.registerItem(aste,
                ItemInit.GHOST_WARRIOR_HELMET.get(),
                ItemInit.GHOST_WARRIOR_CHESTPLATE.get(),
                ItemInit.GHOST_WARRIOR_LEGGINGS.get(),
                ItemInit.GHOST_WARRIOR_BOOTS.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
                if (entityLiving.isUsingItem() && entityLiving.getUsedItemHand() == hand) {
                    return HumanoidModel.ArmPose.CROSSBOW_HOLD;
                }
                return HumanoidModel.ArmPose.ITEM;
            }
        }, ItemInit.GUARDIAN_CORE.get());
    }
}
