package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;

/**
 * 自定义物品数据组件注册
 */
public class DataComponentInit {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EEEABMobs.MOD_ID);

    /**
     * 标记由模组配置动态添加的不可破坏状态
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> CODE_UNBREAKABLE_FLAG =
            DATA_COMPONENTS.registerComponentType("code_unbreakable_flag", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /**
     * 客户端物品动画唯一标识
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> ANIMATION_UUID =
            DATA_COMPONENTS.registerComponentType("animation_uuid", builder -> builder
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC));

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
    }
}
