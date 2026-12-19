package com.oldmenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OldMenuScreen extends Screen {
    private static final int BUTTON_W = 159;
    private static final int BUTTON_H = 20;
    private static final int COL_GAP = 3;
    private static final int ROW_GAP = 2;

    private record Placed(ItemStack stack, int x, int y) {}
    private final List<Placed> icons = new ArrayList<>();
    private int titleX, titleY;
    private final Component titleText = Component.literal("Donut SMP");

    public OldMenuScreen() {
        super(Component.literal("Donut SMP"));
    }

    private static Item iconFor(String label) {
        return switch (label.toLowerCase(Locale.ROOT)) {
            case "homes" -> Items.RED_BED;
            case "rtp" -> Items.ENDER_PEARL;
            case "auction" -> Items.GOLD_INGOT;
            case "rtp queue" -> Items.CLOCK;
            case "quick buy" -> Items.EMERALD;
            case "friends" -> Items.PLAYER_HEAD;
            case "orders" -> Items.WRITABLE_BOOK;
            case "shard shop" -> Items.AMETHYST_SHARD;
            case "sell" -> Items.HOPPER;
            case "pay" -> Items.PAPER;
            case "teleport" -> Items.COMPASS;
            case "stats" -> Items.BOOK;
            case "leaderboards" -> Items.NETHER_STAR;
            case "settings" -> Items.REPEATER;
            default -> null;
        };
    }

    @Override
    protected void init() {
        icons.clear();
        List<MenuConfig.Entry> list = MenuConfig.entries;
        int rows = (list.size() + 1) / 2;
        int totalW = BUTTON_W * 2 + COL_GAP;
        int left = this.width / 2 - totalW / 2;
        int top = Math.max(30, (int) (this.height * 0.18));

        for (int i = 0; i < list.size(); i++) {
            MenuConfig.Entry entry = list.get(i);
            int x = left + (i % 2) * (BUTTON_W + COL_GAP);
            int y = top + (i / 2) * (BUTTON_H + ROW_GAP);
            this.addRenderableWidget(
                Button.builder(Component.literal(entry.label()), b -> run(entry.command()))
                    .bounds(x, y, BUTTON_W, BUTTON_H)
                    .build()
            );
            Item item = iconFor(entry.label());
            if (item != null) icons.add(new Placed(new ItemStack(item), x + 4, y + 2));
        }

        // Title with the yellow warning square next to it, like the original.
        int titleW = this.font.width(titleText);
        int blockW = titleW + 8 + 20;
        titleX = this.width / 2 - blockW / 2;
        titleY = Math.max(8, top - 34) + 6;
        this.addRenderableWidget(
            Button.builder(Component.literal("\u26A0").withStyle(ChatFormatting.GOLD), b -> {})
                .bounds(titleX + titleW + 8, titleY - 6, 20, 20)
                .build()
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.text(this.font, titleText, titleX, titleY, 0xFFFFFFFF, true);
        for (Placed p : icons) {
            g.item(p.stack(), p.x(), p.y());
        }
    }

    private void run(String command) {
        Minecraft mc = Minecraft.getInstance();
        this.onClose();
        if (mc.player != null) {
            String c = command.startsWith("/") ? command.substring(1) : command;
            mc.player.connection.sendCommand(c);
        }
    }
}
