package com.tpahere.iceboat;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public final class IceAutopilot {

    // odleglosc "patrzenia" przed lodka i rozstaw lewo/prawo - uncalibrated,
    // dostosuj do predkosci lodki na swoim torze
    private static final double LOOK_AHEAD_BLOCKS = 3.0;
    private static final double LATERAL_OFFSET_BLOCKS = 1.0;

    // strefa wykrywania innych graczy/lodek do ominiecia - uncalibrated,
    // dostosuj pod gestosc ruchu na torze
    private static final double AVOID_FORWARD_BLOCKS = 5.0;
    private static final double AVOID_LATERAL_BLOCKS = 2.5;
    private static final double AVOID_BOX_HEIGHT = 2.0;

    private boolean enabled = false;

    public boolean is_enabled() {
        return enabled;
    }

    public void set_enabled(boolean value, MinecraftClient client) {
        enabled = value;
        if (!value) {
            release_keys(client.options);
        }
    }

    public void tick(MinecraftClient client) {
        if (!enabled || client.player == null || client.world == null) return;

        if (!(client.player.getVehicle() instanceof BoatEntity boat)) {
            // nie w lodce - wylacz sie sam, nie trzymaj wciskiwetych klawiszy w pustke
            set_enabled(false, client);
            return;
        }

        World world = client.world;
        GameOptions options = client.options;

        float yaw = boat.getYaw();
        double rad = Math.toRadians(yaw);
        // konwencja yaw Minecrafta: 0 = poludnie (+Z); zweryfikuj znak left/right
        // eksperymentalnie na torze, bo kierunek bywa mylacy
        double forward_x = -Math.sin(rad);
        double forward_z = Math.cos(rad);
        double right_x = Math.cos(rad);
        double right_z = Math.sin(rad);

        Vec3d pos = boat.getPos();

        // priorytet 1: inni gracze/lodki na drodze - omijanie ma pierwszenstwo
        // przed trzymaniem sie srodka lodu, bo kolizja jest gorsza niz zjazd
        // o pol bloku w bok
        Double obstacle_lateral = find_nearest_obstacle_lateral_offset(
            world, boat, pos, forward_x, forward_z, right_x, right_z);

        if (obstacle_lateral != null) {
            options.forwardKey.setPressed(true);
            if (obstacle_lateral >= 0) {
                // przeszkoda po prawej -> skrecaj w lewo
                options.leftKey.setPressed(true);
                options.rightKey.setPressed(false);
            } else {
                options.leftKey.setPressed(false);
                options.rightKey.setPressed(true);
            }
            return;
        }

        boolean center_ice = is_regular_ice(world, sample_block_below(
            pos, forward_x * LOOK_AHEAD_BLOCKS, forward_z * LOOK_AHEAD_BLOCKS));
        boolean left_ice = is_regular_ice(world, sample_block_below(
            pos, forward_x * LOOK_AHEAD_BLOCKS - right_x * LATERAL_OFFSET_BLOCKS,
            forward_z * LOOK_AHEAD_BLOCKS - right_z * LATERAL_OFFSET_BLOCKS));
        boolean right_ice = is_regular_ice(world, sample_block_below(
            pos, forward_x * LOOK_AHEAD_BLOCKS + right_x * LATERAL_OFFSET_BLOCKS,
            forward_z * LOOK_AHEAD_BLOCKS + right_z * LATERAL_OFFSET_BLOCKS));

        if (!center_ice && !left_ice && !right_ice) {
            release_keys(options);
            return;
        }

        options.forwardKey.setPressed(true);

        if (center_ice) {
            options.leftKey.setPressed(false);
            options.rightKey.setPressed(false);
        } else if (left_ice) {
            options.leftKey.setPressed(true);
            options.rightKey.setPressed(false);
        } else {
            options.leftKey.setPressed(false);
            options.rightKey.setPressed(true);
        }
    }

    /**
     * Szuka najblizszej (po dystansie "do przodu") innej lodki/gracza w stozku
     * przed naszą lodka. Zwraca przesuniecie boczne (dodatnie = po prawej,
     * ujemne = po lewej) wzgledem naszego kierunku jazdy, albo null jesli nic
     * nie ma w strefie zagrozenia.
     */
    private Double find_nearest_obstacle_lateral_offset(
        World world, BoatEntity own_boat, Vec3d pos,
        double forward_x, double forward_z, double right_x, double right_z) {

        Box search_box = new Box(
            pos.x - AVOID_FORWARD_BLOCKS - AVOID_LATERAL_BLOCKS,
            pos.y - AVOID_BOX_HEIGHT,
            pos.z - AVOID_FORWARD_BLOCKS - AVOID_LATERAL_BLOCKS,
            pos.x + AVOID_FORWARD_BLOCKS + AVOID_LATERAL_BLOCKS,
            pos.y + AVOID_BOX_HEIGHT,
            pos.z + AVOID_FORWARD_BLOCKS + AVOID_LATERAL_BLOCKS
        );

        List<Entity> candidates = world.getOtherEntities(own_boat, search_box, entity ->
            entity != own_boat.getFirstPassenger()
                && (entity instanceof PlayerEntity || entity instanceof BoatEntity)
        );

        double best_forward_distance = Double.MAX_VALUE;
        Double best_lateral = null;

        for (Entity entity : candidates) {
            // lodka z pasazerem to tak naprawde ten sam obiekt co gracz w niej -
            // pomijamy wlasna lodke/samego siebie podwojnie dla bezpieczenstwa
            if (entity == own_boat || entity.getVehicle() == own_boat) continue;

            double dx = entity.getX() - pos.x;
            double dz = entity.getZ() - pos.z;

            double forward_distance = dx * forward_x + dz * forward_z;
            double lateral_distance = dx * right_x + dz * right_z;

            if (forward_distance <= 0 || forward_distance > AVOID_FORWARD_BLOCKS) continue;
            if (Math.abs(lateral_distance) > AVOID_LATERAL_BLOCKS) continue;

            if (forward_distance < best_forward_distance) {
                best_forward_distance = forward_distance;
                best_lateral = lateral_distance;
            }
        }

        return best_lateral;
    }

    private BlockPos sample_block_below(Vec3d origin, double dx, double dz) {
        return BlockPos.ofFloored(origin.x + dx, origin.y - 1, origin.z + dz);
    }

    private boolean is_regular_ice(World world, BlockPos pos) {
        if (!world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) return false;
        // tylko Blocks.ICE - BLUE_ICE i PACKED_ICE celowo pominiete
        return world.getBlockState(pos).isOf(Blocks.ICE);
    }

    private void release_keys(GameOptions options) {
        options.forwardKey.setPressed(false);
        options.leftKey.setPressed(false);
        options.rightKey.setPressed(false);
    }
}
