package com.tpahere.betterzoom;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Oba bindy sa normalnymi, oficjalnymi KeyBinding - widoczne i zmienialne
 * w Opcje -> Sterowanie (kategoria "BetterZoom"), bo to zwykla funkcja,
 * nie ma potrzeby jej ukrywac.
 */
public final class ZoomKeyBindings {

    public static final KeyBinding OPEN_GUI_KEY = new KeyBinding(
        "key.betterzoom.open_gui",
        InputUtil.Type.KEYSYM,
        GLFW.GLFW_KEY_L,
        "key.categories.betterzoom"
    );

    public static final KeyBinding ZOOM_KEY = new KeyBinding(
        "key.betterzoom.zoom",
        InputUtil.Type.KEYSYM,
        GLFW.GLFW_KEY_Z,
        "key.categories.betterzoom"
    );

    public static void register() {
        KeyBindingHelper.registerKeyBinding(OPEN_GUI_KEY);
        KeyBindingHelper.registerKeyBinding(ZOOM_KEY);

        ClientTickEvents.END_CLIENT_TICK.register(ZoomKeyBindings::tick);
    }

    private static void tick(MinecraftClient client) {
        boolean just_pressed = ZOOM_KEY.wasPressed();
        boolean held_down = ZOOM_KEY.isPressed();
        ZoomState.update(held_down, just_pressed);

        while (OPEN_GUI_KEY.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new BetterZoomScreen());
            }
        }
    }
}
