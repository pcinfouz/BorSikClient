package com.borsik.client.config;

import java.util.List;

public record ServerProfile(
        String id,
        String primaryHost,
        int port,
        List<String> fallbackHosts,
        boolean autoReconnect,
        String presetConfigName
) {
    public static final ServerProfile MINESTAX = new ServerProfile(
            "minestax",
            "minestax.uz",
            25565,
            List.of("play.minestax.uz", "eu.minestax.uz", "articraft.uz"),
            true,
            "minestax.cfg"
    );

    public static final ServerProfile ARTICRAFT = new ServerProfile(
            "articraft",
            "articraft.uz",
            25565,
            List.of("play.articraft.uz", "minestax.uz"),
            true,
            "articraft.cfg"
    );

    public String resolveHost(int attemptIndex) {
        if (attemptIndex <= 0) {
            return primaryHost;
        }
        int fbIndex = attemptIndex - 1;
        if (fbIndex < fallbackHosts.size()) {
            return fallbackHosts.get(fbIndex);
        }
        return primaryHost;
    }
}
