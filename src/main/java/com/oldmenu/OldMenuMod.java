package com.oldmenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * The G key on 1.21.6+ opens the server's "quick actions" dialog. Donut SMP uses that for its new menu.
 * Instead of fighting the keybind, we watch for that dialog opening and swap it for our own screen.
 */
public class OldMenuMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (!MenuConfig.replaceMenu) return;
        Screen screen = client.screen;
        if (screen == null || screen instanceof OldMenuScreen) return;
        if (!screen.getClass().getSimpleName().contains("Dialog")) return;
        String title = screen.getTitle().getString();
        if (title.toLowerCase().contains(MenuConfig.triggerTitle.toLowerCase())) {
            client.setScreen(new OldMenuScreen());
        }
    }
}
