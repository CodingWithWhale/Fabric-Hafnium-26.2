package net.fabric.titanium.client;

import net.fabric.titanium.Titanium;
import net.fabric.titanium.config.TiConfig;
import net.fabric.titanium.core.hardware.HardwareDetector;
import net.fabric.titanium.diagnostics.BenchmarkMode;
import net.fabric.titanium.diagnostics.FPSOverlay;
import net.fabric.titanium.diagnostics.ProfilerOverlay;

import net.fabricmc.api.ClientModInitializer;

import net.minecraft.client.Minecraft;

public class TitaniumClient implements ClientModInitializer {
    private static TitaniumClient INSTANCE;

    @Override
    public void onInitializeClient() {
        INSTANCE = this;
        Titanium.LOGGER.info("Titanium client initializing...");

        HardwareDetector.detect();
        Titanium.LOGGER.info("GPU: {} ({}) - {}",
                HardwareDetector.getCapabilities().vendorString(),
                HardwareDetector.getCapabilities().rendererString(),
                HardwareDetector.getCapabilities().performanceTier());
        Titanium.LOGGER.info("VRAM: {}MB, CPU Cores: {}, System RAM: {}MB",
                HardwareDetector.getCapabilities().vramMB(),
                HardwareDetector.getCapabilities().cpuCores(),
                HardwareDetector.getCapabilities().systemRAMMB());

        if (HardwareDetector.getCapabilities().supportsMeshShaders()) {
            Titanium.LOGGER.info("NVIDIA Mesh Shaders: AVAILABLE");
        }
        if (HardwareDetector.getCapabilities().supportsCompute()) {
            Titanium.LOGGER.info("Compute Shaders: AVAILABLE");
        }
        if (HardwareDetector.getCapabilities().supportsMDI()) {
            Titanium.LOGGER.info("Multi-Draw Indirect: AVAILABLE");
        }
        if (HardwareDetector.getCapabilities().supportsPersistentMapping()) {
            Titanium.LOGGER.info("Persistent Mapping: AVAILABLE");
        }

        TiConfig.get().load();

        Titanium.LOGGER.info("Titanium client initialized successfully");
    }

    public static TitaniumClient get() {
        return INSTANCE;
    }
}
