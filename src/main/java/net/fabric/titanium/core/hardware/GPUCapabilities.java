package net.fabric.titanium.core.hardware;

public record GPUCapabilities(
        GPUVendor vendor,
        GPUPerformanceTier performanceTier,
        String vendorString,
        String rendererString,
        String versionString,
        int vramMB,
        int maxTextureSize,
        int maxUniformBlockSize,
        boolean hasMeshShader,
        boolean hasBindless,
        boolean hasComputeShaders,
        boolean hasMultiDrawIndirect,
        boolean hasPersistentMapping,
        boolean hasDSA,
        boolean hasDrawIndirectCount,
        boolean hasShaderDrawParameters,
        int maxComputeWorkGroupCount,
        int maxComputeWorkGroupSize,
        int cpuCores,
        int systemRAMMB
) {
    public static GPUCapabilities fallback() {
        return new GPUCapabilities(
                GPUVendor.OTHER, GPUPerformanceTier.LOW,
                "Unknown", "Unknown", "Unknown",
                2048, 16384, 65536,
                false, false, false,
                false, false, false,
                false, false,
                0, 0,
                Runtime.getRuntime().availableProcessors(),
                (int) (Runtime.getRuntime().maxMemory() / (1024 * 1024))
        );
    }

    public boolean isNVIDIA() { return vendor == GPUVendor.NVIDIA; }
    public boolean isAMD() { return vendor == GPUVendor.AMD; }
    public boolean isIntel() { return vendor == GPUVendor.INTEL; }
    public boolean isApple() { return vendor == GPUVendor.APPLE; }

    public boolean supportsMeshShaders() { return hasMeshShader; }
    public boolean supportsBindless() { return hasBindless; }
    public boolean supportsCompute() { return hasComputeShaders; }
    public boolean supportsMDI() { return hasMultiDrawIndirect; }
    public boolean supportsPersistentMapping() { return hasPersistentMapping; }
    public boolean supportsIndirectCount() { return hasDrawIndirectCount; }
}
