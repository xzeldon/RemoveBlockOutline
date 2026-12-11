package ru.xzeldon.removeblockoutline;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.xzeldon.removeblockoutline.config.RemoveBlockOutlineConfig;

import java.io.IOException;

public class RemoveBlockOutlineClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("removeblockoutline");

    private static KeyBinding toggleKeybind;

    public static RemoveBlockOutlineConfig CONFIG;

    @Override
    public void onInitializeClient() {
        CONFIG = new RemoveBlockOutlineConfig(FabricLoader.getInstance().getConfigDir().resolve("removeblockoutline.properties"));

        try {
            CONFIG.initialize();
        } catch (IOException e) {
            LOGGER.error("Failed to initialize configuration, default values will be used instead");
            LOGGER.error("", e);
        }

        toggleKeybind = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("removeblockoutline.keybind.toggle",
                        InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_GRAVE_ACCENT,
                        "category.removeblockoutline.keybinds")
        );
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, hitResult) -> CONFIG.isEnableBlockOutline());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKeybind.wasPressed()) {
                if (CONFIG.isEnableBlockOutline()) {
                    CONFIG.setEnableBlockOutline(false);
                    try {
                        CONFIG.save();
                    } catch (IOException e) {
                        LOGGER.error("Failed to save configuration");
                        LOGGER.error("", e);
                    }
                } else {
                    CONFIG.setEnableBlockOutline(true);
                    try {
                        CONFIG.save();
                    } catch (IOException e) {
                        LOGGER.error("Failed to save configuration");
                        LOGGER.error("", e);
                    }
                }
            }
        });
    }
}
