package com.eeeab.eeeabsmobs.server.integration.curios;

import com.eeeab.eeeabsmobs.server.init.ItemInit;
import com.eeeab.eeeabsmobs.server.item.ICuriosItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import top.theillusivec4.curios.api.CuriosCapability;

import java.util.ArrayList;
import java.util.List;

/**
 * Curios 物品能力与客户端渲染注册（仅在已加载 curios 模组时触发类加载）
 *
 * @author EEEAB
 * @version 1.0
 */
public class CuriosItemFactory {

    public static void registerModBus(IEventBus bus) {
        bus.addListener(CuriosItemFactory::registerCapabilities);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        List<Item> curioItems = new ArrayList<>();
        for (DeferredHolder<Item, ? extends Item> holder : ItemInit.ITEMS.getEntries()) {
            Item item = holder.get();
            if (item instanceof ICuriosItem) {
                curioItems.add(item);
            }
        }
        if (!curioItems.isEmpty()) {
            event.registerItem(CuriosCapability.ITEM, (stack, context) -> () -> stack, curioItems.toArray(new Item[0]));
        }
    }

    public static final class ClientOnly {
        private ClientOnly() {
        }

        public static void registerClientRenderers() {
            top.theillusivec4.curios.api.client.CuriosRendererRegistry.register(
                    ItemInit.SOUL_SUMMON_NECKLACE.get(),
                    com.eeeab.eeeabsmobs.server.integration.curios.render.RenderSoulSummoningNecklace::new
            );
        }
    }
}
