package com.blackclient.mod.modules.combat;

import com.blackclient.mod.modules.Module;
import com.blackclient.mod.modules.ModuleCategory;
import com.blackclient.mod.modules.settings.BooleanSetting;
import net.minecraft.client.Minecraft;

/**
 * Automatically keeps the player sprinting when moving forward.
 */
public class ToggleSprintModule extends Module {
    public final BooleanSetting showStatus = addSetting(
            new BooleanSetting("show_status", "Show Sprint Status", "Show subtle [Sprint] label in corner when active.", true)
    );
    public final BooleanSetting allowSneakOverride = addSetting(
            new BooleanSetting("sneak_override", "Respect Sneak", "Pause auto-sprint while holding sneak.", true)
    );

    public ToggleSprintModule() {
        super("toggle_sprint", "Toggle Sprint", "Automatically sprint without holding the sprint key.", ModuleCategory.COMBAT, true);
    }

    @Override
    public void onClientTick() {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options == null || mc.screen != null) return;
        if (allowSneakOverride.get() && mc.options.keyShift.isDown()) return;
        if (mc.options.keyUp.isDown() && !mc.player.horizontalCollision) {
            mc.player.setSprinting(true);
        }
    }
}
