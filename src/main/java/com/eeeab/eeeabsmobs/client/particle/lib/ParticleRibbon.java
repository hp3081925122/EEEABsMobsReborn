package com.eeeab.eeeabsmobs.client.particle.lib;

import com.eeeab.eeeabsmobs.client.particle.lib.component.ParticleComponent;
import com.eeeab.eeeabsmobs.client.particle.lib.component.RibbonComponent;
import com.eeeab.eeeabsmobs.client.particle.lib.data.RibbonParticleData;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.List;

// 参考自: https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/client/particle/ParticleRibbon.java
public class ParticleRibbon extends AdvancedParticleBase {
    public Vec3[] positions;
    public Vec3[] prevPositions;

    public float texPanOffset;

    protected ParticleRibbon(ClientLevel worldIn, double xCoordIn, double yCoordIn, double zCoordIn,
                             double motionX, double motionY, double motionZ, ParticleRotation rotation,
                             double scale, double r, double g, double b, double a, double drag, double duration,
                             boolean emissive, int length, ParticleComponent[] components,
                             SpriteSet spriteSet, TextureAtlasSprite initialSprite) {
        super(worldIn, xCoordIn, yCoordIn, zCoordIn, motionX, motionY, motionZ, rotation, scale, r, g, b, a, drag, duration, emissive, false, components, spriteSet, initialSprite);
        positions = new Vec3[length];
        prevPositions = new Vec3[length];
        if (positions.length >= 1) positions[0] = new Vec3(getPosX(), getPosY(), getPosZ());
        if (prevPositions.length >= 1) prevPositions[0] = getPrevPos();
    }

    @Override
    public ParticleRenderType getGroup() {
        return ParticleRibbonGroup.RIBBON_RENDER_TYPE;
    }

    @Override
    protected void updatePosition() {
        super.updatePosition();
    }

    /**
     * 提取当前条带粒子各分段四边形，供 ParticleRibbonGroup 统一提交渲染
     */
    public void extractRibbonQuads(List<ParticleRibbonGroup.RibbonQuad> quads, Camera renderInfo, float partialTicks) {
        alpha = prevAlpha + (alpha - prevAlpha) * partialTicks;
        if (alpha < 0.01F) alpha = 0.01F;
        rCol = prevRed + (red - prevRed) * partialTicks;
        gCol = prevGreen + (green - prevGreen) * partialTicks;
        bCol = prevBlue + (blue - prevBlue) * partialTicks;
        particleScale = prevScale + (scale - prevScale) * partialTicks;

        for (ParticleComponent component : components) {
            component.preRender(this, renderInfo, partialTicks);
        }

        int j = this.getLightCoords(partialTicks);

        float r = rCol;
        float g = gCol;
        float b = bCol;
        float a = alpha;
        float scale = particleScale;
        float prevR = r;
        float prevG = g;
        float prevB = b;
        float prevA = a;
        float prevScale = scale;

        for (ParticleComponent component : components) {
            if (component instanceof RibbonComponent.PropertyOverLength pOverLength) {
                float value = pOverLength.evaluate(0);
                if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.SCALE) {
                    prevScale *= value;
                } else if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.RED) {
                    prevR *= value;
                } else if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.GREEN) {
                    prevG *= value;
                } else if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.BLUE) {
                    prevB *= value;
                } else if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.ALPHA) {
                    prevA *= value;
                }
            }
        }

        Vec3 offsetDir = new Vec3(0, 0, 0);
        Vec3 camPos = renderInfo.position();
        Vec3 viewVec = new Vec3(renderInfo.forwardVector());

        for (int index = 0; index < positions.length - 1; index++) {
            if (positions[index] == null || positions[index + 1] == null) continue;
            if (prevPositions[index] == null || prevPositions[index + 1] == null) continue;

            r = rCol;
            g = gCol;
            b = bCol;
            a = alpha;
            scale = particleScale;
            float t = ((float) index + 1) / ((float) positions.length - 1);

            for (ParticleComponent component : components) {
                if (component instanceof RibbonComponent.PropertyOverLength pOverLength) {
                    float value = pOverLength.evaluate(t);
                    if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.SCALE) {
                        scale *= value;
                    } else if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.RED) {
                        r *= value;
                    } else if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.GREEN) {
                        g *= value;
                    } else if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.BLUE) {
                        b *= value;
                    } else if (pOverLength.getProperty() == RibbonComponent.PropertyOverLength.EnumRibbonProperty.ALPHA) {
                        a *= value;
                    }
                }
            }

            Vec3 p1 = prevPositions[index].add(positions[index].subtract(prevPositions[index]).scale(partialTicks)).subtract(camPos);
            Vec3 p2 = prevPositions[index + 1].add(positions[index + 1].subtract(prevPositions[index + 1]).scale(partialTicks)).subtract(camPos);

            if (index == 0) {
                Vec3 moveDir = p2.subtract(p1).normalize();
                if (rotation instanceof ParticleRotation.FaceCamera) {
                    offsetDir = moveDir.cross(viewVec).normalize();
                } else {
                    offsetDir = moveDir.cross(new Vec3(0, 1, 0)).normalize();
                }
                offsetDir = offsetDir.scale(prevScale);
            }

            Vec3[] aVector3d2 = new Vec3[]{offsetDir.scale(-1), offsetDir, null, null};
            Vec3 moveDir = p2.subtract(p1).normalize();
            if (rotation instanceof ParticleRotation.FaceCamera) {
                offsetDir = moveDir.cross(viewVec).normalize();
            } else {
                offsetDir = moveDir.cross(new Vec3(0, 1, 0)).normalize();
            }
            offsetDir = offsetDir.scale(scale);
            aVector3d2[2] = offsetDir;
            aVector3d2[3] = offsetDir.scale(-1);

            Vector4f[] vertices2 = new Vector4f[]{
                    new Vector4f((float) aVector3d2[0].x, (float) aVector3d2[0].y, (float) aVector3d2[0].z, 1F),
                    new Vector4f((float) aVector3d2[1].x, (float) aVector3d2[1].y, (float) aVector3d2[1].z, 1F),
                    new Vector4f((float) aVector3d2[2].x, (float) aVector3d2[2].y, (float) aVector3d2[2].z, 1F),
                    new Vector4f((float) aVector3d2[3].x, (float) aVector3d2[3].y, (float) aVector3d2[3].z, 1F)
            };
            Matrix4f boxTranslate = new Matrix4f().translate((float) p1.x, (float) p1.y, (float) p1.z);
            vertices2[0].mul(boxTranslate);
            vertices2[1].mul(boxTranslate);
            boxTranslate = new Matrix4f().translate((float) p2.x, (float) p2.y, (float) p2.z);
            vertices2[2].mul(boxTranslate);
            vertices2[3].mul(boxTranslate);

            float halfU = (getU1() - getU0()) / 2 + getU0();
            float u0 = this.getU0() + texPanOffset;
            float u1 = halfU + texPanOffset;
            float v0 = this.getV0();
            float v1 = this.getV1();

            quads.add(new ParticleRibbonGroup.RibbonQuad(
                    vertices2[0].x(), vertices2[0].y(), vertices2[0].z(),
                    vertices2[1].x(), vertices2[1].y(), vertices2[1].z(),
                    vertices2[2].x(), vertices2[2].y(), vertices2[2].z(),
                    vertices2[3].x(), vertices2[3].y(), vertices2[3].z(),
                    u0, u1, v0, v1,
                    prevR, prevG, prevB, prevA,
                    r, g, b, a,
                    j
            ));

            prevR = r;
            prevG = g;
            prevB = b;
            prevA = a;
        }
    }

    @Override
    public AABB getBoundingBox() {
        if (positions == null || positions.length <= 0 || positions[0] == null) return super.getBoundingBox();
        double minX = positions[0].x() - 0.1;
        double minY = positions[0].y() - 0.1;
        double minZ = positions[0].z() - 0.1;
        double maxX = positions[0].x() + 0.1;
        double maxY = positions[0].y() + 0.1;
        double maxZ = positions[0].z() + 0.1;
        for (Vec3 pos : positions) {
            if (pos == null) continue;
            minX = Math.min(minX, pos.x());
            minY = Math.min(minY, pos.y());
            minZ = Math.min(minZ, pos.z());
            maxX = Math.max(maxX, pos.x());
            maxY = Math.max(maxY, pos.y());
            maxZ = Math.max(maxZ, pos.z());
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public float getMinUPublic() {
        return getU0();
    }

    public float getMaxUPublic() {
        return getU1();
    }

    public float getMinVPublic() {
        return getV0();
    }

    public float getMaxVPublic() {
        return getV1();
    }

    public static final class Factory implements ParticleProvider<RibbonParticleData> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(RibbonParticleData typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            boolean isAnimation = typeIn.isAnimation();
            TextureAtlasSprite initialSprite = isAnimation ? spriteSet.first() : spriteSet.get(random);
            ParticleRibbon particle = new ParticleRibbon(
                    worldIn, x, y, z, xSpeed, ySpeed, zSpeed,
                    typeIn.getRotation(), typeIn.getScale(),
                    typeIn.getRed(), typeIn.getGreen(), typeIn.getBlue(), typeIn.getAlpha(),
                    typeIn.getAirDiffusionSpeed(), typeIn.getDuration(),
                    typeIn.isEmissive(), typeIn.getLength(), typeIn.getComponents(),
                    isAnimation ? spriteSet : null, initialSprite
            );
            if (isAnimation) {
                particle.setSpriteFromAge(spriteSet);
            }
            return particle;
        }
    }

    public static void spawnRibbon(Level world, ParticleType<? extends RibbonParticleData> particle, int length, double x, double y, double z, double motionX, double motionY, double motionZ, boolean faceCamera, double yaw, double pitch, double roll, double scale, double r, double g, double b, double a, double drag, double duration, boolean emissive, boolean isAnimation) {
        spawnRibbon(world, particle, length, x, y, z, motionX, motionY, motionZ, faceCamera, yaw, pitch, roll, scale, r, g, b, a, drag, duration, emissive, new ParticleComponent[]{}, isAnimation);
    }

    public static void spawnRibbon(Level world, ParticleType<? extends RibbonParticleData> particle, int length, double x, double y, double z, double motionX, double motionY, double motionZ, boolean faceCamera, double yaw, double pitch, double roll, double scale, double r, double g, double b, double a, double drag, double duration, boolean emissive, ParticleComponent[] components, boolean isAnimation) {
        ParticleRotation rotation = faceCamera ? new ParticleRotation.FaceCamera(0) : new ParticleRotation.EulerAngles((float) yaw, (float) pitch, (float) roll);
        world.addParticle(new RibbonParticleData(particle, rotation, scale, r, g, b, a, drag, duration, emissive, length, components, isAnimation), x, y, z, motionX, motionY, motionZ);
    }
}
