package com.tpahere.iceboat;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Path;

import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class IceBoatCommands {

    public static final int SLOT_COUNT = 8;
    public static final BoatRouteRecorder RECORDER = new BoatRouteRecorder();
    public static final BoatRoutePlayer PLAYER = new BoatRoutePlayer();
    public static final IceAutopilot AUTOPILOT = new IceAutopilot();

    private static Path config_dir() {
        return MinecraftClient.getInstance().runDirectory.toPath()
            .resolve("config").resolve("tpahere").resolve("iceboat");
    }

    // dostep dla IceBoatScreen (GUI) bez duplikowania sciezki
    public static Path config_dir_public() {
        return config_dir();
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
            dispatcher.register(literal("iceboat")
                .then(literal("record")
                    .then(argument("slot", IntegerArgumentType.integer(1, SLOT_COUNT))
                        .executes(ctx -> {
                            int slot = getInteger(ctx, "slot");
                            RECORDER.start(MinecraftClient.getInstance(), slot);
                            feedback(ctx.getSource(), "nagrywam slot " + slot + ", /iceboat stop zeby zapisac");
                            return 1;
                        })))
                .then(literal("play")
                    .executes(ctx -> {
                        MinecraftClient client = MinecraftClient.getInstance();
                        int slot = PLAYER.find_best_slot(client, config_dir(), SLOT_COUNT);
                        if (slot < 0) {
                            feedback(ctx.getSource(), "nie znalazlem pasujacego slotu w poblizu");
                            return 0;
                        }
                        boolean started = PLAYER.start(client, config_dir(), slot);
                        feedback(ctx.getSource(), started
                            ? "odtwarzam slot " + slot
                            : "nie udalo sie wystartowac - jestes w lodce?");
                        return started ? 1 : 0;
                    })
                    .then(argument("slot", IntegerArgumentType.integer(1, SLOT_COUNT))
                        .executes(ctx -> {
                            MinecraftClient client = MinecraftClient.getInstance();
                            int slot = getInteger(ctx, "slot");
                            boolean started = PLAYER.start(client, config_dir(), slot);
                            feedback(ctx.getSource(), started
                                ? "odtwarzam slot " + slot
                                : "nie udalo sie wystartowac - jestes w lodce?");
                            return started ? 1 : 0;
                        })))
                .then(literal("auto")
                    .then(literal("on").executes(ctx -> {
                        AUTOPILOT.set_enabled(true, MinecraftClient.getInstance());
                        feedback(ctx.getSource(), "autopilot wlaczony - trzyma sie zwyklego lodu");
                        return 1;
                    }))
                    .then(literal("off").executes(ctx -> {
                        AUTOPILOT.set_enabled(false, MinecraftClient.getInstance());
                        feedback(ctx.getSource(), "autopilot wylaczony");
                        return 1;
                    })))
                .then(literal("stop")
                    .executes(ctx -> {
                        MinecraftClient client = MinecraftClient.getInstance();
                        if (RECORDER.is_recording()) {
                            try {
                                int saved = RECORDER.stop_and_save(config_dir());
                                feedback(ctx.getSource(), "zapisano " + saved + " tickow");
                            } catch (IOException e) {
                                feedback(ctx.getSource(), "blad zapisu: " + e.getMessage());
                            }
                        }
                        if (PLAYER.is_playing()) {
                            PLAYER.stop(client);
                            feedback(ctx.getSource(), "zatrzymano odtwarzanie");
                        }
                        if (AUTOPILOT.is_enabled()) {
                            AUTOPILOT.set_enabled(false, client);
                            feedback(ctx.getSource(), "autopilot wylaczony");
                        }
                        return 1;
                    })));
        });
    }

    private static void feedback(FabricClientCommandSource source, String message) {
        source.sendFeedback(Text.literal("[IceBoat] " + message));
    }
}
