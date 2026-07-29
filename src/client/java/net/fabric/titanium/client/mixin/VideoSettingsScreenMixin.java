package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.gui.widget.TabButton;
import net.fabric.titanium.client.gui.widget.TitaniumToggle;
import net.fabric.titanium.client.gui.widget.TitaniumSlider;
import net.fabric.titanium.client.gui.widget.TitaniumCycleButton;
import net.fabric.titanium.config.TiConfig;
import net.fabric.titanium.config.TiOption;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.fabric.titanium.client.particle.ParticleDescriptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(Screen.class)
public abstract class VideoSettingsScreenMixin {
    @Shadow protected abstract <T extends GuiEventListener & net.minecraft.client.gui.components.Renderable & net.minecraft.client.gui.narration.NarratableEntry> T addRenderableWidget(T widget);
    @Shadow protected abstract void clearWidgets();
    @Shadow protected int width;
    @Shadow protected int height;
    @Shadow protected Minecraft minecraft;
    @Shadow public abstract void onClose();

    @Unique private static final int PANEL_LEFT_WIDTH = 110;
    @Unique private static final int CONTENT_PADDING = 12;
    @Unique private static final int BOTTOM_BAR_HEIGHT = 36;
    @Unique private static final int ROW_HEIGHT = 34;
    @Unique private static final int SECTION_GAP = 8;
    @Unique private static final int CONTENT_TOP = 8;
    @Unique private static final int HINT_ICON_SIZE = 10;
    @Unique private static final int HINT_GAP = 4;

    @Unique private static final int COLOR_BG = 0xFF1C1C1E;
    @Unique private static final int COLOR_PANEL_BG = 0xFF2C2C2E;
    @Unique private static final int COLOR_CARD_BG = 0xFF2C2C2E;
    @Unique private static final int COLOR_CARD_HOVER = 0xFF3A3A3C;
    @Unique private static final int COLOR_HEADER_TEXT = 0xFF8E8E93;
    @Unique private static final int COLOR_LABEL_TEXT = 0xFFFFFFFF;
    @Unique private static final int COLOR_HINT_BG = 0xFF4A9EFF;
    @Unique private static final int COLOR_HINT_TEXT = 0xFFFFFFFF;

    @Unique private final List<LayoutEntry> titanium$entries = new ArrayList<>();
    @Unique private int titanium$selectedTab = 0;
    @Unique private int titanium$lastMouseX;
    @Unique private int titanium$lastMouseY;
    @Unique private int titanium$scrollOffset = 0;
    @Unique private boolean titanium$dirty = false;
    @Unique private @Nullable Button titanium$applyButton;

    private record LayoutEntry(int type, int y, String label, @Nullable AbstractWidget widget,
                                @Nullable TiOption<?> tiOption,
                                boolean vanillaBool, @Nullable Runnable vanillaAction,
                                @Nullable String hint) {}

    @Unique private void titanium$markDirty() {
        titanium$dirty = true;
    }

    @Unique private Runnable titanium$wrapCallback(Runnable original) {
        return () -> { original.run(); titanium$markDirty(); };
    }

    @Unique private void titanium$nullVanillaList() {
        try {
            var field = OptionsSubScreen.class.getDeclaredField("list");
            field.setAccessible(true);
            field.set(this, null);
        } catch (Exception ignored) {
        }
    }

    @Unique private void titanium$save() {
        this.minecraft.options.save();
        TiConfig.get().save();
        titanium$dirty = false;
    }

    @Inject(at = @At("RETURN"), method = "init(II)V")
    private void titanium$replaceInit(int width, int height, CallbackInfo ci) {
        if (!((Object) this instanceof VideoSettingsScreen)) return;
        this.clearWidgets();
        titanium$entries.clear();
        titanium$dirty = false;
        titanium$applyButton = null;
        titanium$nullVanillaList();

        int tabX = 5;
        int tabY = 8;
        String[] tabLabels = {"General", "Quality", "Performance", "Particles", "Shaders"};
        for (int i = 0; i < tabLabels.length; i++) {
            final int tab = i;
            this.addRenderableWidget(new TabButton(tabX, tabY + i * (TabButton.HEIGHT + 4),
                    tabLabels[i], tab == titanium$selectedTab,
                    () -> {
                        titanium$selectedTab = tab;
                        titanium$scrollOffset = 0;
                        ((Screen)(Object) this).init(this.width, this.height);
                    }));
        }

        titanium$buildContent();
        titanium$createWidgets();
        titanium$createBottomButtons();
    }

    @Inject(at = @At("HEAD"), method = "extractRenderState", cancellable = true)
    private void titanium$draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        if (!((Object) this instanceof VideoSettingsScreen)) return;
        if (titanium$entries.isEmpty()) return;
        ci.cancel();

        titanium$lastMouseX = mouseX;
        titanium$lastMouseY = mouseY;

        if (titanium$applyButton != null) {
            titanium$applyButton.active = titanium$dirty;
        }

        int w = this.width;
        int h = this.height;
        Minecraft mc = this.minecraft;

        graphics.fill(0, 0, w, h, COLOR_BG);
        graphics.fill(0, 0, PANEL_LEFT_WIDTH, h - BOTTOM_BAR_HEIGHT, COLOR_PANEL_BG);

        int cx = PANEL_LEFT_WIDTH + CONTENT_PADDING - 4;
        int cw = w - PANEL_LEFT_WIDTH - CONTENT_PADDING * 2 + 8;
        int contentBottom = h - BOTTOM_BAR_HEIGHT;

        for (LayoutEntry e : titanium$entries) {
            if (e.type() == 5) continue;
            int drawY = e.y() - titanium$scrollOffset;
            if (drawY + ROW_HEIGHT < CONTENT_TOP || drawY > contentBottom) continue;
            boolean hovered = mouseX >= cx && mouseX <= cx + cw
                    && mouseY >= drawY && mouseY <= drawY + ROW_HEIGHT;
            int bgColor = hovered ? COLOR_CARD_HOVER : COLOR_CARD_BG;
            graphics.fill(cx, drawY, cx + cw, drawY + ROW_HEIGHT, bgColor);
        }

        for (LayoutEntry e : titanium$entries) {
            int drawY = e.y() - titanium$scrollOffset;
            if (drawY + ROW_HEIGHT < CONTENT_TOP || drawY > contentBottom) continue;
            int ty = drawY + (e.type() == 2 || e.type() == 3 ? 8 : 10);
            switch (e.type()) {
                case 0 -> graphics.text(mc.font, e.label(), PANEL_LEFT_WIDTH + CONTENT_PADDING + 4, ty, COLOR_HEADER_TEXT, false);
                case 1 -> {
                    int labelX = PANEL_LEFT_WIDTH + CONTENT_PADDING + 10;
                    graphics.text(mc.font, e.label(), labelX, ty, COLOR_LABEL_TEXT, false);
                    titanium$drawHintIcon(graphics, mc, e, labelX, ty, mouseX, mouseY);
                }
                case 6 -> graphics.text(mc.font, e.label(), PANEL_LEFT_WIDTH + CONTENT_PADDING + 10, ty, COLOR_HEADER_TEXT, false);
            }
        }

        graphics.fill(0, h - BOTTOM_BAR_HEIGHT, w, h, COLOR_PANEL_BG);

        Screen self = (Screen)(Object) this;
        for (var child : self.children()) {
            if (child instanceof net.minecraft.client.gui.components.Renderable r) {
                r.extractRenderState(graphics, mouseX, mouseY, a);
            }
        }

        int totalH = titanium$contentHeight();
        if (totalH > contentBottom - CONTENT_TOP) {
            if (titanium$scrollOffset > 0) {
                graphics.fill(cx, CONTENT_TOP - 1, cx + cw, CONTENT_TOP + 4, COLOR_BG);
            }
            if (titanium$scrollOffset < totalH - (contentBottom - CONTENT_TOP)) {
                graphics.fill(cx, contentBottom - 4, cx + cw, contentBottom + 1, COLOR_BG);
            }
        }
    }

    @Unique private void titanium$drawHintIcon(GuiGraphicsExtractor graphics, Minecraft mc, LayoutEntry e,
                                                int labelX, int ty, int mouseX, int mouseY) {
        if (e.hint() == null) return;
        int iconX = labelX + mc.font.width(e.label()) + HINT_GAP;
        int iconY = ty - 1;
        graphics.fill(iconX, iconY, iconX + HINT_ICON_SIZE, iconY + HINT_ICON_SIZE, COLOR_HINT_BG);
        int bangWidth = mc.font.width("!");
        graphics.text(mc.font, "!", iconX + (HINT_ICON_SIZE - bangWidth) / 2, iconY + 1, COLOR_HINT_TEXT, false);
        if (mouseX >= iconX && mouseX <= iconX + HINT_ICON_SIZE && mouseY >= iconY && mouseY <= iconY + HINT_ICON_SIZE) {
            graphics.setTooltipForNextFrame(Component.literal(e.hint()), mouseX, mouseY);
        }
    }

    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (!((Object) this instanceof VideoSettingsScreen)) return false;
        if (titanium$entries.isEmpty()) return false;

        int contentBottom = this.height - BOTTOM_BAR_HEIGHT;
        if (x <= PANEL_LEFT_WIDTH || y <= CONTENT_TOP || y >= contentBottom) return false;

        int totalHeight = titanium$contentHeight();
        int visibleHeight = contentBottom - CONTENT_TOP;
        int maxScroll = Math.max(0, totalHeight - visibleHeight);

        int oldOffset = titanium$scrollOffset;
        titanium$scrollOffset = Mth.clamp(titanium$scrollOffset - (int)(scrollY * ROW_HEIGHT * 2), 0, maxScroll);

        if (titanium$scrollOffset != oldOffset) {
            titanium$rebuildWidgets();
        }
        return true;
    }

    @Unique private int titanium$contentHeight() {
        if (titanium$entries.isEmpty()) return 0;
        LayoutEntry last = titanium$entries.get(titanium$entries.size() - 1);
        return last.y() + ROW_HEIGHT + 8;
    }

    @Unique private int titanium$nextY() {
        if (titanium$entries.isEmpty()) return CONTENT_PADDING;
        LayoutEntry last = titanium$entries.get(titanium$entries.size() - 1);
        return last.y() + (last.type() == 5 ? SECTION_GAP : ROW_HEIGHT);
    }

    @Unique private void titanium$addHeader(String text) {
        titanium$entries.add(new LayoutEntry(0, titanium$nextY(), text, null, null, false, null, null));
    }

    @Unique private void titanium$addSpacer() {
        titanium$entries.add(new LayoutEntry(5, titanium$nextY(), "", null, null, false, null, null));
    }

    @Unique private void titanium$addToggleTi(String label, TiOption<Boolean> option) {
        titanium$entries.add(new LayoutEntry(1, titanium$nextY(), label, null, option, false, null, null));
    }

    @Unique private void titanium$addToggleTi(String label, TiOption<Boolean> option, String hint) {
        titanium$entries.add(new LayoutEntry(1, titanium$nextY(), label, null, option, false, null, hint));
    }

    @Unique private void titanium$addToggleVanilla(String label, boolean current, Runnable onToggle) {
        titanium$entries.add(new LayoutEntry(1, titanium$nextY(), label, null, null, current, titanium$wrapCallback(onToggle), null));
    }

    @Unique private void titanium$addToggleVanilla(String label, boolean current, Runnable onToggle, String hint) {
        titanium$entries.add(new LayoutEntry(1, titanium$nextY(), label, null, null, current, titanium$wrapCallback(onToggle), hint));
    }

    @Unique private void titanium$addSlider(String label, TitaniumSlider slider) {
        titanium$entries.add(new LayoutEntry(2, titanium$nextY(), label, slider, null, false, null, null));
    }

    @Unique private void titanium$addSlider(String label, TitaniumSlider slider, String hint) {
        titanium$entries.add(new LayoutEntry(2, titanium$nextY(), label, slider, null, false, null, hint));
    }

    @Unique private void titanium$addCycle(String label, TitaniumCycleButton cycle) {
        titanium$entries.add(new LayoutEntry(3, titanium$nextY(), label, cycle, null, false, null, null));
    }

    @Unique private void titanium$addCycle(String label, TitaniumCycleButton cycle, String hint) {
        titanium$entries.add(new LayoutEntry(3, titanium$nextY(), label, cycle, null, false, null, hint));
    }

    @Unique private void titanium$addInfo(String text) {
        titanium$entries.add(new LayoutEntry(6, titanium$nextY(), text, null, null, false, null, null));
    }

    @Unique private TitaniumSlider titanium$slider(String label, double value, double min, double max,
                                                    TitaniumSlider.ValueFormatter fmt, TitaniumSlider.OnValueChanged cb) {
        int contentX = PANEL_LEFT_WIDTH + CONTENT_PADDING;
        int contentW = this.width - PANEL_LEFT_WIDTH - CONTENT_PADDING * 2;
        return new TitaniumSlider(contentX + 4, titanium$nextY() + 4, contentW - 8,
                label, value, min, max, fmt, () -> { cb.onChanged(); titanium$markDirty(); });
    }

    @Unique private TitaniumCycleButton titanium$cycle(String label, String[] vals, int idx, Runnable cb) {
        int contentX = PANEL_LEFT_WIDTH + CONTENT_PADDING;
        int contentW = this.width - PANEL_LEFT_WIDTH - CONTENT_PADDING * 2;
        return new TitaniumCycleButton(contentX + 4, titanium$nextY() + 4, contentW - 8,
                label, vals, idx, titanium$wrapCallback(cb));
    }

    @Unique private void titanium$buildContent() {
        switch (titanium$selectedTab) {
            case 0 -> titanium$buildGeneralTab();
            case 1 -> titanium$buildQualityTab();
            case 2 -> titanium$buildPerformanceTab();
            case 3 -> titanium$buildParticlesTab();
            case 4 -> titanium$buildShadersTab();
        }
    }

    @Unique private void titanium$buildGeneralTab() {
        Minecraft mc = this.minecraft;

        titanium$addHeader("Display");
        TitaniumSlider[] rd = {null};
        rd[0] = titanium$slider("Render Distance", mc.options.renderDistance().get(), 2, 32,
                v -> (int) v + " chunks", () -> mc.options.renderDistance().set((int) rd[0].getValue()));
        titanium$addSlider("Render Distance", rd[0], "Very High Impact - Each extra chunk adds significant geometry and draw calls");
        TitaniumSlider[] sd = {null};
        sd[0] = titanium$slider("Simulation Distance", mc.options.simulationDistance().get(), 2, 32,
                v -> (int) v + " chunks", () -> mc.options.simulationDistance().set((int) sd[0].getValue()));
        titanium$addSlider("Simulation Distance", sd[0], "High Impact - Controls entity tick and block update distance");
        TitaniumSlider[] br = {null};
        br[0] = titanium$slider("Brightness", mc.options.gamma().get() * 100.0, 0, 100,
                v -> (int) v + "%", () -> mc.options.gamma().set(br[0].getValue() / 100.0));
        titanium$addSlider("Brightness", br[0], "No Impact - Adjusts gamma, purely visual change");

        titanium$addSpacer();
        titanium$addHeader("Window");
        TitaniumCycleButton[] vsyncBtn = {null};
        vsyncBtn[0] = titanium$cycle("VSync",
                new String[]{"OFF", "ON"}, mc.options.enableVsync().get() ? 1 : 0,
                () -> mc.options.enableVsync().set(vsyncBtn[0].getCurrentIndex() != 0));
        titanium$addCycle("VSync", vsyncBtn[0], "High Impact - Locks FPS to monitor refresh rate, reduces GPU workload");
        TitaniumSlider[] fps = {null};
        fps[0] = titanium$slider("Max FPS", mc.options.framerateLimit().get(), 10, 260,
                v -> { int s = titanium$snapFps(v); return s >= 260 ? "Unlimited" : s + " FPS"; },
                () -> mc.options.framerateLimit().set(titanium$snapFps(fps[0].getValue())));
        titanium$addSlider("Max FPS", fps[0], "Medium Impact - Limits frame rate to save power and reduce heat");
        titanium$addToggleVanilla("Fullscreen", mc.options.fullscreen().get(),
                () -> mc.options.fullscreen().set(!mc.options.fullscreen().get()), "No Impact - Toggles exclusive fullscreen mode");

        titanium$addSpacer();
        titanium$addHeader("Interface");
        TitaniumCycleButton[] guiScaleBtn = {null};
        guiScaleBtn[0] = titanium$cycle("GUI Scale",
                new String[]{"Auto", "1", "2", "3", "4", "5", "6", "7", "8"}, mc.options.guiScale().get(),
                () -> mc.options.guiScale().set(guiScaleBtn[0].getCurrentIndex()));
        titanium$addCycle("GUI Scale", guiScaleBtn[0], "No Impact - Changes size of all HUD and menu elements");
        TitaniumCycleButton[] atkBtn = {null};
        atkBtn[0] = titanium$cycle("Attack Indicator",
                new String[]{"Off", "Crosshair", "Hotbar"}, mc.options.attackIndicator().get().ordinal(),
                () -> mc.options.attackIndicator().set(AttackIndicatorStatus.values()[atkBtn[0].getCurrentIndex()]));
        titanium$addCycle("Attack Indicator", atkBtn[0], "No Impact - Shows cooldown indicator for attacks");
        titanium$addToggleVanilla("Autosave Indicator", mc.options.showAutosaveIndicator().get(),
                () -> mc.options.showAutosaveIndicator().set(!mc.options.showAutosaveIndicator().get()), "No Impact - Shows a brief indicator when the world auto-saves");
        TitaniumCycleButton[] vigBtn = {null};
        vigBtn[0] = titanium$cycle("Vignette",
                new String[]{"Off", "Fancy"}, mc.options.vignette().get() ? 1 : 0,
                () -> mc.options.vignette().set(vigBtn[0].getCurrentIndex() != 0));
        titanium$addCycle("Vignette", vigBtn[0], "No Impact - Darkens screen edges for atmosphere");
    }

    @Unique private void titanium$buildQualityTab() {
        Minecraft mc = this.minecraft;

        titanium$addHeader("Graphics");
        TitaniumCycleButton[] gfxBtn = {null};
        gfxBtn[0] = titanium$cycle("Graphics",
                new String[]{"Fast", "Fancy", "Fabulous", "Custom"}, mc.options.graphicsPreset().get().ordinal(),
                () -> mc.options.graphicsPreset().set(GraphicsPreset.values()[gfxBtn[0].getCurrentIndex()]));
        titanium$addCycle("Graphics", gfxBtn[0], "Very High Impact - Controls lighting, particles, transparent textures, and more");
        titanium$addToggleVanilla("Ambient Occlusion", mc.options.ambientOcclusion().get(),
                () -> mc.options.ambientOcclusion().set(!mc.options.ambientOcclusion().get()), "Low Impact - Smooth shadowing between block faces");

        titanium$addSpacer();
        titanium$addHeader("Textures");
        TitaniumSlider[] mip = {null};
        mip[0] = titanium$slider("Mipmap Levels", mc.options.mipmapLevels().get(), 0, 4,
                v -> String.valueOf((int) v), () -> mc.options.mipmapLevels().set((int) mip[0].getValue()));
        titanium$addSlider("Mipmap Levels", mip[0], "Low Impact - Smooths textures at distance, uses extra VRAM");
        TitaniumCycleButton[] afBtn = {null};
        afBtn[0] = titanium$cycle("Anisotropic Filtering",
                new String[]{"x2", "x4", "x8"}, mc.options.maxAnisotropyBit().get() - 1,
                () -> mc.options.maxAnisotropyBit().set(afBtn[0].getCurrentIndex() + 1));
        titanium$addCycle("Anisotropic Filtering", afBtn[0], "Low Impact - Improves texture quality at oblique angles");
        TitaniumCycleButton[] tfBtn = {null};
        tfBtn[0] = titanium$cycle("Texture Filtering",
                new String[]{"None", "RGSS", "Anisotropic"}, mc.options.textureFiltering().get().ordinal(),
                () -> mc.options.textureFiltering().set(TextureFilteringMethod.values()[tfBtn[0].getCurrentIndex()]));
        titanium$addCycle("Texture Filtering", tfBtn[0], "Low Impact - Method used for texture minification and magnification");

        titanium$addSpacer();
        titanium$addHeader("Transparency");
        titanium$addToggleVanilla("Cutout Leaves", mc.options.cutoutLeaves().get(),
                () -> mc.options.cutoutLeaves().set(!mc.options.cutoutLeaves().get()), "Low Impact - Renders leaves with sharp edges instead of translucent");
        titanium$addToggleVanilla("Improved Transparency", mc.options.improvedTransparency().get(),
                () -> mc.options.improvedTransparency().set(!mc.options.improvedTransparency().get()), "Medium Impact - Sorts translucent faces for correct blending, uses more CPU");

        titanium$addSpacer();
        titanium$addHeader("Effects");
        TitaniumSlider[] bi = {null};
        bi[0] = titanium$slider("Biome Blend", mc.options.biomeBlendRadius().get(), 0, 7,
                v -> (int) v + "x" + (int) v, () -> mc.options.biomeBlendRadius().set((int) bi[0].getValue()));
        titanium$addSlider("Biome Blend", bi[0], "Medium Impact - Smooths biome colors, higher radius = more sampling");
        TitaniumCycleButton[] cloudBtn = {null};
        cloudBtn[0] = titanium$cycle("Clouds",
                new String[]{"Off", "Fast", "Fancy"}, mc.options.cloudStatus().get().ordinal(),
                () -> mc.options.cloudStatus().set(CloudStatus.values()[cloudBtn[0].getCurrentIndex()]));
        titanium$addCycle("Clouds", cloudBtn[0], "Medium Impact - Cloud rendering and shadow casting");
        TitaniumSlider[] cr = {null};
        cr[0] = titanium$slider("Cloud Range", mc.options.cloudRange().get(), 0, 16,
                v -> (int) v + " chunks", () -> mc.options.cloudRange().set((int) cr[0].getValue()));
        titanium$addSlider("Cloud Range", cr[0], "Low Impact - Controls how far clouds are rendered");
        TitaniumSlider[] wr = {null};
        wr[0] = titanium$slider("Weather Radius", mc.options.weatherRadius().get(), 0, 16,
                v -> (int) v + " chunks", () -> mc.options.weatherRadius().set((int) wr[0].getValue()));
        titanium$addSlider("Weather Radius", wr[0], "Medium Impact - Distance at which rain and snow are rendered");
        titanium$addToggleVanilla("Entity Shadows", mc.options.entityShadows().get(),
                () -> mc.options.entityShadows().set(!mc.options.entityShadows().get()), "Low Impact - Simple blob shadows under entities");
        TitaniumSlider[] eds = {null};
        eds[0] = titanium$slider("Entity Distance", mc.options.entityDistanceScaling().get() * 100.0, 50, 500,
                v -> (int) v + "%", () -> mc.options.entityDistanceScaling().set(eds[0].getValue() / 100.0));
        titanium$addSlider("Entity Distance", eds[0], "Medium Impact - Scales the distance at which entities are rendered");
        TitaniumSlider[] mb = {null};
        mb[0] = titanium$slider("Menu Blur", mc.options.menuBackgroundBlurriness().get(), 0, 10,
                v -> String.valueOf((int) v), () -> mc.options.menuBackgroundBlurriness().set((int) mb[0].getValue()));
        titanium$addSlider("Menu Blur", mb[0], "No Impact - Blurs the background behind menus");
    }

    @Unique private void titanium$buildPerformanceTab() {
        titanium$addHeader("Chunk Building");
        titanium$addToggleTi("Async Chunk Building", TiOptions.ASYNC_CHUNK_BUILDING, "High Impact - Builds chunk meshes on background threads for parallelism");
        titanium$addToggleTi("Greedy Meshing", TiOptions.GREEDY_MESHING, "Medium Impact - Merges coplanar faces to reduce triangle count");
        titanium$addToggleTi("Section Mesh Caching", TiOptions.SECTION_MESH_CACHING, "Medium Impact - Reuses compiled meshes when section data hasn't changed");

        titanium$addSpacer();
        titanium$addHeader("Culling");
        titanium$addToggleTi("Advanced Frustum", TiOptions.ADVANCED_FRUSTUM, "High Impact - Uses JOML SIMD frustum for faster entity visibility tests");
        titanium$addToggleTi("Entity Culling", TiOptions.ENTITY_CULLING, "High Impact - Skips rendering entities hidden behind walls");
        titanium$addToggleTi("Block Entity Culling", TiOptions.BLOCK_ENTITY_CULLING, "Medium Impact - Skips block entities not visible to the camera");
        titanium$addToggleTi("Block Break Culling", TiOptions.BLOCK_BREAK_CULLING, "Low Impact - Skips block break animation for distant blocks");
        titanium$addToggleTi("Fog Culling", TiOptions.FOG_CULLING, "Medium Impact - Skips chunks fully hidden by distance fog");
        titanium$addToggleTi("Y-Level Entity Culling", TiOptions.Y_LEVEL_ENTITY_CULLING, "Medium Impact - Skips entities far above or below the player");

        titanium$addSpacer();
        titanium$addHeader("Entity Tick");
        titanium$addToggleTi("AI Pathfinding Throttling", TiOptions.AI_PATHFINDING_THROTTLING, "Medium Impact - Reduces pathfinding updates for distant mobs");
        titanium$addToggleTi("Collision Optimization", TiOptions.COLLISION_OPTIMIZATION, "Medium Impact - Simplifies collision checks for distant entities");
    }

    @Unique private void titanium$buildParticlesTab() {
        titanium$addHeader("Particle Culling");
        titanium$addToggleTi("Particle Culling", TiOptions.PARTICLE_CULLING, "Medium Impact - Drops particles outside the viewport or too far away");
        titanium$addToggleTi("Weather Particle Culling", TiOptions.WEATHER_PARTICLE_CULLING, "Medium Impact - Reduces rain and snow particles under GPU pressure");
        titanium$addToggleTi("Particle LOD", TiOptions.PARTICLE_LOD, "Medium Impact - Reduces particle complexity with distance");
        titanium$addToggleTi("Particle Light Caching", TiOptions.PARTICLE_LIGHT_CACHING, "Low Impact - Caches light values for particles instead of recalculating each frame");

        titanium$addSpacer();
        titanium$addHeader("Particle Distance");
        TitaniumSlider[] pcd = {null};
        pcd[0] = titanium$slider("Particle Cull Distance", TiOptions.PARTICLE_CULL_DISTANCE.getValue(), 8, 256,
                v -> (int) v + " blocks", () -> TiOptions.PARTICLE_CULL_DISTANCE.setValue(pcd[0].getValue()));
        titanium$addSlider("Particle Cull Distance", pcd[0], "Medium Impact - Maximum distance at which particles are visible");

        titanium$addSpacer();
        titanium$addHeader("Vanilla Settings");
        boolean isCustom = TiConfig.get().isCustomParticlesMode();
        int vanillaIdx = isCustom ? 3 : this.minecraft.options.particles().get().ordinal();
        TitaniumCycleButton[] partBtn = {null};
        partBtn[0] = titanium$cycle("Particles",
                new String[]{"All", "Decreased", "Minimal", "Custom"}, vanillaIdx,
                () -> {
                    int idx = partBtn[0].getCurrentIndex();
                    if (idx == 3) {
                        TiConfig.get().setCustomParticlesMode(true);
                    } else {
                        TiConfig.get().setCustomParticlesMode(false);
                        this.minecraft.options.particles().set(ParticleStatus.values()[idx]);
                    }
                    titanium$markDirty();
                    ((Screen)(Object) this).init(this.width, this.height);
                });
        titanium$addCycle("Particles", partBtn[0], "High Impact - Master control for all particle spawning rate");

        if (isCustom) {
            titanium$addSpacer();
            titanium$addHeader("Individual Particles");
            titanium$addInfo("Toggle specific particle types on or off.");

            List<ParticleType<?>> sortedTypes = new ArrayList<>();
            for (ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE) {
                sortedTypes.add(type);
            }
            sortedTypes.sort(Comparator.comparing(t -> {
                var key = BuiltInRegistries.PARTICLE_TYPE.getKey(t);
                return key != null ? key.toString() : "";
            }));

            TiConfig config = TiConfig.get();
            for (ParticleType<?> type : sortedTypes) {
                var key = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
                if (key == null) continue;
                String id = key.toString();
                String displayName = ParticleDescriptions.getDescription(id);
                titanium$addToggleParticle(displayName, config.isParticleDisabled(id), id);
            }
        }
    }

    @Unique private void titanium$addToggleParticle(String label, boolean disabled, String particleId) {
        titanium$entries.add(new LayoutEntry(1, titanium$nextY(), label, null, null, disabled,
                titanium$wrapCallback(() -> TiConfig.get().toggleParticle(particleId)),
                "Disabling removes this particle entirely from the game"));
    }

    @Unique private void titanium$buildShadersTab() {
        titanium$addHeader("Shader Packs");
        titanium$addInfo("Place shader packs in the shaderpacks/ folder.");
        titanium$addInfo("No shader packs detected.");
        titanium$addSpacer();
        titanium$addHeader("Actions");
    }

    @Unique private static int titanium$snapFps(double v) {
        return Mth.clamp((int) Math.round(v / 10.0) * 10, 10, 260);
    }

    @Unique private void titanium$createWidgets() {
        int cx = PANEL_LEFT_WIDTH + CONTENT_PADDING;
        int cw = this.width - PANEL_LEFT_WIDTH - CONTENT_PADDING * 2;
        int contentBottom = this.height - BOTTOM_BAR_HEIGHT;

        for (LayoutEntry entry : titanium$entries) {
            int widgetY = entry.y() - titanium$scrollOffset;
            if (widgetY + ROW_HEIGHT < CONTENT_TOP || widgetY > contentBottom) continue;

            switch (entry.type()) {
                case 1 -> {
                    boolean initial;
                    Runnable action;
                    if (entry.tiOption() != null) {
                        @SuppressWarnings("unchecked")
                        TiOption<Boolean> opt = (TiOption<Boolean>) entry.tiOption();
                        initial = opt.getValue();
                        action = titanium$wrapCallback(() -> opt.setValue(!opt.getValue()));
                    } else {
                        initial = entry.vanillaBool();
                        action = entry.vanillaAction() != null ? entry.vanillaAction() : () -> {};
                    }
                    this.addRenderableWidget(new TitaniumToggle(
                            cx + cw - TitaniumToggle.WIDTH - 8, widgetY + 5,
                            initial, action));
                }
                case 2, 3 -> {
                    if (entry.widget() != null) {
                        entry.widget().setY(widgetY + 4);
                        this.addRenderableWidget(entry.widget());
                    }
                }
            }
        }
    }

    @Unique private void titanium$rebuildWidgets() {
        this.clearWidgets();

        int tabX = 5;
        int tabY = 8;
        String[] tabLabels = {"General", "Quality", "Performance", "Particles", "Shaders"};
        for (int i = 0; i < tabLabels.length; i++) {
            final int tab = i;
            this.addRenderableWidget(new TabButton(tabX, tabY + i * (TabButton.HEIGHT + 4),
                    tabLabels[i], tab == titanium$selectedTab,
                    () -> {
                        titanium$selectedTab = tab;
                        titanium$scrollOffset = 0;
                        ((Screen)(Object) this).init(this.width, this.height);
                    }));
        }

        titanium$createWidgets();
        titanium$createBottomButtons();
    }

    @Unique private void titanium$createBottomButtons() {
        int bw = 90, bs = 8, total = bw * 2 + bs;
        int sx = (this.width - total) / 2;
        int by = this.height - BOTTOM_BAR_HEIGHT + 8;

        titanium$applyButton = Button.builder(net.minecraft.network.chat.Component.literal("Apply"),
                b -> titanium$save()).pos(sx, by).size(bw, 20).build();
        titanium$applyButton.active = titanium$dirty;
        this.addRenderableWidget(titanium$applyButton);
        this.addRenderableWidget(Button.builder(net.minecraft.network.chat.Component.translatable("gui.done"),
                b -> { titanium$save(); this.onClose(); })
                .pos(sx + bw + bs, by).size(bw, 20).build());
    }
}
