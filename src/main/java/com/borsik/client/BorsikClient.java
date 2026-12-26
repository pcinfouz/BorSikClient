package com.borsik.client;

import com.borsik.client.audio.MusicManager;
import com.borsik.client.config.ConfigManager;
import com.borsik.client.config.FabricPathResolver;
import com.borsik.client.module.ModuleManager;
import com.borsik.client.ui.ClickGuiScreen;
import com.borsik.client.ui.HudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BorsikClient implements ClientModInitializer {
    public static final String MOD_ID = "borsik";
    public static final String VERSION = "26.2-1.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger("BorsikClient");

    private static BorsikClient instance;

    private ConfigManager configManager;
    private MusicManager musicManager;
    private ModuleManager moduleManager;
    private HudRenderer hudRenderer;
    private KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        instance = this;
        LOGGER.info("Initializing Borsik Client v{}", VERSION);

        this.configManager = new ConfigManager(FabricPathResolver.configDir());
        this.configManager.loadOrCreateDefaults();

        this.musicManager = new MusicManager(FabricPathResolver.configDir().resolve("music"));
        this.musicManager.scanTracks();
        this.musicManager.setVolume(parseFloat(this.configManager.get("music.volume", "0.35f"), 0.35f));

        this.moduleManager = new ModuleManager();
        this.moduleManager.registerDefaults();
        this.configManager.applyToModules(this.moduleManager);

        this.hudRenderer = new HudRenderer(this);

        this.openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.borsik.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.borsik"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        HudRenderCallback.EVENT.register((drawContext, tickDelta) ->
                this.hudRenderer.render(drawContext)
        );
    }

    private void onClientTick(MinecraftClient client) {
        if (client.player == null) {
            return;
        }
        while (openGuiKey.wasPressed()) {
            client.setScreen(new ClickGuiScreen(this));
        }
        moduleManager.onTick();
        musicManager.tick();
    }

    private float parseFloat(String raw, float fallback) {
        try {
            return Float.parseFloat(raw.trim());
        } catch (Exception ignored) {
            return fallback;
        }
    }

    public static BorsikClient getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MusicManager getMusicManager() {
        return musicManager;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }
}
