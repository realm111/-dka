package com.tpahere.iceboat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.util.math.BlockPos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class BoatRouteData {

    public static final class Tick {
        public boolean forward;
        public boolean left;
        public boolean right;

        public Tick(boolean forward, boolean left, boolean right) {
            this.forward = forward;
            this.left = left;
            this.right = right;
        }
    }

    private static final Gson GSON = new GsonBuilder().create();

    public int anchor_x;
    public int anchor_y;
    public int anchor_z;
    public final List<Tick> ticks = new ArrayList<>();

    public void set_anchor(BlockPos pos) {
        anchor_x = pos.getX();
        anchor_y = pos.getY();
        anchor_z = pos.getZ();
    }

    public double distance_to(BlockPos pos) {
        double dx = pos.getX() - anchor_x;
        double dz = pos.getZ() - anchor_z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static Path slot_file(Path config_dir, int slot) {
        return config_dir.resolve("iceboat_slot_" + slot + ".json");
    }

    public void save(Path file) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, GSON.toJson(this));
    }

    public static BoatRouteData load(Path file) throws IOException {
        String json = Files.readString(file);
        return GSON.fromJson(json, BoatRouteData.class);
    }

    public static boolean exists(Path config_dir, int slot) {
        return Files.exists(slot_file(config_dir, slot));
    }
}
