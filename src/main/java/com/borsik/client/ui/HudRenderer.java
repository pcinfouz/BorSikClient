package com.borsik.client.ui;

import com.borsik.client.BorsikClient;
import com.borsik.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class HudRenderer {
    private final BorsikClient clientApp;

    public HudRenderer(BorsikClient clientApp) {
        this.clientApp = clientApp;
    }

    public void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options.hudHidden) {
            return;
        }

        Module hudModule = clientApp.getModuleManager().getModules().stream()
                .filter(m -> "hud".equals(m.getId()))
                .findFirst()
                .orElse(null);
        if (hudModule == null || !hudModule.isEnabled()) {
            return;
        }

        String host = clientApp.getConfigManager().getActiveProfile().primaryHost();
        String track = clientApp.getMusicManager().getCurrentTrackName();
        int y = 8;

        context.drawTextWithShadow(mc.textRenderer, "BORSIK v1.0 | " + host, 8, y, 0xFF4ADE80);
        y += 11;
        context.drawTextWithShadow(mc.textRenderer, "♪ " + track, 8, y, 0xFF22C55E);

        for (Module m : clientApp.getModuleManager().getModules()) {
            if (m.isEnabled() && !"hud".equals(m.getId())) {
                y += 11;
                context.drawTextWithShadow(mc.textRenderer, "+ " + m.getDisplayName(), 8, y, 0xFF22C55E);
            }
        }
    }
}
