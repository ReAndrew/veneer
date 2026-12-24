package com.veneer.api;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Optional Bukkit service. Register through ServicesManager. Callbacks must not block. */
public interface VeneerProvider {
    /** Applies to player suggestions and the online web list. Can run on a region thread. */
    default boolean hideFromLists(Player target) { return false; }

    /** Snapshot of lowercase names to hide from inventory menus, including offline accounts. */
    default java.util.Set<String> hiddenMenuNames() { return java.util.Set.of(); }

    /** Append information to the authorized sender's online player report. */
    default void appendReport(CommandSender sender, Player target) {}
}
