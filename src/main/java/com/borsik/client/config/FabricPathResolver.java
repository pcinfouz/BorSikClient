package com.borsik.client.config;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public final class FabricPathResolver {
    private FabricPathResolver() {
    }

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir().resolve("borsik");
    }
}
