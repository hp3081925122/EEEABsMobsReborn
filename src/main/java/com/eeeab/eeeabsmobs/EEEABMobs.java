package com.eeeab.eeeabsmobs;

import com.eeeab.eeeabsmobs.client.ClientProxy;
import com.eeeab.eeeabsmobs.client.gui.BossBarRegistry;
import com.eeeab.eeeabsmobs.client.gui.TipNotificationHandler;
import com.eeeab.eeeabsmobs.server.ServerProxy;
import com.eeeab.eeeabsmobs.server.advancement.ModCriteriaTriggers;
import com.eeeab.eeeabsmobs.server.entity.trigger.CombatTriggerEvent;
import com.eeeab.eeeabsmobs.server.entity.trigger.CombatTriggerHandler;
import com.eeeab.eeeabsmobs.server.handler.ModConfigHandler;
import com.eeeab.eeeabsmobs.server.handler.ServerEventHandler;
import com.eeeab.eeeabsmobs.server.init.*;
import com.eeeab.eeeabsmobs.server.integration.curios.CuriosRegistry;
import com.eeeab.eeeabsmobs.server.message.ModNetwork;
import com.eeeab.eeeabsmobs.server.util.ModBrewingRecipe;
import com.eeeab.eeeabsmobs.server.util.TranslateUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Supplier;

@Mod(EEEABMobs.MOD_ID)
public class EEEABMobs {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MOD_ID = "eeeabsmobs";
    public static final ServerProxy PROXY = createProxy();

    private static ServerProxy createProxy() {
        if (FMLEnvironment.dist.isClient()) {
            return ((Supplier<ServerProxy>) ClientProxy::new).get();
        }
        return new ServerProxy();
    }

    public EEEABMobs(IEventBus bus, ModContainer modContainer) {
        DataComponentInit.register(bus);
        AttachmentInit.register(bus);
        ArmorMaterialInit.register(bus);
        ItemInit.register(bus);
        BlockInit.register(bus);
        BlockEntityInit.register(bus);
        EntityInit.register(bus);
        CreativeTabInit.register(bus);
        AttributeInit.register(bus);
        EffectInit.register(bus);
        PotionInit.register(bus);
        ParticleInit.register(bus);
        SoundInit.register(bus);
        MenuInit.register(bus);
        StructuresInit.register(bus);
        WorldGenInit.register(bus);
        ModCriteriaTriggers.register(bus);

        PROXY.initMod(bus, modContainer);
        PROXY.initForge(NeoForge.EVENT_BUS);

        bus.addListener(ModNetwork::registerPayloads);
        bus.addListener(this::setup);
        bus.addListener(this::clientSetup);
        bus.addListener(this::complete);
        bus.addListener(this::onModConfigInit);
        CuriosRegistry.initMod(bus);
        NeoForge.EVENT_BUS.addListener(this::onRegisterBrewingRecipes);
    }

    private void setup(final FMLCommonSetupEvent event) {
        NeoForge.EVENT_BUS.register(new ServerEventHandler());
        NeoForge.EVENT_BUS.register(new CombatTriggerEvent());
        event.enqueueWork(CuriosRegistry::init);
    }

    private void onRegisterBrewingRecipes(final RegisterBrewingRecipesEvent event) {
        event.getBuilder().addRecipe(new ModBrewingRecipe(Potions.STRONG_STRENGTH, ItemInit.HEART_OF_PAGAN.get(), PotionInit.FRENZY_POTION));
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            TipNotificationHandler.init();
            BossBarRegistry.init();
            CuriosRegistry.initClient();
        });
    }

    private void complete(final FMLLoadCompleteEvent event) {
        CombatTriggerHandler.init();
        ItemInit.initializeAttributes();
        PROXY.loadComplete();
    }

    private void onModConfigInit(final ModConfigEvent event) {
        ModConfig config = event.getConfig();
        if (config.getSpec() == ModConfigHandler.COMMON_SPEC) {
            ModConfigHandler.Item item = ModConfigHandler.COMMON.items;
            updateItem(item.busterGauntlet);
            updateItem(item.chainsword);
            updateItem(item.doomboltAxe);
            // updateItem(item.netherworldKatana);
            TranslateUtils.SHOW_ITEM_CD = ModConfigHandler.COMMON.others.enableShowItemCD.get();
            // 配置重载时同步更新物品基础属性缓存
            ItemInit.initializeAttributes();
        }
    }

    private static void updateItem(ModConfigHandler.ToolConfig toolConfig) {
        toolConfig.attackDamageValue = toolConfig.attackDamage.get().floatValue();
        toolConfig.attackSpeedValue = toolConfig.attackSpeed.get().floatValue();
    }
}
