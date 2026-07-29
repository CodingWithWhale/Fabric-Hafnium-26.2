package net.fabric.titanium.core.hardware;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL31;

public class HardwareDetector {
    private static GPUCapabilities capabilities;
    private static boolean detected;

    public static void detect() {
        if (detected) return;
        detected = true;

        try {
            GL.getCapabilities();
            String vendor = GL11.glGetString(GL11.GL_VENDOR);
            String renderer = GL11.glGetString(GL11.GL_RENDERER);
            String version = GL11.glGetString(GL11.GL_VERSION);

            int vramMB = detectVRAM();
            int maxTextureSize = GL11.glGetInteger(GL11.GL_MAX_TEXTURE_SIZE);
            int maxUniformBlockSize = GL31.glGetInteger(0x8A30);
            int maxComputeWorkGroupCount = 0;
            int maxComputeWorkGroupSize = 0;

            String extensions = GL11.glGetString(GL11.GL_EXTENSIONS);
            boolean hasMeshShader = extensions != null && extensions.contains("GL_NV_mesh_shader");
            boolean hasBindless = extensions != null && (extensions.contains("GL_NV_bindless_texture") ||
                    extensions.contains("GL_ARB_bindless_texture"));
            boolean hasComputeShaders = extensions != null && extensions.contains("GL_ARB_compute_shader");
            boolean hasMultiDrawIndirect = extensions != null && (extensions.contains("GL_ARB_multi_draw_indirect") ||
                    extensions.contains("GL_AMD_multi_draw_indirect"));
            boolean hasPersistentMapping = extensions != null && extensions.contains("GL_ARB_buffer_storage");
            boolean hasDSA = extensions != null && (extensions.contains("GL_ARB_direct_state_access") ||
                    extensions.contains("GL_EXT_direct_state_access"));
            boolean hasDrawIndirectCount = extensions != null && extensions.contains("GL_ARB_draw_indirect_count");
            boolean hasShaderDrawParameters = extensions != null && extensions.contains("GL_ARB_shader_draw_parameters");

            if (hasComputeShaders) {
                maxComputeWorkGroupSize = GL11.glGetInteger(0x91BE);
                maxComputeWorkGroupCount = GL11.glGetInteger(0x91BE + 1);
            }

            GPUVendor gpuVendor = GPUVendor.OTHER;
            String vendorLower = vendor != null ? vendor.toLowerCase() : "";
            String rendererLower = renderer != null ? renderer.toLowerCase() : "";
            if (vendorLower.contains("nvidia") || rendererLower.contains("nvidia") || rendererLower.contains("geforce") || rendererLower.contains("rtx") || rendererLower.contains("gtx")) {
                gpuVendor = GPUVendor.NVIDIA;
            } else if (vendorLower.contains("amd") || rendererLower.contains("amd") || rendererLower.contains("radeon")) {
                gpuVendor = GPUVendor.AMD;
            } else if (vendorLower.contains("intel") || rendererLower.contains("intel") || rendererLower.contains("iris")) {
                gpuVendor = GPUVendor.INTEL;
            } else if (vendorLower.contains("apple") || rendererLower.contains("apple")) {
                gpuVendor = GPUVendor.APPLE;
            }

            GPUPerformanceTier tier = classifyPerformance(gpuVendor, vramMB, renderer);

            capabilities = new GPUCapabilities(
                    gpuVendor, tier, vendor, renderer, version,
                    vramMB, maxTextureSize, maxUniformBlockSize,
                    hasMeshShader, hasBindless, hasComputeShaders,
                    hasMultiDrawIndirect, hasPersistentMapping, hasDSA,
                    hasDrawIndirectCount, hasShaderDrawParameters,
                    maxComputeWorkGroupCount, maxComputeWorkGroupSize,
                    Runtime.getRuntime().availableProcessors(),
                    detectSystemRAM()
            );
        } catch (Exception e) {
            capabilities = GPUCapabilities.fallback();
        }
    }

    private static int detectVRAM() {
        try {
            int totalMemory = GL11.glGetInteger(0x9048);
            int mb = totalMemory / 1024;
            return mb > 0 ? mb : 2048;
        } catch (Exception e) {
            return 2048;
        }
    }

    private static int detectSystemRAM() {
        return (int) (Runtime.getRuntime().maxMemory() / (1024 * 1024));
    }

    private static GPUPerformanceTier classifyPerformance(GPUVendor vendor, int vramMB, String renderer) {
        String r = renderer != null ? renderer.toLowerCase() : "";
        if (vramMB >= 8192 || r.contains("4090") || r.contains("4080") || r.contains("3090") || r.contains("7900")) {
            return GPUPerformanceTier.HIGH;
        }
        if (vramMB >= 4096 || r.contains("3070") || r.contains("3060") || r.contains("2070") || r.contains("6700") || r.contains("6600")) {
            return GPUPerformanceTier.MEDIUM;
        }
        if (vramMB >= 2048) {
            return GPUPerformanceTier.LOW;
        }
        return GPUPerformanceTier.VERY_LOW;
    }

    public static GPUCapabilities getCapabilities() {
        if (!detected) detect();
        return capabilities;
    }

    public static void applyOptimalDefaults() {
        if (!detected) detect();
        GPUCapabilities caps = capabilities;

        switch (caps.performanceTier()) {
            case HIGH -> {
                net.fabric.titanium.config.TiOptions.DEPTH_PREPASS.setValue(true);
                net.fabric.titanium.config.TiOptions.REVERSED_Z.setValue(true);
                net.fabric.titanium.config.TiOptions.ASYNC_OCCLUSION.setValue(true);
                net.fabric.titanium.config.TiOptions.SLOPE_REFINEMENT.setValue(true);
                net.fabric.titanium.config.TiOptions.PERSPECTIVE_VISIBILITY.setValue(true);
                net.fabric.titanium.config.TiOptions.PARTICLE_LOD.setValue(true);
                net.fabric.titanium.config.TiOptions.WATER_FACE_CULLING.setValue(true);
                net.fabric.titanium.config.TiOptions.FAST_LEAVES.setValue(true);
            }
            case MEDIUM -> {
                net.fabric.titanium.config.TiOptions.ASYNC_OCCLUSION.setValue(true);
                net.fabric.titanium.config.TiOptions.SLOPE_REFINEMENT.setValue(true);
                net.fabric.titanium.config.TiOptions.FAST_LEAVES.setValue(true);
            }
            case LOW -> {
                net.fabric.titanium.config.TiOptions.DEPTH_PREPASS.setValue(false);
                net.fabric.titanium.config.TiOptions.REVERSED_Z.setValue(false);
                net.fabric.titanium.config.TiOptions.ASYNC_OCCLUSION.setValue(false);
                net.fabric.titanium.config.TiOptions.SECTION_MESH_CACHING.setValue(true);
            }
            case VERY_LOW -> {
                net.fabric.titanium.config.TiOptions.DEPTH_PREPASS.setValue(false);
                net.fabric.titanium.config.TiOptions.REVERSED_Z.setValue(false);
                net.fabric.titanium.config.TiOptions.ASYNC_OCCLUSION.setValue(false);
                net.fabric.titanium.config.TiOptions.SLOPE_REFINEMENT.setValue(false);
                net.fabric.titanium.config.TiOptions.ENTITY_ANIMATION_LOD.setValue(true);
                net.fabric.titanium.config.TiOptions.PARTICLE_LOD.setValue(true);
                net.fabric.titanium.config.TiOptions.SHADOW_CULLING.setValue(true);
            }
        }

        if (caps.vendor() == GPUVendor.APPLE) {
            net.fabric.titanium.config.TiOptions.DEPTH_PREPASS.setValue(false);
            net.fabric.titanium.config.TiOptions.REVERSED_Z.setValue(false);
        }
    }
}
