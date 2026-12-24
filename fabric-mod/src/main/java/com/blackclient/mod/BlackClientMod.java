package com.blackclient.mod;

import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.hud.HudManager;
import com.blackclient.mod.modules.ModuleManager;
import com.blackclient.mod.screens.BlackModMenuScreen;
import com.blackclient.mod.screens.HudEditorScreen;
import com.blackclient.utilities.BrandInfo;
import com.blackclient.utilities.LoggerUtil;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Main client entrypoint for the Black Client Fabric 1.21.11 mod.
 * Connects shared config, registers keybinds, HUD elements, and module ticks.
 */
public class BlackClientMod implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(BrandInfo.MOD_ID, "main"));

    private static KeyMapping openMenuKey;
    private static KeyMapping openHudEditorKey;
    private static KeyMapping zoomKey;

    @Override
    public void onInitializeClient() {
        LoggerUtil.info("BlackClient", "Initializing " + BrandInfo.NAME + " v" + BrandInfo.VERSION + " (MC " + BrandInfo.TARGET_MC_VERSION + ")");

        // Load shared config (~/.blackclient/config.json) and apply to all modules
        ModConfigBridge.load();
        ModuleManager.get().loadAllFromConfig();

        // Register keybinds
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.blackclient.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));
        openHudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.blackclient.hud_editor",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                CATEGORY
        ));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.blackclient.zoom",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                CATEGORY
        ));

        // Register Black Client HUD layer via modern Fabric HudElementRegistry
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(BrandInfo.MOD_ID, "hud_overlay"),
                (graphics, deltaTracker) -> HudManager.get().renderAll(graphics, Minecraft.getInstance())
        );

        // Client tick loop for modules and keybind actions
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                client.setScreen(new BlackModMenuScreen());
            }
            while (openHudEditorKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new HudEditorScreen(null));
                }
            }
            ModuleManager.get().zoom.setZooming(zoomKey.isDown());
            ModuleManager.get().onClientTick();
        });

        LoggerUtil.info("BlackClient", "Loaded " + ModuleManager.get().all().size() + " modules and " + HudManager.get().widgets().size() + " HUD widgets.");
    }
}
