package dev.dragon.crosshair;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class CrosshairClient implements ClientModInitializer {
    public static KeyBinding TOGGLE_KEY;
    public static KeyBinding MENU_KEY;

    @Override
    public void onInitializeClient() {
        CrosshairConfig.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("custom_crosshair", "controls"));
        TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.custom_crosshair.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.custom_crosshair.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.wasPressed()) {
                CrosshairConfig.data.modEnabled = !CrosshairConfig.data.modEnabled;
                CrosshairConfig.save();
            }
            while (MENU_KEY.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new CrosshairScreen());
            }
        });
    }
}
