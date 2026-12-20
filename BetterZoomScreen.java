package com.tpahere.betterzoom;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class BetterZoomScreen extends Screen {

    private ButtonWidget zoom_amount_button;
    private ButtonWidget smoothing_button;
    private ButtonWidget mode_button;

    public BetterZoomScreen() {
        super(Text.literal("BetterZoom"));
    }

    @Override
    protected void init() {
        int center_x = this.width / 2;
        int top = this.height / 2 - 60;
        int width = 200;
        int row_h = 24;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("-"), btn -> {
            ZoomState.CONFIG.zoom_factor = Math.max(1.5, ZoomState.CONFIG.zoom_factor - 0.5);
            refresh_labels();
        }).dimensions(center_x - width / 2 - 24, top, 20, row_h).build());

        this.zoom_amount_button = ButtonWidget.builder(Text.literal(""), btn -> {
        }).dimensions(center_x - width / 2, top, width, row_h).build();
        this.zoom_amount_button.active = false;
        this.addDrawableChild(this.zoom_amount_button);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("+"), btn -> {
            ZoomState.CONFIG.zoom_factor = Math.min(16.0, ZoomState.CONFIG.zoom_factor + 0.5);
            refresh_labels();
        }).dimensions(center_x + width / 2 + 4, top, 20, row_h).build());

        int row2 = top + row_h + 6;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("-"), btn -> {
            ZoomState.CONFIG.smoothing_speed = Math.max(0.05, ZoomState.CONFIG.smoothing_speed - 0.05);
            refresh_labels();
        }).dimensions(center_x - width / 2 - 24, row2, 20, row_h).build());

        this.smoothing_button = ButtonWidget.builder(Text.literal(""), btn -> {
        }).dimensions(center_x - width / 2, row2, width, row_h).build();
        this.smoothing_button.active = false;
        this.addDrawableChild(this.smoothing_button);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("+"), btn -> {
            ZoomState.CONFIG.smoothing_speed = Math.min(1.0, ZoomState.CONFIG.smoothing_speed + 0.05);
            refresh_labels();
        }).dimensions(center_x + width / 2 + 4, row2, 20, row_h).build());

        int row3 = row2 + row_h + 10;
        this.mode_button = ButtonWidget.builder(Text.literal(""), btn -> {
            ZoomState.CONFIG.hold_mode = !ZoomState.CONFIG.hold_mode;
            refresh_labels();
        }).dimensions(center_x - width / 2, row3, width, row_h).build();
        this.addDrawableChild(this.mode_button);

        int row4 = row3 + row_h + 10;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("zamknij"), btn -> {
            this.close();
        }).dimensions(center_x - width / 2, row4, width, row_h).build());

        refresh_labels();
    }

    private void refresh_labels() {
        this.zoom_amount_button.setMessage(
            Text.literal("zoom: " + String.format("%.1f", ZoomState.CONFIG.zoom_factor) + "x"));
        this.smoothing_button.setMessage(
            Text.literal("plynnosc: " + String.format("%.2f", ZoomState.CONFIG.smoothing_speed)));
        this.mode_button.setMessage(
            Text.literal("tryb: " + (ZoomState.CONFIG.hold_mode ? "przytrzymaj" : "przelacznik")));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 82, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
