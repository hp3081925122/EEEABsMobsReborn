package com.eeeab.eeeabsmobs.server.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.entity.PartEntity;

public class ModEntityPart<T extends LivingEntity> extends PartEntity<T> {
    public final T entity;
    public final String partName;
    private final EntityDimensions size;

    public ModEntityPart(T parent, String partName, float width, float height) {
        super(parent);
        this.size = EntityDimensions.scalable(width, height);
        this.refreshDimensions();
        this.entity = parent;
        this.partName = partName;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    protected void setRot(float yaw, float pitch) {
        this.setYRot(entity.getYRot() % 360.0F);
        this.setXRot(entity.getXRot() % 360.0F);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return !this.isPartInvulnerable(source) && this.entity.hurtServer(level, source, damage);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.entity == entity;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.size.scale(1.0F);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    protected boolean isPartInvulnerable(DamageSource source) {
        return this.isInvulnerableToBase(source) || (source.getEntity() != null && entity.isAlliedTo(source.getEntity()));
    }
}
