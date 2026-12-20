package com.tpahere.betterzoom;

public final class ZoomConfig {
    public double zoom_factor = 4.0;       // ile razy zmniejszyc FOV, uncalibrated
    public double smoothing_speed = 0.35;  // 0..1, wyzej = szybsze dojscie do docelowego zoomu
    public boolean hold_mode = true;       // true = trzymaj zeby zoomowac, false = przelacznik
}
