package com.tpahere.iceboat;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/**
 * Klawisz otwierajacy GUI NIE jest rejestrowany jako KeyBinding, wiec nie
 * pojawia sie w Opcje -> Sterowanie i nie da sie go stamtad przypisac na nowo.
 * To swiadomy wybor: czytamy stan klawisza bezposrednio z GLFW zamiast przez
 * Fabric KeyBindingHelper. Jesli kiedys zechcesz, zeby byl widoczny i zmienialny
 * jak normalny bind, wroc do wersji z KeyBindingHelper (ta z poprzedniej paczki).
 */
public final class IceBoatKeyBindings {

    private static final int GUI_KEY = GLFW.GLFW_KEY_C;
    private static boolean was_down = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long window_handle = client.getWindow().getHandle();
            boolean is_down = GLFW.glfwGetKey(window_handle, GUI_KEY) == GLFW.GLFW_PRESS;

            if (is_down && !was_down && client.currentScreen == null) {
                client.setScreen(new IceBoatScreen());
            }
            was_down = is_down;
        });
    }
}
