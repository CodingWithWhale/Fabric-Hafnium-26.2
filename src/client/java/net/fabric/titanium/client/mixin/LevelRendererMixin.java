package net.fabric.titanium.client.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.rendering.culling.TitaniumFrustum;
import net.fabric.titanium.rendering.lighting.LightmapCache;
import net.fabric.titanium.rendering.lighting.SkyColorCache;
import net.fabric.titanium.diagnostics.ProfilerOverlay;
import net.fabric.titanium.diagnostics.FPSOverlay;
import net.fabric.titanium.diagnostics.BenchmarkMode;
import net.fabric.titanium.rendering.frame.AdaptiveRenderDistance;
import net.fabric.titanium.rendering.chunk.CompileBudgetTracker;
import net.fabric.titanium.rendering.particle.ParticleSpawnLimiter;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.joml.Matrix4fc;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Inject(at = @At("HEAD"), method = "render")
    private void titanium$onRender(GraphicsResourceAllocator allocator, DeltaTracker deltaTracker,
                                    boolean renderBlockOutline, CameraRenderState cameraState,
                                    Matrix4fc viewProjection, GpuBufferSlice bufferSlice,
                                    Vector4f frustumDistance, boolean isSpectator, CallbackInfo ci) {
        TitaniumFrustum.get().update(viewProjection);
        TitaniumClientState.get().update();

        double frameTimeMs = deltaTracker.getGameTimeDeltaPartialTick(true) * 50.0;
        ProfilerOverlay.get().updateFrameTime(frameTimeMs);
        FPSOverlay.get().update(frameTimeMs);
        BenchmarkMode.get().recordFrame(frameTimeMs);
        AdaptiveRenderDistance.get().updateFrameTime(frameTimeMs);
        CompileBudgetTracker.get().beginFrame();
        CompileBudgetTracker.get().updateFrameTime(frameTimeMs);
        ParticleSpawnLimiter.get().beginFrame();
    }

    @Inject(at = @At("HEAD"), method = "resetLevelRenderData")
    private void titanium$onResetLevelRenderData(CallbackInfo ci) {
        LightmapCache.get().invalidate();
        SkyColorCache.get().invalidate();
    }

    @Inject(at = @At("HEAD"), method = "submitEntities")
    private void titanium$filterEntities(PoseStack poseStack, LevelRenderState levelRenderState,
                                          SubmitNodeCollector submitNodeCollector,
                                          CallbackInfo ci) {
        if (!TiOptions.ENTITY_CULLING.getValue() && !TiOptions.BLOCK_ENTITY_CULLING.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        double camX = state.camX();
        double camY = state.camY();
        double camZ = state.camZ();

        double maxDistSq = TiOptions.ENTITY_CULL_DISTANCE.getValue();
        maxDistSq *= maxDistSq;
        double yThreshold = TiOptions.Y_LEVEL_ENTITY_CULLING.getValue() ? TiOptions.Y_LEVEL_THRESHOLD.getValue() : Double.MAX_VALUE;

        List<EntityRenderState> entityStates = levelRenderState.entityRenderStates;
        int size = entityStates.size();
        int write = 0;
        for (int read = 0; read < size; read++) {
            EntityRenderState state1 = entityStates.get(read);
            if (state1 == null) continue;

            double dx = state1.x - camX;
            double dy = state1.y - camY;
            double dz = state1.z - camZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq <= maxDistSq && Math.abs(dy) <= yThreshold) {
                entityStates.set(write++, state1);
            }
        }
        if (write < size) {
            entityStates.subList(write, size).clear();
        }
    }

    @Inject(at = @At("HEAD"), method = "submitBlockEntities")
    private void titanium$filterBlockEntities(PoseStack poseStack, LevelRenderState levelRenderState,
                                               SubmitNodeCollector submitNodeCollector,
                                               CallbackInfo ci) {
        if (!TiOptions.BLOCK_ENTITY_CULLING.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        double camX = state.camX();
        double camY = state.camY();
        double camZ = state.camZ();

        double maxDistSq = TiOptions.ENTITY_CULL_DISTANCE.getValue() * 0.75;
        maxDistSq *= maxDistSq;

        List<BlockEntityRenderState> beStates = levelRenderState.blockEntityRenderStates;
        int size = beStates.size();
        int write = 0;
        for (int read = 0; read < size; read++) {
            BlockEntityRenderState beState = beStates.get(read);
            if (beState == null || beState.blockPos == null) continue;

            double dx = beState.blockPos.getX() + 0.5 - camX;
            double dy = beState.blockPos.getY() + 0.5 - camY;
            double dz = beState.blockPos.getZ() + 0.5 - camZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq <= maxDistSq) {
                beStates.set(write++, beState);
            }
        }
        if (write < size) {
            beStates.subList(write, size).clear();
        }
    }
}
