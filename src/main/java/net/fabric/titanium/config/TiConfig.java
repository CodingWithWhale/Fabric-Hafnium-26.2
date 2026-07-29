package net.fabric.titanium.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabric.titanium.Titanium;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class TiConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Path.of("config", "titanium.json");
    private static TiConfig INSTANCE;

    private final JsonObject data = new JsonObject();
    private final Set<String> disabledParticles = new HashSet<>();
    private boolean customParticlesMode = false;
    private static final String DISABLED_PARTICLES_KEY = "disabledParticles";
    private static final String CUSTOM_PARTICLES_MODE_KEY = "customParticlesMode";

    public static TiConfig get() {
        if (INSTANCE == null) {
            INSTANCE = new TiConfig();
            INSTANCE.load();
        }
        return INSTANCE;
    }

    public void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                JsonObject parsed = GSON.fromJson(json, JsonObject.class);
                if (parsed != null) {
                    for (var entry : parsed.entrySet()) {
                        data.add(entry.getKey(), entry.getValue());
                    }
                }
                applyLoaded();
                Titanium.LOGGER.info("Titanium config loaded from {}", CONFIG_PATH);
            } catch (Exception e) {
                Titanium.LOGGER.error("Failed to load Titanium config", e);
            }
        } else {
            save();
        }
    }

    public void save() {
        for (TiOption<?> opt : TiOptions.getAll()) {
            if (opt.getValue() instanceof Boolean b) {
                data.addProperty(opt.getKey(), b);
            } else if (opt.getValue() instanceof Integer i) {
                data.addProperty(opt.getKey(), i);
            } else if (opt.getValue() instanceof Double d) {
                data.addProperty(opt.getKey(), d);
            } else if (opt.getValue() instanceof Enum<?> e) {
                data.addProperty(opt.getKey(), e.name());
            } else {
                data.addProperty(opt.getKey(), opt.serialize());
            }
        }
        JsonArray arr = new JsonArray();
        for (String id : disabledParticles) {
            arr.add(id);
        }
        data.add(DISABLED_PARTICLES_KEY, arr);
        data.addProperty(CUSTOM_PARTICLES_MODE_KEY, customParticlesMode);
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(data));
            TiOptions.clearDirty();
        } catch (IOException e) {
            Titanium.LOGGER.error("Failed to save Titanium config", e);
        }
    }

    private void applyLoaded() {
        for (TiOption<?> opt : TiOptions.getAll()) {
            if (data.has(opt.getKey())) {
                JsonElement el = data.get(opt.getKey());
                if (el == null || el.isJsonNull()) continue;
                String str = el.getAsString();
                opt.deserialize(str);
            }
        }
        disabledParticles.clear();
        if (data.has(DISABLED_PARTICLES_KEY) && data.get(DISABLED_PARTICLES_KEY) instanceof JsonArray arr) {
            for (JsonElement el : arr) {
                if (el != null && !el.isJsonNull()) {
                    disabledParticles.add(el.getAsString());
                }
            }
        }
        if (data.has(CUSTOM_PARTICLES_MODE_KEY)) {
            customParticlesMode = data.get(CUSTOM_PARTICLES_MODE_KEY).getAsBoolean();
        }
    }

    public void resetCategory(String category) {
        for (TiOption<?> opt : TiOptions.getAll()) {
            if (opt.getCategory().equals(category)) {
                opt.reset();
            }
        }
    }

    public void resetAll() {
        for (TiOption<?> opt : TiOptions.getAll()) {
            opt.reset();
        }
    }

    public Set<String> getDisabledParticles() {
        return disabledParticles;
    }

    public boolean isParticleDisabled(String particleId) {
        return disabledParticles.contains(particleId);
    }

    public void toggleParticle(String particleId) {
        if (!disabledParticles.add(particleId)) {
            disabledParticles.remove(particleId);
        }
    }

    public boolean isCustomParticlesMode() {
        return customParticlesMode;
    }

    public void setCustomParticlesMode(boolean mode) {
        this.customParticlesMode = mode;
    }
}
