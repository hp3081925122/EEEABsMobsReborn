package com.eeeab.eeeabsmobs.client.render;

import com.eeeab.eeeabsmobs.client.gui.BossBarRegistry;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class BossBarTexReloadListener implements PreparableReloadListener {

    @Override
    public CompletableFuture<Void> reload(SharedState currentReload, Executor taskExecutor,
                                          PreparationBarrier preparationBarrier, Executor reloadExecutor) {
        CompletableFuture<Void> preparation = CompletableFuture.completedFuture(null);
        return preparation.thenCompose(preparationBarrier::wait).thenRunAsync(BossBarRegistry::reloadResourcePackOverrides, reloadExecutor);
    }
}
