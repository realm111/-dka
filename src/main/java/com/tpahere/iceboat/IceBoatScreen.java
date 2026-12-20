package com.tpahere.iceboat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.io.IOException;

public final class IceBoatScreen extends Screen {

    private static int selected_slot = 1;

    private ButtonWidget slot_label_button;
    private ButtonWidget status_button;

    public IceBoatScreen() {
        super(Text.literal("IceBoat"));
    }

    @Override
    protected void init() {
        int center_x = this.width / 2;
        int top = this.height / 2 - 70;
        int button_width = 160;
        int row_height = 24;

        // wiersz wyboru slotu: < [slot N] >
        this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), btn -> {
            selected_slot = selected_slot <= 1 ? IceBoatCommands.SLOT_COUNT : selected_slot - 1;
            refresh_labels();
        }).dimensions(center_x - button_width / 2 - 24, top, 20, row_height).build());

        this.slot_label_button = ButtonWidget.builder(Text.literal("slot " + selected_slot), btn -> {
        }).dimensions(center_x - button_width / 2, top, button_width, row_height).build();
        this.slot_label_button.active = false;
        this.addDrawableChild(this.slot_label_button);

        this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), btn -> {
            selected_slot = selected_slot >= IceBoatCommands.SLOT_COUNT ? 1 : selected_slot + 1;
            refresh_labels();
        }).dimensions(center_x + button_width / 2 + 4, top, 20, row_height).build());

        int row2 = top + row_height + 6;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("record"), btn -> {
            MinecraftClient client = MinecraftClient.getInstance();
            IceBoatCommands.RECORDER.start(client, selected_slot);
            refresh_labels();
        }).dimensions(center_x - button_width / 2, row2, button_width / 2 - 2, row_height).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("stop"), btn -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (IceBoatCommands.RECORDER.is_recording()) {
                try {
                    IceBoatCommands.RECORDER.stop_and_save(IceBoatCommands.config_dir_public());
                } catch (IOException ignored) {
                }
            }
            if (IceBoatCommands.PLAYER.is_playing()) {
                IceBoatCommands.PLAYER.stop(client);
            }
            if (IceBoatCommands.AUTOPILOT.is_enabled()) {
                IceBoatCommands.AUTOPILOT.set_enabled(false, client);
            }
            refresh_labels();
        }).dimensions(center_x + 2, row2, button_width / 2 - 2, row_height).build());

        int row3 = row2 + row_height + 6;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("play (auto-detect)"), btn -> {
            MinecraftClient client = MinecraftClient.getInstance();
            int slot = IceBoatCommands.PLAYER.find_best_slot(client, IceBoatCommands.config_dir_public(), IceBoatCommands.SLOT_COUNT);
            if (slot > 0) {
                IceBoatCommands.PLAYER.start(client, IceBoatCommands.config_dir_public(), slot);
            }
            refresh_labels();
        }).dimensions(center_x - button_width / 2, row3, button_width, row_height).build());

        int row4 = row3 + row_height + 6;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("play this slot"), btn -> {
            MinecraftClient client = MinecraftClient.getInstance();
            IceBoatCommands.PLAYER.start(client, IceBoatCommands.config_dir_public(), selected_slot);
            refresh_labels();
        }).dimensions(center_x - button_width / 2, row4, button_width, row_height).build());

        int row5 = row4 + row_height + 6;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("autopilot: toggle"), btn -> {
            MinecraftClient client = MinecraftClient.getInstance();
            IceBoatCommands.AUTOPILOT.set_enabled(!IceBoatCommands.AUTOPILOT.is_enabled(), client);
            refresh_labels();
        }).dimensions(center_x - button_width / 2, row5, button_width, row_height).build());

        int row6 = row5 + row_height + 10;
        this.status_button = ButtonWidget.builder(Text.literal(""), btn -> {
        }).dimensions(center_x - button_width / 2, row6, button_width, row_height).build();
        this.status_button.active = false;
        this.addDrawableChild(this.status_button);

        refresh_labels();
    }

    private void refresh_labels() {
        this.slot_label_button.setMessage(Text.literal("slot " + selected_slot));

        String status;
        if (IceBoatCommands.RECORDER.is_recording()) {
            status = "nagrywam...";
        } else if (IceBoatCommands.PLAYER.is_playing()) {
            status = "odtwarzam...";
        } else if (IceBoatCommands.AUTOPILOT.is_enabled()) {
            status = "autopilot ON";
        } else {
            status = "bezczynnie";
        }
        this.status_button.setMessage(Text.literal(status));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 92, 0xFFFFFF);
        refresh_labels();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
