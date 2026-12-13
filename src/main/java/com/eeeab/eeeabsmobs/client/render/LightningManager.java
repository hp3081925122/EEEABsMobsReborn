package com.eeeab.eeeabsmobs.client.render;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.joml.Matrix4f;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// 参考自: https://github.com/AlexModGuy/Ice_and_Fire/blob/1.20/src/main/java/com/github/alexthe666/iceandfire/client/particle/LightningRender.java
public class LightningManager {
    private static final float REFRESH_INTERVAL = 3F;
    private static final double MAX_OWNER_TRACK_TIME = 100;
    private double refreshTime = 0.0;
    private final Map<Object, BoltOwnerData> boltOwners = new ConcurrentHashMap<>();
    private WeakReference<Level> lastLevel = new WeakReference<>(null);
    private boolean loggedNullClient = false;

    /**
     * 延迟获取客户端实例，避免在 NeoForge 26.x 早期模组加载阶段静态初始化时缓存到 null
     */
    private Minecraft getMinecraft(String caller) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null && !loggedNullClient) {
            loggedNullClient = true;
            EEEABMobs.LOGGER.warn("LightningManager#{} skipped because Minecraft client instance is not initialized yet", caller);
        }
        return minecraft;
    }

    /**
     * 在切换维度或重新进入世界时重置时间基准与残留闪电缓存
     */
    private void syncLevel(Level level) {
        if (lastLevel.get() != level) {
            int staleOwners = boltOwners.size();
            lastLevel = new WeakReference<>(level);
            refreshTime = 0.0;
            boltOwners.clear();
            EEEABMobs.LOGGER.debug("LightningManager bound to client level {}, cleared {} stale bolt owner(s)", level.dimension(), staleOwners);
        }
    }

    /**
     * 通过 26.1.2 SubmitNodeCollector 更新并提交所有自定义闪电几何体
     */
    public void submit(float partialTicks, PoseStack poseStack, SubmitNodeCollector collector) {
        Minecraft minecraft = getMinecraft("submit");
        if (minecraft == null || minecraft.level == null || minecraft.levelRenderer == null) {
            return;
        }
        syncLevel(minecraft.level);

        long renderTicks = minecraft.levelRenderer.getTicks();
        double now = renderTicks + partialTicks;
        if (now < refreshTime) {
            refreshTime = now;
        }
        boolean refresh = now - refreshTime >= 1.0 / REFRESH_INTERVAL;
        if (refresh) refreshTime = now;

        List<BoltInstance> activeBolts = new ArrayList<>();
        Iterator<Map.Entry<Object, BoltOwnerData>> iter = boltOwners.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<Object, BoltOwnerData> entry = iter.next();
            BoltOwnerData data = entry.getValue();

            if (refresh) data.bolts.removeIf(bolt -> bolt.tick(now));

            if (data.bolts.isEmpty() && data.lastBolt != null && data.lastBolt.isConsecutive()) {
                data.addBolt(new BoltInstance(data.lastBolt, now), now);
            }

            activeBolts.addAll(data.bolts);

            if (data.bolts.isEmpty() && now - data.lastUpdateTimestamp >= MAX_OWNER_TRACK_TIME) {
                iter.remove();
            }
        }

        if (!activeBolts.isEmpty()) {
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
                Matrix4f matrix = pose.pose();
                for (BoltInstance bolt : activeBolts) {
                    bolt.render(matrix, buffer, now);
                }
            });
        }
    }

    /**
     * 更新与渲染所有闪电实例（保留直接 BufferSource 重载）
     */
    public void render(float partialTicks, PoseStack matrixStack, MultiBufferSource bufferSource) {
        Minecraft minecraft = getMinecraft("render");
        if (minecraft == null || minecraft.level == null || minecraft.levelRenderer == null) {
            return;
        }
        syncLevel(minecraft.level);

        VertexConsumer buffer = bufferSource.getBuffer(RenderTypes.lightning());
        Matrix4f matrix = matrixStack.last().pose();
        long renderTicks = minecraft.levelRenderer.getTicks();
        double now = renderTicks + partialTicks;
        if (now < refreshTime) {
            refreshTime = now;
        }
        boolean refresh = now - refreshTime >= 1.0 / REFRESH_INTERVAL;
        if (refresh) refreshTime = now;
        Iterator<Map.Entry<Object, BoltOwnerData>> iter = boltOwners.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<Object, BoltOwnerData> entry = iter.next();
            BoltOwnerData data = entry.getValue();

            if (refresh) data.bolts.removeIf(bolt -> bolt.tick(now));

            if (data.bolts.isEmpty() && data.lastBolt != null && data.lastBolt.isConsecutive()) {
                data.addBolt(new BoltInstance(data.lastBolt, now), now);
            }

            data.bolts.forEach(bolt -> bolt.render(matrix, buffer, now));

            if (data.bolts.isEmpty() && now - data.lastUpdateTimestamp >= MAX_OWNER_TRACK_TIME) {
                iter.remove();
            }
        }
    }

    /**
     * 更新或新建某个所有者的闪电
     *
     * @param owner   用于区分闪电所有者
     * @param newBolt 新的闪电
     */
    public void update(Object owner, LightningBolt newBolt) {
        Minecraft minecraft = getMinecraft("update");
        if (minecraft == null || minecraft.level == null || minecraft.levelRenderer == null) return;
        syncLevel(minecraft.level);

        BoltOwnerData data = boltOwners.computeIfAbsent(owner, k -> new BoltOwnerData());
        data.lastBolt = newBolt;
        long renderTicks = minecraft.levelRenderer.getTicks();
        double now = renderTicks + minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);

        if ((!newBolt.isConsecutive() || data.bolts.isEmpty()) && now - data.lastBoltTimestamp >= data.lastBoltDelay) {
            data.addBolt(new BoltInstance(newBolt, now), now);
        }
        data.lastUpdateTimestamp = now;
    }

    private static class BoltOwnerData {
        private final Set<BoltInstance> bolts = ConcurrentHashMap.newKeySet();
        private LightningBolt lastBolt;
        private double lastBoltTimestamp = 0.0;
        private double lastUpdateTimestamp = 0.0;
        private double lastBoltDelay;

        void addBolt(BoltInstance instance, double now) {
            bolts.add(instance);
            lastBoltDelay = instance.bolt.getSpawnDelay();
            lastBoltTimestamp = now;
        }
    }

    // 单个闪电实例
    private static class BoltInstance {
        private final LightningBolt bolt;
        private final List<LightningBolt.BoltQuads> renderQuads;
        private final double createdAt;

        BoltInstance(LightningBolt bolt, double now) {
            this.bolt = bolt;
            this.renderQuads = bolt.generate();
            this.createdAt = now;
        }

        // 渲染闪电
        void render(Matrix4f matrix, VertexConsumer buffer, double now) {
            float lifeScale = (float) ((now - createdAt) / bolt.getLifespan());
            lifeScale = Math.min(1, lifeScale);
            Pair<Integer, Integer> bounds = bolt.getFadeFunction().getRenderBounds(renderQuads.size(), lifeScale);
            for (int i = bounds.getLeft(); i < bounds.getRight(); i++) {
                for (Vec3 v : renderQuads.get(i).getVecs()) {
                    buffer.addVertex(matrix, (float) v.x, (float) v.y, (float) v.z)
                            .setColor(bolt.getColor().x(), bolt.getColor().y(), bolt.getColor().z(), bolt.getColor().w());
                }
            }
        }

        boolean tick(double now) {
            return now - createdAt >= bolt.getLifespan();
        }
    }
}
