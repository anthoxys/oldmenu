package com.oldmenu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads config/oldmenu.json. Edit it to fix any command, then restart the game. */
public final class MenuConfig {
    public record Entry(String label, String command) {}

    public static boolean replaceMenu = true;
    public static String triggerTitle = "Donut SMP";
    public static final List<Entry> entries = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static List<Entry> defaults() {
        return List.of(
            new Entry("Homes", "homes"),
            new Entry("RTP", "rtp"),
            new Entry("Auction", "ah"),
            new Entry("RTP Queue", "rtpqueue"),
            new Entry("Quick Buy", "quickbuy"),
            new Entry("Friends", "friends"),
            new Entry("Orders", "orders"),
            new Entry("Shard Shop", "shards"),
            new Entry("Sell", "sell"),
            new Entry("Pay", "pay"),
            new Entry("Teleport", "tpa"),
            new Entry("Stats", "stats"),
            new Entry("Leaderboards", "leaderboards"),
            new Entry("Settings", "settings")
        );
    }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("oldmenu.json");
        entries.clear();
        try {
            if (!Files.exists(file)) {
                JsonObject root = new JsonObject();
                root.addProperty("replaceMenu", true);
                root.addProperty("triggerTitle", "Donut SMP");
                JsonObject buttons = new JsonObject();
                for (Entry e : defaults()) buttons.addProperty(e.label(), e.command());
                root.add("buttons", buttons);
                Files.writeString(file, GSON.toJson(root));
            }
            JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);
            if (root.has("replaceMenu")) replaceMenu = root.get("replaceMenu").getAsBoolean();
            if (root.has("triggerTitle")) triggerTitle = root.get("triggerTitle").getAsString();
            for (var e : root.getAsJsonObject("buttons").entrySet()) {
                entries.add(new Entry(e.getKey(), e.getValue().getAsString()));
            }
        } catch (IOException | RuntimeException ex) {
            entries.clear();
            entries.addAll(defaults());
        }
    }

    private MenuConfig() {}
}
