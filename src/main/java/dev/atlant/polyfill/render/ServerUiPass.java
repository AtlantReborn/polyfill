package dev.atlant.polyfill.render;

//? if >=1.21.6
import com.mojang.blaze3d.buffers.GpuBufferSlice;
//? if >=1.21.2
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.compat.FlashbackCompat;
import dev.atlant.polyfill.compat.IrisCompat;
//? if <1.21.9
//import dev.atlant.polyfill.mixin.LevelRendererInvoker;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
/*import net.minecraft.client.renderer.ProjectionMatrixBuffer;
*///?} elif >=1.21.6 {
import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
//?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

public final class ServerUiPass {

    //? if >=1.21.9 {
    private static final List<EntityRenderState> CAPTURED = new ArrayList<>();
    private static CameraRenderState camera;
    //?} else {
    /*private static final List<Captured> CAPTURED = new ArrayList<>();
    private static double cameraX;
    private static double cameraY;
    private static double cameraZ;
    private static Entity hudOwner;

    private record Captured(Entity entity, float partialTick) {
    }
    *///?}

    private static final Matrix4f VIEW = new Matrix4f();
    private static final Matrix4f PROJECTION = new Matrix4f();

    private ServerUiPass() {
    }

    //? if >=1.21.9 {
    public static boolean skipsShadow(EntityRenderState state) {
        return PolyfillMod.active() && IrisCompat.shadowPass() && ServerUi.kind(state) != DisplayKind.NONE;
    }
    //?} else {
    /*public static boolean skipsShadow(Entity entity, float partialTick) {
        return PolyfillMod.active() && IrisCompat.shadowPass() && ServerUi.kind(entity, partialTick) != DisplayKind.NONE;
    }
    *///?}

    private static void splitMatrices(Matrix4fc projection, Matrix4fc modelView, Matrix4fc rotation) {
        VIEW.set(rotation);
        PROJECTION.set(projection).mul(modelView).mul(new Matrix4f(rotation).invert());
    }

    private static float partialTick(Entity entity) {
        Minecraft client = Minecraft.getInstance();
        //? if >=1.21.2 {
        DeltaTracker time = client.getDeltaTracker();
        //?} else {
        /*DeltaTracker time = client.getTimer();
        *///?}
        return time.getGameTimeDeltaPartialTick(!client.level.tickRateManager().isEntityFrozen(entity));
    }

    //? if <26.1 {
    private static final Matrix4f WORLD_PROJECTION = new Matrix4f();
    private static final Matrix4f WORLD_VIEW = new Matrix4f();

    public static void rememberMatrices(Matrix4fc view, Matrix4fc projection) {
        WORLD_VIEW.set(view);
        WORLD_PROJECTION.set(projection);
    }
    //?}

    //? if >=1.21.9 {
    public static void capture(LevelRenderState level) {
        CAPTURED.clear();
        if (FlashbackCompat.hidesServerUi()) {
            level.entityRenderStates.removeIf(state -> DisplayKind.onScreen(ServerUi.kind(state)));
        }
        Entity owner = FlashbackCompat.hudOwner();
        if (owner != null) {
            level.entityRenderStates.removeIf(state -> ServerUi.kind(state) == DisplayKind.HUD);
        }
        if (PolyfillMod.active()) {
            level.entityRenderStates.removeIf(state -> ServerUi.kind(state) != DisplayKind.NONE && CAPTURED.add(state));
        }
        camera = level.cameraRenderState;
        if (owner != null) {
            captureHud(owner);
        }
        if (CAPTURED.isEmpty()) {
            return;
        }
        //? if >=26.1 {
        /*Matrix4fc projection = camera.projectionMatrix;
        *///?} else {
        Matrix4fc projection = WORLD_PROJECTION;
        //?}
        splitMatrices(projection, RenderSystem.getModelViewStack(),
                new Matrix4f().rotation(camera.orientation.conjugate(new Quaternionf())));
    }

    private static void captureHud(Entity owner) {
        Minecraft client = Minecraft.getInstance();
        Vec3 shift = camera.pos.subtract(owner.getEyePosition(partialTick(owner)));
        for (Entity entity : client.level.entitiesForRendering()) {
            float partialTick = partialTick(entity);
            if (ServerUi.kind(entity, partialTick) != DisplayKind.HUD) {
                continue;
            }
            EntityRenderState state = client.getEntityRenderDispatcher().extractEntity(entity, partialTick);
            state.x += shift.x;
            state.y += shift.y;
            state.z += shift.z;
            CAPTURED.add(state);
        }
    }

    private static void render(Minecraft client) {
        SubmitNodeCollector nodes = client.gameRenderer.getSubmitNodeStorage();
        PoseStack poseStack = new PoseStack();
        for (EntityRenderState state : CAPTURED) {
            state.outlineColor = 0;
            client.getEntityRenderDispatcher().submit(state, camera,
                    state.x - camera.pos.x(), state.y - camera.pos.y(), state.z - camera.pos.z(), poseStack, nodes);
        }
        client.gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
        client.renderBuffers().bufferSource().endBatch();
    }

    private static boolean nothingToDraw() {
        return CAPTURED.isEmpty();
    }
    //?} else {
    /*public static boolean capture(Entity entity, double x, double y, double z, float partialTick) {
        if (!PolyfillMod.watching()) {
            return false;
        }
        int kind = ServerUi.kind(entity, partialTick);
        if (kind == DisplayKind.NONE) {
            return false;
        }
        if (DisplayKind.onScreen(kind) && FlashbackCompat.hidesServerUi()) {
            return true;
        }
        if (kind == DisplayKind.HUD && FlashbackCompat.hudOwner() != null) {
            return true;
        }
        if (!PolyfillMod.active()) {
            return false;
        }
        CAPTURED.add(new Captured(entity, partialTick));
        cameraX = x;
        cameraY = y;
        cameraZ = z;
        splitMatrices(worldProjection(), RenderSystem.getModelViewStack(), new Matrix4f().rotation(
                Minecraft.getInstance().gameRenderer.getMainCamera().rotation().conjugate(new Quaternionf())));
        return true;
    }

    private static void render(Minecraft client) {
        PoseStack poseStack = new PoseStack();
        MultiBufferSource.BufferSource buffers = client.renderBuffers().bufferSource();
        for (Captured captured : CAPTURED) {
            ((LevelRendererInvoker) client.levelRenderer).polyfill$renderEntity(captured.entity(),
                    cameraX, cameraY, cameraZ, captured.partialTick(), poseStack, buffers);
        }
        if (hudOwner != null) {
            Vec3 eye = hudOwner.getEyePosition(partialTick(hudOwner));
            for (Entity entity : client.level.entitiesForRendering()) {
                float partialTick = partialTick(entity);
                if (ServerUi.kind(entity, partialTick) == DisplayKind.HUD) {
                    ((LevelRendererInvoker) client.levelRenderer).polyfill$renderEntity(entity,
                            eye.x, eye.y, eye.z, partialTick, poseStack, buffers);
                }
            }
            hudOwner = null;
        }
        buffers.endBatch();
    }

    private static boolean nothingToDraw() {
        hudOwner = FlashbackCompat.hudOwner();
        if (hudOwner != null) {
            splitMatrices(WORLD_PROJECTION, WORLD_VIEW, new Matrix4f().rotation(
                    Minecraft.getInstance().gameRenderer.getMainCamera().rotation().conjugate(new Quaternionf())));
        }
        return CAPTURED.isEmpty() && hudOwner == null;
    }
    *///?}

    //? if >=1.21.6 {
    //? if >=26.1 {
    /*public static void draw(ProjectionMatrixBuffer projection, GpuBufferSlice worldFog) {
    *///?} else {
    public static void draw(PerspectiveProjectionMatrixBuffer projection, GpuBufferSlice worldFog) {
    //?}
        if (nothingToDraw()) {
            return;
        }
        GpuBufferSlice fog = RenderSystem.getShaderFog();
        RenderSystem.setShaderFog(worldFog);
        RenderSystem.setProjectionMatrix(projection.getBuffer(PROJECTION), ProjectionType.PERSPECTIVE);
        RenderSystem.getModelViewStack().pushMatrix().set(VIEW);
        render(Minecraft.getInstance());
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.setShaderFog(fog);
        CAPTURED.clear();
    }
    //?} else {
    /*public static void draw() {
        if (nothingToDraw()) {
            return;
        }
        enableDepthWrite();
        RenderSystem.backupProjectionMatrix();
        setProjection();
        RenderSystem.getModelViewStack().pushMatrix().set(VIEW);
        applyModelView();
        render(Minecraft.getInstance());
        RenderSystem.getModelViewStack().popMatrix();
        applyModelView();
        RenderSystem.restoreProjectionMatrix();
        CAPTURED.clear();
    }
    *///?}

    //? if >=1.21.6 && <1.21.9 {
    /*private static Matrix4fc worldProjection() {
        return WORLD_PROJECTION;
    }
    *///?} elif <1.21.6 {
    /*private static Matrix4fc worldProjection() {
        return RenderSystem.getProjectionMatrix();
    }
    *///?}

    //? if >=1.21.5 && <1.21.6 {
    /*private static void enableDepthWrite() {
    }
    *///?} elif <1.21.5 {
    /*private static void enableDepthWrite() {
        RenderSystem.depthMask(true);
    }
    *///?}

    //? if >=1.21.2 && <1.21.6 {
    /*private static void setProjection() {
        RenderSystem.setProjectionMatrix(PROJECTION, ProjectionType.PERSPECTIVE);
    }

    private static void applyModelView() {
    }
    *///?} elif <1.21.2 {
    /*private static void setProjection() {
        RenderSystem.setProjectionMatrix(PROJECTION, com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
    }

    private static void applyModelView() {
        RenderSystem.applyModelViewMatrix();
    }
    *///?}
}
