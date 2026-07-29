package net.fabric.titanium.config;

import java.util.Map;

import static java.util.Map.entry;

public enum TiPreset {
    VANILLA_PLUS("Vanilla+", "Conservative optimizations that preserve vanilla behavior", Map.ofEntries(
            entry("greedyMeshing", "true"),
            entry("drawCallBatching", "true"),
            entry("asyncChunkBuilding", "true"),
            entry("blockFaceCulling", "true"),
            entry("fogCulling", "true"),
            entry("entityCulling", "true"),
            entry("blockEntityCulling", "true"),
            entry("particleCulling", "true"),
            entry("lightmapCaching", "true"),
            entry("objectPooling", "true"),
            entry("guiOptimization", "true"),
            entry("textRenderCache", "true"),
            entry("dynamicFPSLimit", "true"),
            entry("fastLeaves", "false"),
            entry("depthPrepass", "false"),
            entry("asyncOcclusion", "false"),
            entry("waterFaceCulling", "false")
    )),
    BALANCED("Balanced", "Good performance gains with minimal visual impact", Map.ofEntries(
            entry("greedyMeshing", "true"),
            entry("drawCallBatching", "true"),
            entry("asyncChunkBuilding", "true"),
            entry("blockFaceCulling", "true"),
            entry("fogCulling", "true"),
            entry("occlusionCulling", "true"),
            entry("slopeRefinement", "true"),
            entry("entityCulling", "true"),
            entry("blockEntityCulling", "true"),
            entry("entitySortBatching", "true"),
            entry("shadowCulling", "true"),
            entry("entityAnimationLOD", "true"),
            entry("particleCulling", "true"),
            entry("particleLOD", "true"),
            entry("lightmapCaching", "true"),
            entry("batchLightPropagation", "true"),
            entry("skyColorCaching", "true"),
            entry("objectPooling", "true"),
            entry("guiOptimization", "true"),
            entry("textRenderCache", "true"),
            entry("visibleTextureAnimation", "true"),
            entry("animatedTextureGPUCache", "true"),
            entry("aiPathfindingThrottling", "true"),
            entry("collisionOptimization", "true"),
            entry("packetBatching", "true"),
            entry("explosionOptimization", "true"),
            entry("compressionTuning", "true"),
            entry("dynamicFPSLimit", "true"),
            entry("menuFPSLimit", "true"),
            entry("blockBreakCulling", "true"),
            entry("waterFaceCulling", "true"),
            entry("fastLeaves", "true"),
            entry("fastChestRendering", "true"),
            entry("ambientOcclusionBake", "true"),
            entry("sectionMeshCaching", "true"),
            entry("depthPrepass", "false"),
            entry("reversedZ", "false"),
            entry("weatherParticleCulling", "true"),
            entry("yLevelEntityCulling", "true")
    )),
    MAX_PERFORMANCE("Max Performance", "Maximum FPS with aggressive optimizations", Map.ofEntries(
            entry("greedyMeshing", "true"),
            entry("drawCallBatching", "true"),
            entry("asyncChunkBuilding", "true"),
            entry("blockFaceCulling", "true"),
            entry("fogCulling", "true"),
            entry("occlusionCulling", "true"),
            entry("asyncOcclusion", "true"),
            entry("slopeRefinement", "true"),
            entry("perspectiveVisibility", "true"),
            entry("entityCulling", "true"),
            entry("blockEntityCulling", "true"),
            entry("entitySortBatching", "true"),
            entry("shadowCulling", "true"),
            entry("entityAnimationLOD", "true"),
            entry("fastChestRendering", "true"),
            entry("yLevelEntityCulling", "true"),
            entry("particleCulling", "true"),
            entry("particleLOD", "true"),
            entry("weatherParticleCulling", "true"),
            entry("particleLightCaching", "true"),
            entry("lightmapCaching", "true"),
            entry("batchLightPropagation", "true"),
            entry("skyColorCaching", "true"),
            entry("objectPooling", "true"),
            entry("guiOptimization", "true"),
            entry("textRenderCache", "true"),
            entry("mapRenderCache", "true"),
            entry("visibleTextureAnimation", "true"),
            entry("animatedTextureGPUCache", "true"),
            entry("blockBreakCulling", "true"),
            entry("waterFaceCulling", "true"),
            entry("fastLeaves", "true"),
            entry("fastChestRendering", "true"),
            entry("ambientOcclusionBake", "true"),
            entry("sectionMeshCaching", "true"),
            entry("aiPathfindingThrottling", "true"),
            entry("collisionOptimization", "true"),
            entry("packetBatching", "true"),
            entry("explosionOptimization", "true"),
            entry("compressionTuning", "true"),
            entry("dynamicFPSLimit", "true"),
            entry("menuFPSLimit", "true"),
            entry("depthPrepass", "true"),
            entry("reversedZ", "true"),
            entry("translucencySort", "true"),
            entry("adaptiveRenderDistance", "true"),
            entry("dynamicChunkBudget", "true")
    ));

    private final String displayName;
    private final String description;
    private final Map<String, String> settings;

    TiPreset(String displayName, String description, Map<String, String> settings) {
        this.displayName = displayName;
        this.description = description;
        this.settings = settings;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public Map<String, String> getSettings() { return settings; }

    public void apply() {
        for (var entry : settings.entrySet()) {
            TiOption<?> opt = TiOptions.get(entry.getKey());
            if (opt != null) {
                opt.deserialize(entry.getValue());
            }
        }
    }
}
