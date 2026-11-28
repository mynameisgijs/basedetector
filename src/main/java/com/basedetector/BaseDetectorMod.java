package com.basedetector;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import com.basedetector.gui.BaseDetectorScreen;

public class BaseDetectorMod implements ClientModInitializer {

    public static final String MOD_ID = "basedetector";
    public static ModConfig config = new ModConfig();
    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.basedetector.opengui",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "category.basedetector"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (guiKey.wasPressed()) {
                client.setScreen(new BaseDetectorScreen());
            }
            if (config.chunkDetectionEnabled) {
                ChunkScorer.tick(client);
            }
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (config.blockEspEnabled) {
                BlockESP.render(context);
            }
            if (config.chunkDetectionEnabled) {
                ChunkScorer.render(context);
            }
        });
    }
}
