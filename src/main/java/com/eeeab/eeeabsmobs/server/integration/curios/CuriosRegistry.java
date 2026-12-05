package com.eeeab.eeeabsmobs.server.integration.curios;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Curios API模组兼容
 *
 * @author EEEAB
 * @version 1.0
 */
public final class CuriosRegistry {
    private static final String MOD_ID = "curios";
    private static CuriosRegistry instance;

    public static CuriosRegistry getInstance() {
        if (ModList.get().isLoaded(MOD_ID)) {
            if (instance == null) instance = new CuriosRegistry();
            return instance;
        }
        return null;
    }

    public static void initMod(IEventBus bus) {
        if (ModList.get().isLoaded(MOD_ID)) {
            CuriosItemFactory.registerModBus(bus);
        }
    }

    public static void init() {
        getInstance();
    }

    public static void initClient() {
        var ins = getInstance();
        if (ins == null) return;
        CuriosItemFactory.ClientOnly.registerClientRenderers();
    }
}
