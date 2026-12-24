package com.veneer.core;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/** Optional plugin APIs are resolved through their owning class loaders. */
public final class LocalHooks {
    private LocalHooks() {}

    private static Class<?> apiType(Plugin plugin, String name) throws ClassNotFoundException {
        return Class.forName(name, false, plugin.getClass().getClassLoader());
    }

    private static Boolean bot(Player target) {
        try {
            Plugin f = Bukkit.getPluginManager().getPlugin("FakePlayerPlugin");
            if (f != null && f.isEnabled()) {
                Object api = f.getClass().getMethod("getFppApi").invoke(f);
                if (api != null) {
                    return (Boolean) apiType(f, "me.bill.fakePlayerPlugin.api.FppApi")
                            .getMethod("isBot", Player.class).invoke(api, target);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {}
        return null;
    }
    public static boolean skip(Player target, Player staff) {
        String source = SuroBots.contains(target.getName()) ? "SuroBots" :
                Boolean.TRUE.equals(bot(target)) ? "FakePlayerPlugin" : null;
        if (source == null) return false;
        if (staff != null) staff.sendMessage("§eVeneer • " + target.getName() + " — бот " + source + ". Проверка пропущена.");
        return true;
    }
    public static void report(CommandSender sender, Player target) {
        if (SuroBots.contains(target.getName())) sender.sendMessage("§7SuroBots §8» §fбот");
        Boolean result = bot(target);
        if (result != null) sender.sendMessage("§7FakePlayerPlugin §8» §f" + (result ? "бот" : "не отмечен как бот"));
        Plugin suro = Bukkit.getPluginManager().getPlugin("SuroAC");
        if (suro == null || !suro.isEnabled()) return;
        String status = "сервис недоступен";
        try {
            Class<?> type = apiType(suro, "ru.suroland.anticheat.SuroBridge");
            Object bridge = Bukkit.getServicesManager().load(type);
            if (bridge != null && Bukkit.isPrimaryThread()) {
                String s = (String) type.getMethod("context", java.util.UUID.class).invoke(bridge, target.getUniqueId());
                status = s == null || s.isBlank() || s.equals("-") ? "нет активных механик" :
                    s.equals("unavailable") ? "контекст недоступен" : s;
            } else if (bridge != null) status = "вне основного потока";
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {}
        sender.sendMessage("§7SuroAC · механики §8» §f" + status);
    }
}
