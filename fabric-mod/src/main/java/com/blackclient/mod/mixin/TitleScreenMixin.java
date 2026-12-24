package com.blackclient.mod.mixin;

import com.blackclient.mod.config.ModConfigBridge;
import com.blackclient.mod.modules.ModuleManager;
import com.blackclient.mod.rendering.MenuBackgroundRenderer;
import com.blackclient.mod.screens.BlackModMenuScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies Black Client's matte obsidian background and quick Mod Menu button to the Title Screen.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void blackclient$addMenuButton(CallbackInfo ci) {
        addRenderableWidget(Button.builder(
                Component.literal("Black Client"),
                btn -> {
                    if (minecraft != null) {
                        minecraft.setScreen(new BlackModMenuScreen());
                    }
                }
        ).bounds(10, 10, 96, 20).build());
    }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void blackclient$renderObsidianBg(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        var mod = ModuleManager.get().customMenuBg;
        if (mod.isEnabled()) {
            boolean animate = mod.animateGrid.get() && "Obsidian Grid".equals(mod.style.get());
            MenuBackgroundRenderer.render(graphics, width, height, ModConfigBridge.theme(), animate);
            ci.cancel();
        }
    }
}
