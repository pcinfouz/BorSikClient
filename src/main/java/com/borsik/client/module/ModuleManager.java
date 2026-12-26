package com.borsik.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void registerDefaults() {
        modules.clear();
        modules.add(new Module("hud", "HUD Overlay", true));
        modules.add(new Module("waypoints", "Waypoints", true));
        modules.add(new Module("autopilot", "AutoPilot", false));
    }

    public void onTick() {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onTick();
            }
        }
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }
}
