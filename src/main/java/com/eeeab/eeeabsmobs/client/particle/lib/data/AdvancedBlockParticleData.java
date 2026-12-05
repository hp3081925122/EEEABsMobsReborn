package com.eeeab.eeeabsmobs.client.particle.lib.data;

import com.eeeab.eeeabsmobs.client.particle.lib.ParticleRotation;
import com.eeeab.eeeabsmobs.client.particle.lib.component.ParticleComponent;
import com.eeeab.eeeabsmobs.server.init.ParticleInit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AdvancedBlockParticleData extends AdvancedParticleData {
    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancedBlockParticleData> STREAM_CODEC = StreamCodec.of(
            (buffer, data) -> {
                data.writeBaseToNetwork(buffer);
                ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY).encode(buffer, data.state);
                buffer.writeBlockPos(data.pos);
            },
            buffer -> {
                double airDrag = buffer.readFloat();
                double red = buffer.readFloat();
                double green = buffer.readFloat();
                double blue = buffer.readFloat();
                double alpha = buffer.readFloat();
                buffer.readUtf(); // 旋转模式
                double scale = buffer.readFloat();
                buffer.readFloat(); // 偏航角
                buffer.readFloat(); // 俯仰角
                buffer.readFloat(); // 翻滚角
                boolean emissive = buffer.readBoolean();
                double duration = buffer.readFloat();
                buffer.readFloat(); // 朝向镜头角度
                boolean canCollide = buffer.readBoolean();
                buffer.readBoolean(); // 是否为动画粒子
                BlockState state = ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY).decode(buffer);
                BlockPos pos = buffer.readBlockPos();
                return new AdvancedBlockParticleData(scale, red, green, blue, alpha, airDrag, duration, emissive, canCollide, new ParticleComponent[]{}, state, pos);
            }
    );

    private final BlockState state;
    private final BlockPos pos;

    public AdvancedBlockParticleData(double scale, double r, double g, double b, double a,
                                     double airDiffusionSpeed, double duration, boolean emissive, boolean canCollide,
                                     ParticleComponent[] components, BlockState state, BlockPos pos) {
        super(ParticleInit.BLOCK.get(), new ParticleRotation.FaceCamera((float) 0), scale, r, g, b, a, airDiffusionSpeed, duration,
                emissive, canCollide, components, false);
        this.state = state;
        this.pos = pos;
    }

    public BlockState getState() {
        return state;
    }

    public BlockPos getPos() {
        return pos;
    }

    public static MapCodec<AdvancedBlockParticleData> CODEC_BLOCK() {
        return RecordCodecBuilder.mapCodec((codecBuilder) -> codecBuilder.group(
                        Codec.DOUBLE.fieldOf("scale").forGetter(AdvancedBlockParticleData::getScale),
                        Codec.DOUBLE.fieldOf("r").forGetter(AdvancedBlockParticleData::getRed),
                        Codec.DOUBLE.fieldOf("g").forGetter(AdvancedBlockParticleData::getGreen),
                        Codec.DOUBLE.fieldOf("b").forGetter(AdvancedBlockParticleData::getBlue),
                        Codec.DOUBLE.fieldOf("a").forGetter(AdvancedBlockParticleData::getAlpha),
                        Codec.DOUBLE.fieldOf("airDiffusionSpeed").forGetter(AdvancedBlockParticleData::getAirDiffusionSpeed),
                        Codec.DOUBLE.fieldOf("duration").forGetter(AdvancedBlockParticleData::getDuration),
                        Codec.BOOL.fieldOf("emissive").forGetter(AdvancedBlockParticleData::isEmissive),
                        Codec.BOOL.fieldOf("canCollide").forGetter(AdvancedParticleData::getCanCollide),
                        BlockState.CODEC.fieldOf("getState").forGetter(AdvancedBlockParticleData::getState),
                        BlockPos.CODEC.fieldOf("getPos").forGetter(AdvancedBlockParticleData::getPos)
                ).apply(codecBuilder, (scale, r, g, b, a, drag, duration, emissive, canCollide, state, pos) ->
                        new AdvancedBlockParticleData(scale, r, g, b, a, drag, duration, emissive, canCollide, new ParticleComponent[]{}, state, pos))
        );
    }
}
