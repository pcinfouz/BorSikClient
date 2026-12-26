package com.borsik.client.config;

import com.borsik.client.BorsikClient;
import com.borsik.client.module.Module;
import com.borsik.client.module.ModuleManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {
    private final Path baseDir;
    private final Map<String, String> values = new LinkedHashMap<>();
    private ServerProfile activeProfile = ServerProfile.MINESTAX;

    public ConfigManager(Path baseDir) {
        this.baseDir = baseDir;
    }

    public void loadOrCreateDefaults() {
        try {
            Files.createDirectories(baseDir);
            Path defaultCfg = baseDir.resolve("default.cfg");
            if (!Files.exists(defaultCfg)) {
                writeDefaultConfig(defaultCfg, ServerProfile.MINESTAX);
            }
            Path minestaxCfg = baseDir.resolve(ServerProfile.MINESTAX.presetConfigName());
            if (!Files.exists(minestaxCfg)) {
                writeDefaultConfig(minestaxCfg, ServerProfile.MINESTAX);
            }
            Path articraftCfg = baseDir.resolve(ServerProfile.ARTICRAFT.presetConfigName());
            if (!Files.exists(articraftCfg)) {
                writeDefaultConfig(articraftCfg, ServerProfile.ARTICRAFT);
            }
            loadCfg(defaultCfg);
        } catch (IOException e) {
            BorsikClient.LOGGER.error("Failed to initialize .cfg directory", e);
        }
    }

    public void loadCfg(Path cfgPath) {
        values.clear();
        try {
            List<String> lines = Files.readAllLines(cfgPath, StandardCharsets.UTF_8);
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int idx = line.indexOf('=');
                values.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
            }
            String profileId = values.getOrDefault("profile", "minestax");
            this.activeProfile = "articraft".equalsIgnoreCase(profileId)
                    ? ServerProfile.ARTICRAFT
                    : ServerProfile.MINESTAX;
        } catch (IOException e) {
            BorsikClient.LOGGER.error("Failed to read cfg: {}", cfgPath, e);
        }
    }

    public void saveCfg(String fileName, ModuleManager moduleManager) {
        Path target = baseDir.resolve(fileName);
        Map<String, String> out = new LinkedHashMap<>(values);
        out.put("profile", activeProfile.id());
        out.put("host", activeProfile.primaryHost());
        out.put("port", String.valueOf(activeProfile.port()));
        out.put("fallbacks", String.join(",", activeProfile.fallbackHosts()));
        out.put("autoReconnect", String.valueOf(activeProfile.autoReconnect()));
        for (Module m : moduleManager.getModules()) {
            out.put("module." + m.getId(), String.valueOf(m.isEnabled()));
        }

        StringBuilder sb = new StringBuilder("# Borsik Client v1.0 CFG\n");
        out.forEach((k, v) -> sb.append(k).append('=').append(v).append('\n'));

        try {
            Files.createDirectories(baseDir);
            Files.writeString(target, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            BorsikClient.LOGGER.error("Failed to save cfg: {}", target, e);
        }
    }

    public void applyToModules(ModuleManager moduleManager) {
        for (Module m : moduleManager.getModules()) {
            String raw = values.get("module." + m.getId());
            if (raw != null) {
                m.setEnabled(Boolean.parseBoolean(raw));
            }
        }
    }

    private void writeDefaultConfig(Path target, ServerProfile profile) throws IOException {
        String content = """
                # Borsik Client v1.0 Config
                profile=%s
                host=%s
                port=%d
                fallbacks=%s
                autoReconnect=%s
                hud.enabled=true
                music.volume=0.35
                module.hud=true
                module.waypoints=true
                module.autopilot=false
                """.formatted(
                profile.id(),
                profile.primaryHost(),
                profile.port(),
                String.join(",", profile.fallbackHosts()),
                profile.autoReconnect()
        );
        Files.writeString(target, content, StandardCharsets.UTF_8);
    }

    public ServerProfile getActiveProfile() {
        return activeProfile;
    }

    public void switchProfile(ServerProfile profile) {
        this.activeProfile = profile;
        values.put("profile", profile.id());
        values.put("host", profile.primaryHost());
        values.put("port", String.valueOf(profile.port()));
        values.put("fallbacks", String.join(",", profile.fallbackHosts()));
    }

    public String get(String key, String def) {
        return values.getOrDefault(key, def);
    }
}
