package com.blackclient.mod.mixin;

import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.ModuleManager;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a subtle obsidian accent indicator strip alongside the open chat when Custom Chat is active.
 */
@Mixin(ChatComponent.class)
public class ChatComponentMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void blackclient$styleChat(GuiGraphics graphics, Font font, int tickCount, int mouseX, int mouseY,
                                       boolean focused, boolean drawExtra, CallbackInfo ci) {
        var mod = ModuleManager.get().customChat;
        if (!mod.isEnabled() || !mod.cleanBorder.get() || !focused) {
            return;
        }
        int bottom = graphics.guiHeight() - 40;
        graphics.fill(2, bottom - 18, 4, bottom, ModConfigBridge.theme().accentHover());
    }
}
