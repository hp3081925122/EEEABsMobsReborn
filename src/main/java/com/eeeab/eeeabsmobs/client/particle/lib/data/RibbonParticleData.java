package com.eeeab.eeeabsmobs.client.particle.lib.data;

import com.eeeab.eeeabsmobs.client.particle.lib.ParticleRotation;
import com.eeeab.eeeabsmobs.client.particle.lib.component.ParticleComponent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

//参考自: https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/client/particle/util/RibbonParticleData.java
public class RibbonParticleData extends AdvancedParticleData {
    private final int length;

    public RibbonParticleData(ParticleType<? extends RibbonParticleData> type, ParticleRotation rotation, double scale, double r, double g, double b, double a, double drag, double duration, boolean emissive, int length, boolean isAnimation) {
        this(type, rotation, scale, r, g, b, a, drag, duration, emissive, length, new ParticleComponent[]{}, isAnimation);
    }

    public RibbonParticleData(ParticleType<? extends RibbonParticleData> type, ParticleRotation rotation, double scale, double r, double g, double b, double a, double drag, double duration, boolean emissive, int length, ParticleComponent[] components, boolean isAnimation) {
        super(type, rotation, scale, r, g, b, a, drag, duration, emissive, false, components, isAnimation);
        this.length = length;
    }

    public int getLength() {
        return this.length;
    }

    public static MapCodec<RibbonParticleData> CODEC_RIBBON(ParticleType<RibbonParticleData> particleType) {
        return RecordCodecBuilder.mapCodec((codecBuilder) -> codecBuilder.group(
                        Codec.DOUBLE.fieldOf("scale").forGetter(RibbonParticleData::getScale),
                        Codec.DOUBLE.fieldOf("r").forGetter(RibbonParticleData::getRed),
                        Codec.DOUBLE.fieldOf("g").forGetter(RibbonParticleData::getGreen),
                        Codec.DOUBLE.fieldOf("b").forGetter(RibbonParticleData::getBlue),
                        Codec.DOUBLE.fieldOf("a").forGetter(RibbonParticleData::getAlpha),
                        Codec.DOUBLE.fieldOf("airDiffusionSpeed").forGetter(RibbonParticleData::getAirDiffusionSpeed),
                        Codec.DOUBLE.fieldOf("duration").forGetter(RibbonParticleData::getDuration),
                        Codec.BOOL.fieldOf("emissive").forGetter(RibbonParticleData::isEmissive),
                        Codec.INT.fieldOf("length").forGetter(RibbonParticleData::getLength),
                        Codec.BOOL.fieldOf("isAnimation").forGetter(AdvancedParticleData::isAnimation)
                ).apply(codecBuilder, (scale, r, g, b, a, drag, duration, emissive, length, isAnimation) ->
                        new RibbonParticleData(particleType, new ParticleRotation.FaceCamera(0), scale, r, g, b, a, drag, duration, emissive, length, new ParticleComponent[]{}, isAnimation))
        );
    }

    public static StreamCodec<RegistryFriendlyByteBuf, RibbonParticleData> streamCodecRibbon(ParticleType<RibbonParticleData> particleType) {
        return StreamCodec.of(
                (buffer, data) -> {
                    data.writeBaseToNetwork(buffer);
                    buffer.writeInt(data.length);
                },
                buffer -> {
                    double airDrag = buffer.readFloat();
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
                    buffer.readBoolean(); // 是否碰撞
                    boolean isAnimation = buffer.readBoolean();
                    int length = buffer.readInt();
                    ParticleRotation rotation = readRotation(rotationMode, yaw, pitch, roll, faceCameraAngle);
                    return new RibbonParticleData(particleType, rotation, scale, red, green, blue, alpha, airDrag, duration, emissive, length, isAnimation);
                }
        );
    }
}
