package com.eeeab.eeeabsmobs.client.particle.lib;

import com.eeeab.eeeabsmobs.client.particle.lib.component.ParticleComponent;
import com.eeeab.eeeabsmobs.client.particle.lib.data.AdvancedParticleData;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.server.util.ModMathUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

// 参考自: https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/client/particle/util/AdvancedParticleBase.java
public class AdvancedParticleBase extends SingleQuadParticle {
    public float airDiffusionSpeed;
    public float red, green, blue, alpha;
    public float prevRed, prevGreen, prevBlue, prevAlpha;
    public float scale, prevScale, particleScale;
    public ParticleRotation rotation;
    public boolean emissive;
    public double prevMotionX, prevMotionY, prevMotionZ;
    public SpriteSet spriteSet;

    public ParticleComponent[] components;
    public ParticleRibbon ribbon;

    /**
     * 高级粒子基类
     *
     * @param worldIn           客户端世界
     * @param pX                初始坐标X
     * @param pY                初始坐标Y
     * @param pZ                初始坐标Z
     * @param motionX           移动速度X
     * @param motionY           移动速度Y
     * @param motionZ           移动速度Z
     * @param rotation          粒子旋转方式
     * @param scale             粒子大小
     * @param r                 红
     * @param g                 绿
     * @param b                 蓝
     * @param a                 透明度
     * @param airDiffusionSpeed 空气阻力系数
     * @param duration          存在时长
     * @param emissive          是否自发光
     * @param canCollide        是否碰撞
     * @param components        粒子组件列表
     * @param spriteSet         动画帧图集（非动画时可为 null）
     * @param initialSprite     初始纹理精灵
     */
    protected AdvancedParticleBase(ClientLevel worldIn, double pX, double pY, double pZ, double motionX, double motionY, double motionZ,
                                   ParticleRotation rotation, double scale, double r, double g, double b, double a,
                                   double airDiffusionSpeed, double duration, boolean emissive, boolean canCollide,
                                   ParticleComponent[] components, SpriteSet spriteSet, TextureAtlasSprite initialSprite) {
        super(worldIn, pX, pY, pZ, 0.0D, 0.0D, 0.0D, initialSprite);
        this.xd = motionX;
        this.yd = motionY;
        this.zd = motionZ;
        this.red = (float) r;
        this.green = (float) g;
        this.blue = (float) b;
        this.alpha = (float) a;
        super.setAlpha(this.alpha);
        this.scale = (float) scale;
        this.lifetime = (int) duration;
        this.airDiffusionSpeed = (float) airDiffusionSpeed;
        this.rotation = rotation;
        this.components = components;
        this.emissive = emissive;
        this.ribbon = null;

        for (ParticleComponent component : components) {
            component.init(this);
        }

        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.prevRed = this.red;
        this.prevGreen = this.green;
        this.prevBlue = this.blue;
        this.prevAlpha = this.alpha;
        this.rotation.setPrevValues();
        this.prevScale = this.scale;
        this.hasPhysics = canCollide;
        this.spriteSet = spriteSet;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return ModRenderType.PARTICLE_LAYER_TRANSLUCENT_NO_DEPTH;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        int i = super.getLightCoords(partialTick);
        if (emissive) {
            int k = i >> 16 & 255;
            return 240 | k << 16;
        } else {
            return i;
        }
    }

    @Override
    public float getQuadSize(float partialTicks) {
        return this.particleScale * 0.1F;
    }

    @Override
    public void tick() {
        prevRed = red;
        prevGreen = green;
        prevBlue = blue;
        prevAlpha = alpha;
        prevScale = scale;
        rotation.setPrevValues();
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        prevMotionX = xd;
        prevMotionY = yd;
        prevMotionZ = zd;

        for (ParticleComponent component : components) {
            component.preUpdate(this);
        }

        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            if (spriteSet != null) {
                this.setSpriteFromAge(spriteSet);
            }
        }

        updatePosition();

        for (ParticleComponent component : components) {
            component.postUpdate(this);
        }

        if (ribbon != null) {
            ribbon.setPos(x, y, z);
            ribbon.positions[0] = new Vec3(x, y, z);
            ribbon.prevPositions[0] = getPrevPos();
        }
    }

    protected void updatePosition() {
        this.move(this.xd, this.yd, this.zd);

        if (this.onGround && hasPhysics) {
            this.xd *= 0.699999988079071D;
            this.zd *= 0.699999988079071D;
        }

        this.xd *= airDiffusionSpeed;
        this.yd *= airDiffusionSpeed;
        this.zd *= airDiffusionSpeed;
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera renderInfo, float partialTicks) {
        alpha = prevAlpha + (alpha - prevAlpha) * partialTicks;
        if (alpha < 0.01F) alpha = 0.01F;
        rCol = prevRed + (red - prevRed) * partialTicks;
        gCol = prevGreen + (green - prevGreen) * partialTicks;
        bCol = prevBlue + (blue - prevBlue) * partialTicks;
        particleScale = prevScale + (scale - prevScale) * partialTicks;

        for (ParticleComponent component : components) {
            component.preRender(this, renderInfo, partialTicks);
        }

        // 同步到 SingleQuadParticle 父类透明度字段，防止子类同名 alpha 遮蔽导致渲染透明度恒为 1
        super.setAlpha(Mth.clamp(this.alpha, 0.01F, 1.0F));

        Quaternionf quaternion = new Quaternionf();
        if (rotation instanceof ParticleRotation.FaceCamera faceCameraRot) {
            if (faceCameraRot.faceCameraAngle == 0.0F && faceCameraRot.prevFaceCameraAngle == 0.0F) {
                quaternion.set(renderInfo.rotation());
            } else {
                quaternion.set(renderInfo.rotation());
                quaternion.rotateZ(Mth.lerp(partialTicks, faceCameraRot.prevFaceCameraAngle, faceCameraRot.faceCameraAngle));
            }
        } else if (rotation instanceof ParticleRotation.EulerAngles eulerRot) {
            float rotX = eulerRot.prevPitch + (eulerRot.pitch - eulerRot.prevPitch) * partialTicks;
            float rotY = eulerRot.prevYaw + (eulerRot.yaw - eulerRot.prevYaw) * partialTicks;
            float rotZ = eulerRot.prevRoll + (eulerRot.roll - eulerRot.prevRoll) * partialTicks;
            Quaternionf quatX = ModMathUtils.rotationXYZ(rotX, 0, 0, false);
            Quaternionf quatY = ModMathUtils.rotationXYZ(0, rotY, 0, false);
            Quaternionf quatZ = ModMathUtils.rotationXYZ(0, 0, rotZ, false);
            quaternion.mul(quatZ);
            quaternion.mul(quatY);
            quaternion.mul(quatX);
        } else if (rotation instanceof ParticleRotation.OrientVector orientRot) {
            double ox = orientRot.prevOrientation.x + (orientRot.orientation.x - orientRot.prevOrientation.x) * partialTicks;
            double oy = orientRot.prevOrientation.y + (orientRot.orientation.y - orientRot.prevOrientation.y) * partialTicks;
            double oz = orientRot.prevOrientation.z + (orientRot.orientation.z - orientRot.prevOrientation.z) * partialTicks;
            float pitch = (float) Math.asin(-oy);
            float yaw = (float) Mth.atan2(ox, oz);
            Quaternionf quatX = ModMathUtils.rotationXYZ(pitch, 0, 0, false);
            Quaternionf quatY = ModMathUtils.rotationXYZ(0, yaw, 0, false);
            quaternion.mul(quatY);
            quaternion.mul(quatX);
        } else if (rotation instanceof ParticleRotation.FaceCameraVertical vertical) {
            double px = Mth.lerp(partialTicks, this.xo, this.x);
            double py = Mth.lerp(partialTicks, this.yo, this.y);
            double pz = Mth.lerp(partialTicks, this.zo, this.z);
            Vec3 vec3 = new Vec3(px, py, pz);
            quaternion = vertical.getRotation(renderInfo, vec3);
        }

        this.extractRotatedQuad(state, renderInfo, quaternion, partialTicks);
    }

    public float getAge() {
        return age;
    }

    public double getPosX() {
        return x;
    }

    public void setPosX(double posX) {
        setPos(posX, this.y, this.z);
    }

    public double getPosY() {
        return y;
    }

    public void setPosY(double posY) {
        setPos(this.x, posY, this.z);
    }

    public double getPosZ() {
        return z;
    }

    public void setPosZ(double posZ) {
        setPos(this.x, this.y, posZ);
    }

    public double getMotionX() {
        return xd;
    }

    public void setMotionX(double motionX) {
        this.xd = motionX;
    }

    public double getMotionY() {
        return yd;
    }

    public void setMotionY(double motionY) {
        this.yd = motionY;
    }

    public double getMotionZ() {
        return zd;
    }

    public void setMotionZ(double motionZ) {
        this.zd = motionZ;
    }

    public Vec3 getPrevPos() {
        return new Vec3(xo, yo, zo);
    }

    public double getPrevPosX() {
        return xo;
    }

    public double getPrevPosY() {
        return yo;
    }

    public double getPrevPosZ() {
        return zo;
    }

    public Level getWorld() {
        return level;
    }

    public float getGravity() {
        return gravity;
    }

    public void setGravity(float gravity) {
        this.gravity = gravity;
    }

    public static class Factory implements ParticleProvider<AdvancedParticleData> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet sprite) {
            this.spriteSet = sprite;
        }

        @Override
        public Particle createParticle(AdvancedParticleData typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            boolean isAnimation = typeIn.isAnimation();
            TextureAtlasSprite initialSprite = isAnimation ? spriteSet.first() : spriteSet.get(random);
            AdvancedParticleBase particle = new AdvancedParticleBase(
                    worldIn, x, y, z, xSpeed, ySpeed, zSpeed,
                    typeIn.getRotation(), typeIn.getScale(),
                    typeIn.getRed(), typeIn.getGreen(), typeIn.getBlue(), typeIn.getAlpha(),
                    typeIn.getAirDiffusionSpeed(), typeIn.getDuration(),
                    typeIn.isEmissive(), typeIn.getCanCollide(),
                    typeIn.getComponents(), isAnimation ? spriteSet : null, initialSprite
            );
            if (isAnimation) {
                particle.setSpriteFromAge(spriteSet);
            }
            particle.setColor((float) typeIn.getRed(), (float) typeIn.getGreen(), (float) typeIn.getBlue());
            return particle;
        }
    }

    public static AdvancedParticleData createParticleData(ParticleType<AdvancedParticleData> particle, ParticleRotation rotation,
                                                          double scale, double r, double g, double b, double a, double airDiffusionSpeed,
                                                          double duration, boolean emissive, boolean canCollide, ParticleComponent[] components, boolean isAnimation) {
        return new AdvancedParticleData(particle, rotation, scale, r, g, b, a, airDiffusionSpeed, duration, emissive, canCollide, components, isAnimation);
    }

    public static void spawnParticle(Level level, ParticleType<AdvancedParticleData> particle, double x, double y, double z, double motionX, double motionY, double motionZ, boolean faceCamera, double yaw, double pitch, double roll, double faceCameraAngle, double scale, double r, double g, double b, double a, double airDiffusionSpeed, double duration, boolean emissive, boolean canCollide, boolean isAnimation, ParticleComponent[] components) {
        ParticleRotation rotation = faceCamera ? new ParticleRotation.FaceCamera((float) faceCameraAngle) : new ParticleRotation.EulerAngles((float) yaw, (float) pitch, (float) roll);
        AdvancedParticleData data = createParticleData(particle, rotation, scale, r, g, b, a, airDiffusionSpeed, duration,
                emissive, canCollide, components, isAnimation);
        level.addParticle(data, x, y, z, motionX, motionY, motionZ);
    }

    public static void spawnCustomRotationParticle(Level level, ParticleType<AdvancedParticleData> particle, double x, double y, double z, double motionX, double motionY, double motionZ, ParticleRotation rotation, double scale, double r, double g, double b, double a, double airDiffusionSpeed, double duration, boolean emissive, boolean canCollide, ParticleComponent[] components, boolean isAnimation) {
        AdvancedParticleData data = createParticleData(particle, rotation, scale, r, g, b, a, airDiffusionSpeed, duration,
                emissive, canCollide, components, isAnimation);
        level.addParticle(data, x, y, z, motionX, motionY, motionZ);
    }

    public static void spawnEmptyComponentParticle(Level level, ParticleType<AdvancedParticleData> particle, double x, double y, double z, double motionX, double motionY, double motionZ, boolean faceCamera, double yaw, double pitch, double roll, double faceCameraAngle, double scale, double r, double g, double b, double a, double airDiffusionSpeed, double duration, boolean emissive, boolean canCollide, boolean isAnimation) {
        spawnParticle(level, particle, x, y, z, motionX, motionY, motionZ, faceCamera, yaw, pitch, roll, faceCameraAngle, scale, r, g, b, a,
                airDiffusionSpeed, duration, emissive, canCollide, isAnimation, new ParticleComponent[]{});
    }
}
