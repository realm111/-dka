package com.tpahere.iceboat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;

public final class BoatRouteRecorder {

    private boolean recording = false;
    private int target_slot = -1;
    private BoatRouteData data;

    public boolean is_recording() {
        return recording;
    }

    public void start(MinecraftClient client, int slot) {
        if (client.player == null) return;
        data = new BoatRouteData();
        data.set_anchor(client.player.getBlockPos());
        target_slot = slot;
        recording = true;
    }

    public void tick(MinecraftClient client) {
        if (!recording || client.player == null) return;
        GameOptions options = client.options;
        data.ticks.add(new BoatRouteData.Tick(
            options.forwardKey.isPressed(),
            options.leftKey.isPressed(),
            options.rightKey.isPressed()
        ));
    }

    public int stop_and_save(java.nio.file.Path config_dir) throws java.io.IOException {
        recording = false;
        if (data == null || target_slot < 0) return -1;
        data.save(BoatRouteData.slot_file(config_dir, target_slot));
        int saved_ticks = data.ticks.size();
        data = null;
        return saved_ticks;
    }
}
