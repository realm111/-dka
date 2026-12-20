package com.tpahere.iceboat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.vehicle.BoatEntity;

import java.nio.file.Path;

public final class BoatRoutePlayer {

    private boolean playing = false;
    private BoatRouteData data;
    private int tick_index = 0;

    public boolean is_playing() {
        return playing;
    }

    // wybiera slot najblizszy aktualnej pozycji gracza sposrod zapisanych tras
    public int find_best_slot(MinecraftClient client, Path config_dir, int slot_count) {
        if (client.player == null) return -1;
        int best_slot = -1;
        double best_distance = Double.MAX_VALUE;

        for (int slot = 1; slot <= slot_count; slot++) {
            if (!BoatRouteData.exists(config_dir, slot)) continue;
            try {
                BoatRouteData candidate = BoatRouteData.load(BoatRouteData.slot_file(config_dir, slot));
                double distance = candidate.distance_to(client.player.getBlockPos());
                if (distance < best_distance) {
                    best_distance = distance;
                    best_slot = slot;
                }
            } catch (Exception ignored) {
            }
        }
        return best_slot;
    }

    public boolean start(MinecraftClient client, Path config_dir, int slot) {
        if (client.player == null) return false;
        if (!(client.player.getVehicle() instanceof BoatEntity)) return false;
        try {
            data = BoatRouteData.load(BoatRouteData.slot_file(config_dir, slot));
        } catch (Exception e) {
            return false;
        }
        tick_index = 0;
        playing = true;
        return true;
    }

    public void tick(MinecraftClient client) {
        if (!playing || client.player == null) {
            return;
        }
        GameOptions options = client.options;

        // bezpieczenstwo: jesli gracz wysiadl z lodki, przerwij i puszczaj klawisze
        if (!(client.player.getVehicle() instanceof BoatEntity)) {
            stop(client);
            return;
        }

        if (tick_index >= data.ticks.size()) {
            stop(client);
            return;
        }

        BoatRouteData.Tick frame = data.ticks.get(tick_index);
        options.forwardKey.setPressed(frame.forward);
        options.leftKey.setPressed(frame.left);
        options.rightKey.setPressed(frame.right);
        tick_index++;
    }

    public void stop(MinecraftClient client) {
        playing = false;
        if (client.options != null) {
            // zawsze puszczaj klawisze na stop, zeby nie zostawic zaciecia na W/A/D
            client.options.forwardKey.setPressed(false);
            client.options.leftKey.setPressed(false);
            client.options.rightKey.setPressed(false);
        }
    }
}
