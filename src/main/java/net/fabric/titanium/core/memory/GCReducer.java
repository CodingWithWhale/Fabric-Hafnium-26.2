package net.fabric.titanium.core.memory;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;

public class GCReducer {
    private static final GCReducer INSTANCE = new GCReducer();
    private String detectedGC = "Unknown";
    private String recommendedFlags = "";
    private boolean zgcDetected = false;

    private GCReducer() {}

    public static GCReducer get() { return INSTANCE; }

    public void detect() {
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        StringBuilder names = new StringBuilder();
        for (var bean : gcBeans) {
            if (!names.isEmpty()) names.append(", ");
            names.append(bean.getName());
        }
        detectedGC = names.toString();
        zgcDetected = detectedGC.contains("ZGC") || detectedGC.contains("Z");
        buildRecommendations();
    }

    private void buildRecommendations() {
        if (zgcDetected) {
            recommendedFlags = "ZGC detected - optimal for Minecraft. Add -XX:+UseCompactObjectHeaders for Java 25+";
        } else if (detectedGC.contains("G1")) {
            recommendedFlags = "G1GC detected. Consider switching to ZGC: -XX:+UseZGC -XX:+ZGenerational";
        } else if (detectedGC.contains("Shenandoah")) {
            recommendedFlags = "Shenandoah detected. Consider switching to ZGC: -XX:+UseZGC";
        } else {
            recommendedFlags = "Consider using ZGC: -XX:+UseZGC -XX:+ZGenerational -XX:+AlwaysPreTouch";
        }
    }

    public String getDetectedGC() { return detectedGC; }
    public String getRecommendedFlags() { return recommendedFlags; }
    public boolean isZGC() { return zgcDetected; }

    public String getJVMArgumentSuggestion() {
        int maxMemMB = (int) (Runtime.getRuntime().maxMemory() / (1024 * 1024));
        return String.format("-Xms%dM -Xmx%dM -XX:+UseZGC -XX:+ZGenerational -XX:+AlwaysPreTouch -XX:+UseStringDeduplication -XX:TrimNativeHeapInterval=5000",
                maxMemMB, maxMemMB);
    }
}
