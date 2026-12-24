package com.veneer.core;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TranslatedDefaultsTest {
    @Test void onlyOldStockScanTextFallsBackToRussian() {
        var local = new YamlConfiguration();
        var english = new YamlConfiguration();
        var russian = new YamlConfiguration();
        english.set("result-timeout", "<yellow>TIMEOUT");
        english.set("verdict-unknown", "<gray>Unknown</gray>");
        local.set("result-timeout", english.getString("result-timeout"));
        local.set("verdict-unknown", "Нет данных");
        local.set("doublecheck", "{prefix}<yellow>DoubleCheck<gray>: <white>{player} <gray>помечен — запуск повторной проверки...");
        russian.set("result-timeout", "<yellow>Время ожидания истекло");
        russian.set("doublecheck", "Повторная проверка");

        Messages.useTranslatedDefaults(local, english);
        local.setDefaults(russian);
        assertEquals("<yellow>Время ожидания истекло", local.getString("result-timeout"));
        assertEquals("Повторная проверка", local.getString("doublecheck"));
        assertEquals("Нет данных", local.getString("verdict-unknown"));
    }
}
