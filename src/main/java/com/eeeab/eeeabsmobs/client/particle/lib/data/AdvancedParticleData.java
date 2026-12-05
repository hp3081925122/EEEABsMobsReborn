package com.eeeab.eeeabsmobs.client.particle.lib.data;

import com.eeeab.eeeabsmobs.client.particle.lib.ParticleRotation;
import com.eeeab.eeeabsmobs.client.particle.lib.component.ParticleComponent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

//参考自: https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/client/particle/util/AdvancedParticleData.java
public class AdvancedParticleData implements ParticleOptions {
    private final ParticleType<? extends AdvancedParticleData> type;
    private final float airDiffusionSpeed;
    private final float red, green, blue, alpha;
    private final ParticleRotation rotation;
    private final float scale;
    private final boolean emissive;
    private final float duration;
    private final boolean canCollide;
    private final boolean isAnimation;

    private final ParticleComponent[] components;

    public AdvancedParticleData(ParticleType<? extends AdvancedParticleData> type, ParticleRotation rotation, double scale, double r, double g, double b, double a, double airDiffusionSpeed, double duration, boolean emissive, boolean canCollide) {
        this(type, rotation, scale, r, g, b, a, airDiffusionSpeed, duration, emissive, canCollide, new ParticleComponent[]{}, false);
    }

    public AdvancedParticleData(ParticleType<? extends AdvancedParticleData> type, ParticleRotation rotation, double scale, double r, double g, double b, double a, double airDiffusionSpeed, double duration, boolean emissive, boolean canCollide, ParticleComponent[] components, boolean isAnimation) {
        this.type = type;
        this.rotation = rotation;
        this.scale = (float) scale;
        this.red = (float) r;
        this.green = (float) g;
        this.blue = (float) b;
        this.alpha = (float) a;
        this.emissive = emissive;
        this.airDiffusionSpeed = (float) airDiffusionSpeed;
        this.duration = (float) duration;
        this.canCollide = canCollide;
        this.components = components;
        this.isAnimation = isAnimation;
    }

    protected void writeBaseToNetwork(RegistryFriendlyByteBuf buffer) {
        String rotationMode;
        float faceCameraAngle = 0;
        float yaw = 0;
        float pitch = 0;
        float roll = 0;
        if (rotation instanceof ParticleRotation.FaceCamera faceCamera) {
            rotationMode = "face_camera";
            faceCameraAngle = faceCamera.faceCameraAngle;
        } else if (rotation instanceof ParticleRotation.EulerAngles euler) {
            rotationMode = "euler";
            yaw = euler.yaw;
            pitch = euler.pitch;
            roll = euler.roll;
        } else {
            rotationMode = "orient";
            Vec3 vec = ((ParticleRotation.OrientVector) rotation).orientation;
            yaw = (float) vec.x;
            pitch = (float) vec.y;
            roll = (float) vec.z;
        }

        buffer.writeFloat(this.airDiffusionSpeed);
        buffer.writeFloat(this.red);
        buffer.writeFloat(this.green);
        buffer.writeFloat(this.blue);
        buffer.writeFloat(this.alpha);
        buffer.writeUtf(rotationMode);
        buffer.writeFloat(this.scale);
        buffer.writeFloat(yaw);
        buffer.writeFloat(pitch);
        buffer.writeFloat(roll);
        buffer.writeBoolean(this.emissive);
        buffer.writeFloat(this.duration);
        buffer.writeFloat(faceCameraAngle);
        buffer.writeBoolean(this.canCollide);
        buffer.writeBoolean(this.isAnimation);
    }

    protected static AdvancedParticleData readBaseFromNetwork(ParticleType<AdvancedParticleData> particleTypeIn, RegistryFriendlyByteBuf buffer) {
        double airDiffusionSpeed = buffer.readFloat();
        double red = buffer.readFloat();
        double green = buffer.readFloat();
        double blue = buffer.readFloat();
        double alpha = buffer.readFloat();
        String rotationMode = buffer.readUtf();
        double scale = buffer.readFloat();
        double yaw = buffer.readFloat();
        double pitch = buffer.readFloat();
        double roll = buffer.readFloat();
        boolean emissive = buffer.readBoolean();
        double duration = buffer.readFloat();
        double faceCameraAngle = buffer.readFloat();
        boolean canCollide = buffer.readBoolean();
        boolean isAnimation = buffer.readBoolean();
        ParticleRotation rotation = readRotation(rotationMode, yaw, pitch, roll, faceCameraAngle);
        return new AdvancedParticleData(particleTypeIn, rotation, scale, red, green, blue, alpha, airDiffusionSpeed, duration, emissive, canCollide, new ParticleComponent[]{}, isAnimation);
    }

    protected static ParticleRotation readRotation(String rotationMode, double yaw, double pitch, double roll, double faceCameraAngle) {
        if ("face_camera".equals(rotationMode)) {
            return new ParticleRotation.FaceCamera((float) faceCameraAngle);
        } else if ("euler".equals(rotationMode)) {
            return new ParticleRotation.EulerAngles((float) yaw, (float) pitch, (float) roll);
        } else {
            return new ParticleRotation.OrientVector(new Vec3(yaw, pitch, roll));
        }
    }

    @Override
    public ParticleType<? extends AdvancedParticleData> getType() {
        return type;
    }

    public double getRed() {
        return this.red;
    }

    public double getGreen() {
        return this.green;
    }

    public double getBlue() {
        return this.blue;
    }

    public double getAlpha() {
        return this.alpha;
    }

    public double getAirDiffusionSpeed() {
        return this.airDiffusionSpeed;
    }

    public ParticleRotation getRotation() {
        return this.rotation;
    }

    public double getScale() {
        return this.scale;
    }

    public boolean isEmissive() {
        return this.emissive;
    }

    public double getDuration() {
        return this.duration;
    }

    public boolean getCanCollide() {
        return canCollide;
    }

    public ParticleComponent[] getComponents() {
        return this.components;
    }

    public boolean isAnimation() {
        return this.isAnimation;
    }

    public static MapCodec<AdvancedParticleData> CODEC(ParticleType<AdvancedParticleData> particleType) {
        return RecordCodecBuilder.mapCodec((codecBuilder) -> codecBuilder.group(
                Codec.DOUBLE.fieldOf("scale").forGetter(AdvancedParticleData::getScale),
                Codec.DOUBLE.fieldOf("r").forGetter(AdvancedParticleData::getRed),
                Codec.DOUBLE.fieldOf("g").forGetter(AdvancedParticleData::getGreen),
                Codec.DOUBLE.fieldOf("b").forGetter(AdvancedParticleData::getBlue),
                Codec.DOUBLE.fieldOf("a").forGetter(AdvancedParticleData::getAlpha),
                Codec.DOUBLE.fieldOf("airDiffusionSpeed").forGetter(AdvancedParticleData::getAirDiffusionSpeed),
                Codec.DOUBLE.fieldOf("duration").forGetter(AdvancedParticleData::getDuration),
                Codec.BOOL.fieldOf("emissive").forGetter(AdvancedParticleData::isEmissive),
                Codec.BOOL.fieldOf("canCollide").forGetter(AdvancedParticleData::getCanCollide),
                Codec.BOOL.fieldOf("isAnimation").forGetter(AdvancedParticleData::isAnimation)
        ).apply(codecBuilder, (scale, r, g, b, a, airDiffusionSpeed, duration, emissive, canCollide, isAnimation) ->
                new AdvancedParticleData(particleType, new ParticleRotation.FaceCamera(0), scale, r, g, b, a, airDiffusionSpeed, duration, emissive, canCollide, new ParticleComponent[]{}, isAnimation)));
    }

    public static StreamCodec<RegistryFriendlyByteBuf, AdvancedParticleData> streamCodec(ParticleType<AdvancedParticleData> particleType) {
        return StreamCodec.of(
                (buffer, data) -> data.writeBaseToNetwork(buffer),
                buffer -> readBaseFromNetwork(particleType, buffer)
        );
    }
}
