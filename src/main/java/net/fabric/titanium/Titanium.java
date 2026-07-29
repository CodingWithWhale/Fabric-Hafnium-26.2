package net.fabric.titanium;

import net.fabric.titanium.config.TiConfig;
import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.core.hardware.HardwareDetector;
import net.fabric.titanium.core.memory.GCReducer;
import net.fabric.titanium.threading.TitaniumThreadPool;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Titanium implements ModInitializer {
    public static final String MOD_ID = "titanium";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Titanium initializing...");

        TiConfig.get();
        LOGGER.info("Configuration loaded ({} options)", TiOptions.getAll().size());

        GCReducer.get().detect();
        LOGGER.info("GC detected: {}", GCReducer.get().getDetectedGC());

        TitaniumThreadPool.init();
        LOGGER.info("Thread pool initialized with {} worker threads", TitaniumThreadPool.getWorkerThreadCount());

        LOGGER.info("Titanium v1.0.0 initialized successfully");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
