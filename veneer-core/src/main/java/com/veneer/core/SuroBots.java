package com.veneer.core;

import org.bukkit.plugin.Plugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** SuroBots 1.1 uses case-insensitive names. Never retain or log other columns. */
public final class SuroBots {
    private static volatile Set<String> names = Set.of();

    private SuroBots() {}

    public static boolean contains(String name) {
        return names.contains(name.toLowerCase(Locale.ROOT));
    }

    static Set<String> read(Path file) throws IOException {
        Set<String> next = new HashSet<>();
        try (var reader = Files.newBufferedReader(file)) {
            StringBuilder first = new StringBuilder();
            boolean skip = false;
            for (int c; (c = reader.read()) != -1;) {
                if (c == '\n' || c == '\r') {
                    add(next, first);
                    first.setLength(0);
                    skip = false;
                } else if (c == ';') {
                    skip = true;
                } else if (!skip && first.length() < 128) {
                    first.append((char) c);
                }
            }
            add(next, first);
        }
        return Set.copyOf(next);
    }

    private static void add(Set<String> result, StringBuilder first) {
        String name = first.toString().replace("\uFEFF", "").trim();
        if (!name.isEmpty() && !name.startsWith("#") && name.length() <= 32)
            result.add(name.toLowerCase(Locale.ROOT));
    }

    public static void start(Plugin owner) {
        names = Set.of();
        Plugin bots = owner.getServer().getPluginManager().getPlugin("SuroBots");
        if (bots == null || !bots.isEnabled()) return;
        Path file = bots.getDataFolder().toPath().resolve("bots.txt");
        class Refresh implements Runnable {
            boolean failed;
            boolean first = true;

            public void run() {
                if (!owner.isEnabled()) return;
                try {
                    names = bots.isEnabled() ? read(file) : Set.of();
                    if (first || failed) owner.getLogger().info("SuroBots roster loaded: " + names.size());
                    failed = false;
                    first = false;
                } catch (IOException | SecurityException ex) {
                    names = Set.of();
                    if (!failed) owner.getLogger().warning("Cannot read SuroBots roster. Bot exclusions suspended.");
                    failed = true;
                }
                if (owner.isEnabled()) FoliaScheduler.runAsyncLater(owner, this, 200L);
            }
        }
        new Refresh().run();
    }
}
