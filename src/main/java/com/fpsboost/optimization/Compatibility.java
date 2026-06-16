package com.fpsboost.optimization;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Set;

public final class Compatibility {
    private static final Set<String> OPTIMIZATION_MODS = Set.of(
            "lithium",
            "sodium",
            "starlight",
            "modernfix",
            "ferritecore",
            "c2me",
            "entityculling",
            "krypton",
            "noisium"
    );

    private static boolean otherOptimizerLoaded;

    private Compatibility() {
    }

    public static void detect() {
        FabricLoader loader = FabricLoader.getInstance();
        otherOptimizerLoaded = OPTIMIZATION_MODS.stream().anyMatch(loader::isModLoaded);
    }

    public static boolean otherOptimizerLoaded() {
        return otherOptimizerLoaded;
    }

    public static int compatibilityCadenceMultiplier() {
        return otherOptimizerLoaded ? 2 : 1;
    }
}
