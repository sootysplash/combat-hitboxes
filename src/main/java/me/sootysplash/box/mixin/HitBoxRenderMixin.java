package me.sootysplash.box.mixin;

import com.mojang.blaze3d.vertex.*;
import me.sootysplash.box.Config;
import me.sootysplash.box.Main;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

//? if >= 1.21.11 {
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
//?} else {
/*import org.lwjgl.opengl.GL11;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.client.renderer.MultiBufferSource;
import me.sootysplash.box.EntityRenderStateAccessor;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
*///?}

//? if >=1.21.5 <1.21.11 {
/*import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
*///?}

// so the trigger and drawing implementation is version dependent, logic is version agnostic

//? if >= 1.21.11 {
@Mixin(net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer.class)
//?} elif >= 1.21.9 {
/*@Mixin(net.minecraft.client.renderer.feature.HitboxFeatureRenderer.class)
*///?} elif >= 1.19.3 {
/*@Mixin(net.minecraft.client.renderer.entity.EntityRenderDispatcher.class)
*///? }
public abstract class HitBoxRenderMixin {

    @Unique private static final Color argbDragonColor = new Color(1.0F, 0.25F, 1.0F, 0.0F);
    @Unique private static Entity renderEntity;
    @Unique private static Vec3 renderEntityPos;
    @Unique private static float tickProgress;

    //? if < 1.21.11 {
    /*@Unique private static PoseStack matrixStack;
    @Unique private static VertexConsumer vConsumer;
    *///?}

    //? if >= 1.21.11 {

    @Inject(method = "showHitboxes", at = @At("HEAD"), cancellable = true)
    private void hitBoxHook2111(Entity entity, float tickDelta, boolean inLocalServer, CallbackInfo ci) {
        if (inLocalServer) {// they want to debug, let them
            return;
        }
        renderEntity = entity;
        tickProgress = tickDelta;
        onDrawHitbox(ci);
    }

    //?} elif >= 1.21.9 {

    /*@org.spongepowered.asm.mixin.injection.ModifyVariable(method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/HitboxFeatureRenderer;renderHitboxesAndViewVector(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/state/HitboxesRenderState;Lcom/mojang/blaze3d/vertex/VertexConsumer;F)V"
            ), argsOnly = false, index = 4)
    private net.minecraft.client.renderer.SubmitNodeStorage.HitboxSubmit dataHook219(net.minecraft.client.renderer.SubmitNodeStorage.HitboxSubmit value) {
        renderEntity = ((EntityRenderStateAccessor) value.entityRenderState()).getEntityOverride_combat_hitboxes();
        return value;
    }

    @Inject(method = "renderHitboxesAndViewVector",
            at = @At("HEAD"), cancellable = true)
    private static void hitBoxHook219(PoseStack poseStack, HitboxesRenderState hitboxesRenderState, VertexConsumer vertexConsumer, float f, CallbackInfo ci) {
        matrixStack = poseStack;
        tickProgress = Main.mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        onDrawHitbox(ci);
    }

    *///?} elif >= 1.21.5 {

    /*@Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/EntityRenderer;)V",
            at = @At("HEAD"))
    private void dataHook215(EntityRenderState entityRenderState,
                             double d, double e, double f, PoseStack poseStack,
                             MultiBufferSource multiBufferSource, int i,
                             EntityRenderer<?, ?> entityRenderer, CallbackInfo ci) {
        matrixStack = poseStack;
        renderEntity = ((EntityRenderStateAccessor) entityRenderState).getEntityOverride_combat_hitboxes();
    }

    @Inject(method = "renderHitboxes",
            at = @At("HEAD"), cancellable = true)
    private static void hitBoxHook215(CallbackInfo ci) {
        tickProgress = Main.mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        onDrawHitbox(ci);
    }

    *///?} elif >= 1.21.2 {

    /*@Inject(method = "render(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/EntityRenderer;)V",
            at = @At("HEAD"))
    private void dataHook212(Entity entity, double d, double e, double f, float tickDelta, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, EntityRenderer<?, ?> entityRenderer, CallbackInfo ci) {
        matrixStack = poseStack;
        tickProgress = tickDelta;
        renderEntity = entity;
    }

    @Inject(method = "renderHitbox",
            at = @At("HEAD"), cancellable = true)
    private static void hitBoxHook212(CallbackInfo ci) {
        onDrawHitbox(ci);
    }

    *///?} elif >= 1.20 {

    /*@Inject(method = "render",
            at = @At("HEAD"))
    private void dataHook192(Entity entity, double d, double e, double f, float g, float tickDelta, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, CallbackInfo ci) {
        renderEntity = entity;
        tickProgress = tickDelta;
        matrixStack = poseStack;
    }

    @Inject(method = "renderHitbox",
            at = @At("HEAD"), cancellable = true)
    private static void hitBoxHook192(CallbackInfo ci) {
        onDrawHitbox(ci);
    }

    *///?}

    @Unique
    private static void onDrawHitbox(CallbackInfo ci) {
        Config config = Config.getInstance();
        if (!config.enabled) {
            return;
        }
        ci.cancel();
        Entity entity = renderEntity;
        if (config.hideFireworks && entity instanceof FireworkRocketEntity) {
            return;
        }
        if (config.hideItems && entity instanceof ItemEntity) {
            return;
        }

        float lineWidth = Main.mc.player != null && Main.mc.player.distanceTo(entity) > config.distFor2 ? config.line2 : config.line1;

        //? if < 1.21.11 {
        /*Main.lineWidth = lineWidth;
        vConsumer =
                Main.mc.renderBuffers().bufferSource()
                .getBuffer(RenderType.lines());
        *///?}

        renderHitbox(lineWidth, entity, tickProgress, config);

        //? if < 1.21.11 {
        /*GL11.glEnable(GL11.GL_LINE_SMOOTH);

        Main.mc.renderBuffers().bufferSource().endBatch(RenderType.LINES);

        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        Main.lineWidth = Main.getVanillaWidth();
        *///?}
    }

    @Unique
    private static void addLine(Vec3 start, Vec3 end, Color c, float strokeWidth) {
        Vector3f endDelta = end.subtract(start).toVector3f();
        //? if >= 1.21.11 {
        Gizmos.line(start, end, c.getRGB(), strokeWidth);
        //?} else {
        /*PoseStack.Pose pose = matrixStack.last();
        // the matrix is offset by the entity position in this version
        start = start.subtract(renderEntityPos);
        end = end.subtract(renderEntityPos);
        *///?}

        //? if <1.21.11 {
        /*//? if >=1.21 {
        vConsumer.addVertex(pose, start.toVector3f()).setColor(c.getRGB()).setNormal(pose, endDelta.x, endDelta.y, endDelta.z);
        vConsumer.addVertex(pose, end.toVector3f()).setColor(c.getRGB()).setNormal(pose, endDelta.x, endDelta.y, endDelta.z);
        //?} elif >= 1.20.5 {
        /^vConsumer.vertex(pose, (float) start.x, (float) start.y, (float) start.z)
                .color(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()).normal(pose, endDelta.x, endDelta.y, endDelta.z).endVertex();
        vConsumer.vertex(pose, (float) end.x, (float) end.y, (float) end.z)
                .color(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()).normal(pose, endDelta.x, endDelta.y, endDelta.z).endVertex();
        ^///?} else {
        /^Matrix4f mat = pose.pose();
        Matrix3f norm = pose.normal();
        vConsumer.vertex(mat, (float) start.x, (float) start.y, (float) start.z)
                .color(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()).normal(norm, endDelta.x, endDelta.y, endDelta.z).endVertex();
        vConsumer.vertex(mat, (float) end.x, (float) end.y, (float) end.z)
                .color(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()).normal(norm, endDelta.x, endDelta.y, endDelta.z).endVertex();
        ^///?}
        *///?}


    }

    /// implementations from {@link net.minecraft.gizmos.CuboidGizmo} and {@link net.minecraft.gizmos.ArrowGizmo}
    @Unique
    private static void addCuboid(AABB aabb, Color color, float strokeWidth) {
        double x0 = aabb.minX;
        double y0 = aabb.minY;
        double z0 = aabb.minZ;
        double x1 = aabb.maxX;
        double y1 = aabb.maxY;
        double z1 = aabb.maxZ;
        // we don't use fill
        /*if (hasFill()) {
            int color = multipliedFill(alphaMultiplier);
            addQuad(new Vec3(x1, y0, z0), new Vec3(x1, y1, z0), new Vec3(x1, y1, z1), new Vec3(x1, y0, z1), color);
            addQuad(new Vec3(x0, y0, z0), new Vec3(x0, y0, z1), new Vec3(x0, y1, z1), new Vec3(x0, y1, z0), color);
            addQuad(new Vec3(x0, y0, z0), new Vec3(x0, y1, z0), new Vec3(x1, y1, z0), new Vec3(x1, y0, z0), color);
            addQuad(new Vec3(x0, y0, z1), new Vec3(x1, y0, z1), new Vec3(x1, y1, z1), new Vec3(x0, y1, z1), color);
            addQuad(new Vec3(x0, y1, z0), new Vec3(x0, y1, z1), new Vec3(x1, y1, z1), new Vec3(x1, y1, z0), color);
            addQuad(new Vec3(x0, y0, z0), new Vec3(x1, y0, z0), new Vec3(x1, y0, z1), new Vec3(x0, y0, z1), color);
        }

        if (hasStroke()) {*/
//            int color = multipliedStroke(alphaMultiplier);
            addLine(new Vec3(x0, y0, z0), new Vec3(x1, y0, z0), /*this.coloredCornerStroke ? ARGB.multiply(color, -34953) : */color, strokeWidth);
            addLine(new Vec3(x0, y0, z0), new Vec3(x0, y1, z0), /*this.coloredCornerStroke ? ARGB.multiply(color, -8913033) : */color, strokeWidth);
            addLine(new Vec3(x0, y0, z0), new Vec3(x0, y0, z1), /*this.coloredCornerStroke ? ARGB.multiply(color, -8947713) : */color, strokeWidth);
            addLine(new Vec3(x1, y0, z0), new Vec3(x1, y1, z0), color, strokeWidth);
            addLine(new Vec3(x1, y1, z0), new Vec3(x0, y1, z0), color, strokeWidth);
            addLine(new Vec3(x0, y1, z0), new Vec3(x0, y1, z1), color, strokeWidth);
            addLine(new Vec3(x0, y1, z1), new Vec3(x0, y0, z1), color, strokeWidth);
            addLine(new Vec3(x0, y0, z1), new Vec3(x1, y0, z1), color, strokeWidth);
            addLine(new Vec3(x1, y0, z1), new Vec3(x1, y0, z0), color, strokeWidth);
            addLine(new Vec3(x0, y1, z1), new Vec3(x1, y1, z1), color, strokeWidth);
            addLine(new Vec3(x1, y0, z1), new Vec3(x1, y1, z1), color, strokeWidth);
            addLine(new Vec3(x1, y1, z0), new Vec3(x1, y1, z1), color, strokeWidth);
//        }
    }

    @Unique
    private static void addArrow(Vec3 start, Vec3 end, Color color, float width) {
        addLine(start, end, color, width);
        Quaternionf quaternionf = (new Quaternionf()).rotationTo(new Vector3f(1.0F, 0.0F, 0.0F), end.subtract(start).toVector3f().normalize());
        // Mth.clamp()'s descriptor changed in 26.4?
        float g = (float) Math.clamp(end.distanceTo(start) * (double) 0.1F, 0.1F, 1.0F);
        Vector3f[] vector3fs = new Vector3f[]{quaternionf.transform(-g, g, 0.0F, new Vector3f()), quaternionf.transform(-g, 0.0F, g, new Vector3f()), quaternionf.transform(-g, -g, 0.0F, new Vector3f()), quaternionf.transform(-g, 0.0F, -g, new Vector3f())};

        for (Vector3f vector3f : vector3fs) {
            addLine(end.add(vector3f.x, vector3f.y, vector3f.z), end, color, width);
        }
    }

    @Unique
    private static void renderHitbox(float lineWidth, Entity entity, float tickProgress, Config config) {
        Vec3 vec3d = entity.position();
        Vec3 vec3d2 = renderEntityPos = entity.getPosition(tickProgress);
        Vec3 vec3d3 = vec3d2.subtract(vec3d);
        Color outer = entity instanceof LivingEntity le && le.hurtTime != 0 && config.hitBoxHurt ?
                new Color(config.hurtBoxColor, true) :
                (config.changeTargetColor && Main.mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() == entity ?
                        new Color(config.targetBoxColor, true) :
                        new Color(config.hitBoxColor, true));
        if (config.outlineEnabled) {
            addCuboid(entity.getBoundingBox().move(vec3d3), new Color(config.outlineColor, true), lineWidth * config.outlineMultiplier);
        }
        addCuboid(entity.getBoundingBox().move(vec3d3), outer, lineWidth);
//        Gizmos.point(vec3d2, i, 2.0F); // does nothing?
        Entity entity2 = entity.getVehicle();
        if (entity2 != null && config.ridingPos) {
            float f = Math.min(entity2.getBbWidth(), entity.getBbWidth()) / 2.0F;
            float g = 0.0625F;
            // getPassengerRidingPosition in >=1.20.2
            Vec3 vec3d4 = Vec3.ZERO;
            //? if >=1.20.5 {
            vec3d4 = entity2.getPassengerRidingPosition(entity).add(vec3d3);
            //?} else {
            /*vec3d4 = entity2.getPosition(tickProgress).add(0, entity2.getBbHeight(), 0);
             *///?}
            addCuboid(new AABB(vec3d4.x - f, vec3d4.y, vec3d4.z - f, vec3d4.x + f, vec3d4.y + g, vec3d4.z + f), new Color(config.ridingColor, true), lineWidth);
        }

        if (entity instanceof LivingEntity && config.renderEyeHeight) {
            AABB box = entity.getBoundingBox().move(vec3d3);
            float g = 0.01F;
            addCuboid(
                    new AABB(box.minX, box.minY + entity.getEyeHeight() - g, box.minZ, box.maxX, box.minY + entity.getEyeHeight() + g, box.maxZ),
                    new Color(config.eyeColor, true), lineWidth
            );
        }

        if (entity instanceof EnderDragon enderDragonEntity) {
            for (EnderDragonPart enderDragonPart : enderDragonEntity.getSubEntities()) {
                Vec3 vec3d5 = enderDragonPart.position();
                Vec3 vec3d6 = enderDragonPart.getPosition(tickProgress);
                Vec3 vec3d7 = vec3d6.subtract(vec3d5);
                addCuboid(enderDragonPart.getBoundingBox().move(vec3d7), argbDragonColor, lineWidth);
            }
        }

        Vec3 vec3d8 = vec3d2.add(0.0, entity.getEyeHeight(), 0.0);
        Vec3 vec3d9 = entity.getViewVector(tickProgress);
        if (config.renderLookDir) {
            Color lookDirColor = new Color(config.lookColor, true);
            if (config.lineLookDir) {
                addLine(vec3d8, vec3d8.add(vec3d9.scale(2.0)), lookDirColor, lineWidth);
            } else {
                addArrow(vec3d8, vec3d8.add(vec3d9.scale(2.0)), lookDirColor, lineWidth);
            }
        }
    }
}
