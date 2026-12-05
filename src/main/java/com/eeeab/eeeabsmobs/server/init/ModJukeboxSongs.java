package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.JukeboxSong;

/**
 * 1.21.1 数据驱动唱片曲目键定义
 */
public final class ModJukeboxSongs {
    public static final ResourceKey<JukeboxSong> NAMELESS_GUARDIAN_THEME = create("nameless_guardian_theme");
    public static final ResourceKey<JukeboxSong> REALM_WARDEN_THEME = create("realm_warden_theme");
    public static final ResourceKey<JukeboxSong> THE_IMMORTAL_THEME = create("the_immortal_theme");

    private ModJukeboxSongs() {
    }

    private static ResourceKey<JukeboxSong> create(String name) {
        return ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, name));
    }
}
