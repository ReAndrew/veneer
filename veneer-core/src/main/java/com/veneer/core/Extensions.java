package com.veneer.core;

import com.veneer.api.VeneerCheckEvent;
import com.veneer.api.VeneerProvider;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.logging.Level;

import static com.veneer.api.VeneerCheckEvent.Kind;

public final class Extensions {
    private Extensions() {}

    public static boolean hasCheckListeners() {
        return VeneerCheckEvent.getHandlerList().getRegisteredListeners().length != 0;
    }

    public static boolean cancelSpoof(Player target) {
        return cancelled(target, null, Kind.SPOOF);
    }

    public static boolean cancelMods(Player target, Player initiator) {
        return cancelled(target, initiator, Kind.MODS);
    }

    public static boolean cancelLanguage(Player target, Player initiator, boolean language, boolean version) {
        Kind kind = language && version ? Kind.LANGUAGE_AND_VERSION : language ? Kind.LANGUAGE : Kind.VERSION;
        return cancelled(target, initiator, kind);
    }

    private static boolean cancelled(Player target, Player initiator, Kind kind) {
        if (!hasCheckListeners()) return false;
        var event = new VeneerCheckEvent(target, initiator, kind, !Bukkit.isPrimaryThread());
        Bukkit.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    public static boolean visible(Player player) {
        return !any(provider -> provider.hideFromLists(player));
    }

    public static boolean menuVisible(String name) {
        if (name == null) return false;
        Player online = Bukkit.getPlayerExact(name);
        return (online == null || visible(online))
                && !any(provider -> provider.hiddenMenuNames().contains(name.toLowerCase(Locale.ROOT)));
    }

    /** Snapshot Bukkit state before the database query runs asynchronously. */
    public static Set<String> hiddenMenuNames() {
        Set<String> hidden = new HashSet<>();
        any(provider -> {
            for (String name : provider.hiddenMenuNames()) hidden.add(name.toLowerCase(Locale.ROOT));
            return false;
        });
        for (Player player : Bukkit.getOnlinePlayers()) {
            String name = player.getName().toLowerCase(Locale.ROOT);
            if (!hidden.contains(name) && !visible(player)) hidden.add(name);
        }
        return Set.copyOf(hidden);
    }

    public static void report(CommandSender sender, Player player) {
        any(provider -> {
            provider.appendReport(sender, player);
            return false;
        });
    }

    private static boolean any(Predicate<VeneerProvider> action) {
        for (var registration : Bukkit.getServicesManager().getRegistrations(VeneerProvider.class)) {
            if (!registration.getPlugin().isEnabled()) continue;
            try {
                if (action.test(registration.getProvider())) return true;
            } catch (RuntimeException | LinkageError error) {
                registration.getPlugin().getLogger().log(Level.WARNING, "Veneer provider failed", error);
            }
        }
        return false;
    }
}
