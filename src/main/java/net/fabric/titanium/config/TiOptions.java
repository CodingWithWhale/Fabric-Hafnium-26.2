package net.fabric.titanium.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TiOptions {
    private static final Map<String, List<TiOption<?>>> CATEGORIES = new LinkedHashMap<>();
    private static final Map<String, TiOption<?>> ALL_OPTIONS = new LinkedHashMap<>();

    // Performance
    public static final TiOption<Boolean> GREEDY_MESHING = register(TiOption.bool("greedyMeshing", "performance",
            "Greedy Meshing", "Merge coplanar faces to reduce triangle count", true));
    public static final TiOption<Boolean> DRAW_CALL_BATCHING = register(TiOption.bool("drawCallBatching", "performance",
            "Draw-Call Batching", "Group compatible draw calls to reduce GPU state changes", true));
    public static final TiOption<Boolean> ASYNC_CHUNK_BUILDING = register(TiOption.bool("asyncChunkBuilding", "performance",
            "Async Chunk Building", "Build chunk meshes on background threads", true));
    public static final TiOption<Integer> CHUNK_BUILD_THREADS = register(TiOption.intOption("chunkBuildThreads", "performance",
            "Chunk Build Threads", "Number of threads for chunk building (0 = auto)", 0, 0, 16));
    public static final TiOption<Boolean> ASYNC_OCCLUSION = register(TiOption.bool("asyncOcclusion", "performance",
            "Async Occlusion Culling", "Run occlusion graph on a separate thread", true));
    public static final TiOption<Boolean> SECTION_MESH_CACHING = register(TiOption.bool("sectionMeshCaching", "performance",
            "Section Mesh Caching", "Cache and reuse compiled section meshes with identical data", true));
    public static final TiOption<Boolean> ADAPTIVE_RENDER_DISTANCE = register(TiOption.bool("adaptiveRenderDistance", "performance",
            "Adaptive Render Distance", "Automatically adjust render distance based on frame time", false));
    public static final TiOption<Integer> DYNAMIC_CHUNK_BUDGET = register(TiOption.intOption("dynamicChunkBudget", "performance",
            "Dynamic Chunk Compile Budget", "Max chunk compile tasks per frame (0 = auto)", 0, 0, 32));
    public static final TiOption<Boolean> FAST_LEAVES = register(TiOption.bool("fastLeaves", "performance",
            "Fast Leaves", "Cull interior faces of leaf blocks for geometry reduction", false));

    // Culling
    public static final TiOption<Boolean> ADVANCED_FRUSTUM = register(TiOption.bool("advancedFrustum", "culling",
            "Advanced Frustum Culling", "Enhanced frustum with expanded margins and LOD support", true));
    public static final TiOption<Boolean> OCCLUSION_CULLING = register(TiOption.bool("occlusionCulling", "culling",
            "Occlusion Culling", "Skip geometry hidden behind walls or terrain", true));
    public static final TiOption<Boolean> BLOCK_FACE_CULLING = register(TiOption.bool("blockFaceCulling", "culling",
            "Block-Face Culling", "Skip faces completely covered by neighboring blocks", true));
    public static final TiOption<Boolean> FOG_CULLING = register(TiOption.bool("fogCulling", "culling",
            "Fog Culling", "Skip chunks hidden by distance fog", true));
    public static final TiOption<Boolean> SLOPE_REFINEMENT = register(TiOption.bool("slopeRefinement", "culling",
            "Slope-Refinement Occlusion", "Additional culling using camera angle and terrain slope", true));
    public static final TiOption<Boolean> PERSPECTIVE_VISIBILITY = register(TiOption.bool("perspectiveVisibility", "culling",
            "Perspective-Based Visibility", "Adjust culling aggressiveness based on camera pitch", true));

    // Entity
    public static final TiOption<Boolean> ENTITY_CULLING = register(TiOption.bool("entityCulling", "entity",
            "Entity Culling", "Skip rendering entities behind walls or too far away", true));
    public static final TiOption<Double> ENTITY_CULL_DISTANCE = register(TiOption.doubleOption("entityCullDistance", "entity",
            "Entity Cull Distance", "Maximum distance for entity rendering (blocks)", 128.0, 16.0, 512.0));
    public static final TiOption<Boolean> BLOCK_ENTITY_CULLING = register(TiOption.bool("blockEntityCulling", "entity",
            "Block Entity Culling", "Skip rendering block entities that are not visible", true));
    public static final TiOption<Boolean> ENTITY_SORT_BATCHING = register(TiOption.bool("entitySortBatching", "entity",
            "Entity Type Sort Batching", "Sort entities by type to maximize batching efficiency", true));
    public static final TiOption<Boolean> SHADOW_CULLING = register(TiOption.bool("shadowCulling", "entity",
            "Shadow Culling", "Skip shadow rendering for distant entities", true));
    public static final TiOption<Double> SHADOW_CULL_DISTANCE = register(TiOption.doubleOption("shadowCullDistance", "entity",
            "Shadow Cull Distance", "Distance beyond which shadows are skipped (blocks)", 64.0, 8.0, 256.0));
    public static final TiOption<Boolean> ENTITY_ANIMATION_LOD = register(TiOption.bool("entityAnimationLOD", "entity",
            "Entity Animation LOD", "Reduce animation update frequency for distant entities", true));
    public static final TiOption<Boolean> FAST_CHEST_RENDERING = register(TiOption.bool("fastChestRendering", "entity",
            "Fast Chest Rendering", "Simplify chest rendering at distance and use instanced drawing", true));
    public static final TiOption<Boolean> Y_LEVEL_ENTITY_CULLING = register(TiOption.bool("yLevelEntityCulling", "entity",
            "Y-Level Entity Culling", "Skip rendering entities far above or below the player vertically", true));
    public static final TiOption<Double> Y_LEVEL_THRESHOLD = register(TiOption.doubleOption("yLevelThreshold", "entity",
            "Y-Level Threshold", "Vertical distance before Y-level culling activates (blocks)", 48.0, 16.0, 128.0));

    // Lighting
    public static final TiOption<Boolean> LIGHTMAP_CACHING = register(TiOption.bool("lightmapCaching", "lighting",
            "Lightmap Caching", "Skip lightmap recalculation when lighting conditions haven't changed", true));
    public static final TiOption<Boolean> BATCH_LIGHT_PROPAGATION = register(TiOption.bool("batchLightPropagation", "lighting",
            "Batch Light Propagation", "Process light updates in batches for efficiency", true));
    public static final TiOption<Boolean> SKY_COLOR_CACHING = register(TiOption.bool("skyColorCaching", "lighting",
            "Sky Color Caching", "Cache sky color calculation between frames", true));

    // Particles
    public static final TiOption<Boolean> PARTICLE_CULLING = register(TiOption.bool("particleCulling", "particles",
            "Particle Culling", "Skip particles outside the viewport or too far away", true));
    public static final TiOption<Double> PARTICLE_CULL_DISTANCE = register(TiOption.doubleOption("particleCullDistance", "particles",
            "Particle Cull Distance", "Maximum particle visibility distance (blocks)", 64.0, 8.0, 256.0));
    public static final TiOption<Boolean> PARTICLE_LOD = register(TiOption.bool("particleLOD", "particles",
            "Particle LOD", "Reduce particle complexity with distance", true));
    public static final TiOption<Boolean> WEATHER_PARTICLE_CULLING = register(TiOption.bool("weatherParticleCulling", "particles",
            "Weather Particle Culling", "Reduce rain/snow/smoke particles under GPU pressure", true));
    public static final TiOption<Boolean> PARTICLE_LIGHT_CACHING = register(TiOption.bool("particleLightCaching", "particles",
            "Particle Light Caching", "Cache light values for particles instead of recalculating each frame", true));

    // Textures
    public static final TiOption<Boolean> VISIBLE_TEXTURE_ANIMATION = register(TiOption.bool("visibleTextureAnimation", "textures",
            "Visible-Only Texture Animation", "Only animate textures that are visible on screen", true));
    public static final TiOption<Boolean> ANIMATED_TEXTURE_GPU_CACHE = register(TiOption.bool("animatedTextureGPUCache", "textures",
            "Animated Texture GPU Cache", "Cache animated textures on GPU to avoid CPU re-uploads", true));
    public static final TiOption<Boolean> BLOCK_BREAK_CULLING = register(TiOption.bool("blockBreakCulling", "textures",
            "Block Break Animation Culling", "Skip block breaking crack overlay for distant blocks", true));

    // Memory
    public static final TiOption<Boolean> OBJECT_POOLING = register(TiOption.bool("objectPooling", "memory",
            "Object Pooling", "Reuse commonly allocated objects to reduce GC pressure", true));
    public static final TiOption<Boolean> ALLOCATION_TRACKING = register(TiOption.bool("allocationTracking", "memory",
            "Allocation Tracking", "Monitor and report allocation rates for diagnostics", false));
    public static final TiOption<Boolean> WATER_FACE_CULLING = register(TiOption.bool("waterFaceCulling", "rendering",
            "Water Face Culling", "Cull interior faces between adjacent water blocks", true));

    // GUI / HUD
    public static final TiOption<Boolean> GUI_OPTIMIZATION = register(TiOption.bool("guiOptimization", "gui",
            "GUI Optimization", "Optimize immediate-mode rendering for HUD and GUI elements", true));
    public static final TiOption<Boolean> TEXT_RENDER_CACHE = register(TiOption.bool("textRenderCache", "gui",
            "Text Render Cache", "Cache text width calculations and glyph layouts", true));
    public static final TiOption<Boolean> MAP_RENDER_CACHE = register(TiOption.bool("mapRenderCache", "gui",
            "Map Render Cache", "Cache rendered map item state until content changes", true));

    // Entity Tick
    public static final TiOption<Boolean> AI_PATHFINDING_THROTTLING = register(TiOption.bool("aiPathfindingThrottling", "tick",
            "AI Pathfinding Throttling", "Reduce pathfinding update frequency for distant mobs", true));
    public static final TiOption<Double> AI_THROTTLE_DISTANCE = register(TiOption.doubleOption("aiThrottleDistance", "tick",
            "AI Throttle Distance", "Distance beyond which AI throttling activates (blocks)", 64.0, 16.0, 256.0));
    public static final TiOption<Integer> AI_THROTTLE_RATE = register(TiOption.intOption("aiThrottleRate", "tick",
            "AI Throttle Rate", "Throttle multiplier for distant mob AI (2 = half speed)", 4, 2, 16));
    public static final TiOption<Boolean> COLLISION_OPTIMIZATION = register(TiOption.bool("collisionOptimization", "tick",
            "Collision Optimization", "Simplify collision checks for distant or off-screen entities", true));

    // Network
    public static final TiOption<Boolean> PACKET_BATCHING = register(TiOption.bool("packetBatching", "network",
            "Network Packet Batching", "Group outgoing packets to reduce kernel syscall overhead", true));
    public static final TiOption<Boolean> EXPLOSION_OPTIMIZATION = register(TiOption.bool("explosionOptimization", "network",
            "Explosion Optimization", "Replace mass block update packets with chunk resends", true));
    public static final TiOption<Boolean> COMPRESSION_TUNING = register(TiOption.bool("compressionTuning", "network",
            "Compression Threshold Tuning", "Skip packet compression for small packets where overhead exceeds savings", true));

    // Frame Timing
    public static final TiOption<Boolean> DYNAMIC_FPS_LIMIT = register(TiOption.bool("dynamicFPSLimit", "frame",
            "Dynamic FPS Limiting", "Lower frame rate cap when the window is unfocused", false));
    public static final TiOption<Integer> UNFOCUSED_FPS = register(TiOption.intOption("unfocusedFPS", "frame",
            "Unfocused FPS Cap", "Frame rate limit when window is unfocused (0 = unlimited)", 10, 0, 120));
    public static final TiOption<Boolean> MENU_FPS_LIMIT = register(TiOption.bool("menuFPSLimit", "frame",
            "Menu FPS Limiter", "Cap FPS while in menus or pause screen to save power", false));
    public static final TiOption<Integer> MENU_FPS = register(TiOption.intOption("menuFPS", "frame",
            "Menu FPS Cap", "Frame rate limit while in menus (0 = unlimited)", 30, 0, 120));
    public static final TiOption<Boolean> VRR_PACING = register(TiOption.bool("vrrPacing", "frame",
            "VRR Frame Pacing", "Optimize frame timing for G-Sync/FreeSync displays", false));

    // Rendering Quality
    public static final TiOption<Boolean> DEPTH_PREPASS = register(TiOption.bool("depthPrepass", "rendering",
            "Depth Pre-Pass", "Render depth-only pass before color pass to reduce overdraw", false));
    public static final TiOption<Boolean> REVERSED_Z = register(TiOption.bool("reversedZ", "rendering",
            "Reversed-Z Depth Buffer", "Use reversed depth for better precision at distance", false));
    public static final TiOption<Boolean> AMBIENT_OCCLUSION_BAKE = register(TiOption.bool("ambientOcclusionBake", "rendering",
            "Pre-Baked Ambient Occlusion", "Bake AO during meshing instead of per-frame calculation", true));
    public static final TiOption<Boolean> WATER_OPTIMIZATION = register(TiOption.bool("waterOptimization", "rendering",
            "Water Geometry Optimization", "Skip water faces fully covered by adjacent water blocks", true));

    // Translucency
    public static final TiOption<Boolean> TRANSLUCENCY_SORT = register(TiOption.bool("translucencySort", "rendering",
            "Translucency Sorting", "Sort translucent geometry front-to-back for correct rendering", true));

    // Diagnostics
    public static final TiOption<Boolean> PROFILER_OVERLAY = register(TiOption.bool("profilerOverlay", "diagnostics",
            "Profiler Overlay", "Show real-time frame time breakdown overlay", false));
    public static final TiOption<Boolean> FPS_OVERLAY = register(TiOption.bool("fpsOverlay", "diagnostics",
            "FPS Overlay", "Show FPS, frame time, and memory usage overlay", false));

    @SuppressWarnings("unchecked")
    public static <T> TiOption<T> register(TiOption<T> option) {
        ALL_OPTIONS.put(option.getKey(), option);
        CATEGORIES.computeIfAbsent(option.getCategory(), k -> new ArrayList<>()).add(option);
        return option;
    }

    public static TiOption<?> get(String key) {
        return ALL_OPTIONS.get(key);
    }

    public static Map<String, List<TiOption<?>>> getCategories() {
        return CATEGORIES;
    }

    public static List<TiOption<?>> getAll() {
        return new ArrayList<>(ALL_OPTIONS.values());
    }

    public static boolean isDirty() {
        return ALL_OPTIONS.values().stream().anyMatch(TiOption::isDirty);
    }

    public static void clearDirty() {
        ALL_OPTIONS.values().forEach(TiOption::clearDirty);
    }
}
