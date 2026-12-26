package com.borsik.client.ui;

import com.borsik.client.BorsikClient;
import com.borsik.client.config.ServerProfile;
import com.borsik.client.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {
    private final BorsikClient clientApp;

    public ClickGuiScreen(BorsikClient clientApp) {
        super(Text.literal("Borsik ClickGUI"));
        this.clientApp = clientApp;
    }

    @Override
    protected void init() {
        int x = 24;
        int y = 36;

        for (Module m : clientApp.getModuleManager().getModules()) {
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(m.getDisplayName() + ": " + (m.isEnabled() ? "ON" : "OFF")),
                    btn -> {
                        m.toggle();
                        clearAndInit();
                    }
            ).dimensions(x, y, 180, 20).build());
            y += 26;
        }

        ServerProfile active = clientApp.getConfigManager().getActiveProfile();
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Profile: " + active.primaryHost()),
                btn -> {
                    ServerProfile next = active == ServerProfile.MINESTAX
                            ? ServerProfile.ARTICRAFT
                            : ServerProfile.MINESTAX;
                    clientApp.getConfigManager().switchProfile(next);
                    clearAndInit();
                }
        ).dimensions(x, y + 8, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Music: " + (clientApp.getMusicManager().isPlaying() ? "Pause" : "Play")),
                btn -> {
                    clientApp.getMusicManager().togglePlay();
                    clearAndInit();
                }
        ).dimensions(x, y + 34, 110, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Next Track"),
                btn -> {
                    clientApp.getMusicManager().nextTrack();
                    clearAndInit();
                }
        ).dimensions(x + 116, y + 34, 104, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Save default.cfg"),
                btn -> clientApp.getConfigManager().saveCfg("default.cfg", clientApp.getModuleManager())
        ).dimensions(x, y + 60, 150, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(14, 14, width - 14, height - 14, 0xCC071A12);
        context.drawBorder(14, 14, width - 28, height - 28, 0xFF22C55E);
        context.drawTextWithShadow(textRenderer, "Borsik Client v1.0 (26.2)", 24, 20, 0xFF4ADE80);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
