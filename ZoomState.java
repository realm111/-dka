package com.tpahere.betterzoom;

public final class ZoomState {

    public static final ZoomConfig CONFIG = new ZoomConfig();

    private static boolean toggled_on = false;
    private static double current_factor = 1.0;

    // true gdy zoom powinien byc aktywny w tym ticku (po uwzglednieniu hold/toggle)
    public static void update(boolean key_down_this_tick, boolean key_just_pressed) {
        boolean wants_zoom;
        if (CONFIG.hold_mode) {
            wants_zoom = key_down_this_tick;
        } else {
            if (key_just_pressed) {
                toggled_on = !toggled_on;
            }
            wants_zoom = toggled_on;
        }

        double target = wants_zoom ? CONFIG.zoom_factor : 1.0;
        current_factor += (target - current_factor) * CONFIG.smoothing_speed;

        // domyka male roznice, zeby nie zostac wiecznie na 0.999... zamiast 1.0
        if (Math.abs(current_factor - target) < 0.001) {
            current_factor = target;
        }
    }

    // mnoznik do zastosowania na FOV: fov / current_fov_divisor
    public static double get_fov_divisor() {
        return current_factor;
    }
}
