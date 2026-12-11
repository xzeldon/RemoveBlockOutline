package ru.xzeldon.removeblockoutline;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
//? if >=1.21.10 && <26.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
*///?} else if <1.21.9 {
/*import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else if >=1.21.9 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.xzeldon.removeblockoutline.config.RemoveBlockOutlineConfig;

import java.io.IOException;

public class RemoveBlockOutlineClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("removeblockoutline");

    private static KeyMapping toggleKeybind;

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

        //? if >=1.21.11 {
        KeyMapping toggle = new KeyMapping("removeblockoutline.keybind.toggle", InputConstants.KEY_GRAVE,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("removeblockoutline", "keybinds")));
        //?} else if >=1.21.9 {
        /*KeyMapping toggle = new KeyMapping("removeblockoutline.keybind.toggle", InputConstants.KEY_GRAVE,
                KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath("removeblockoutline", "keybinds")));
        *///?} else {
        /*KeyMapping toggle = new KeyMapping("removeblockoutline.keybind.toggle",
                InputConstants.Type.KEYSYM, InputConstants.KEY_GRAVE, "category.removeblockoutline.keybinds");
        *///?}

        //? if >=26.1 {
        toggleKeybind = KeyMappingHelper.registerKeyMapping(toggle);
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> CONFIG.isEnableBlockOutline());
        //?} else {
        /*toggleKeybind = KeyBindingHelper.registerKeyBinding(toggle);
        *///?}
        //? if (>=1.21.10 && <26.1) || <1.21.9 {
        /*WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> CONFIG.isEnableBlockOutline());
        *///?}

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKeybind.consumeClick()) {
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
