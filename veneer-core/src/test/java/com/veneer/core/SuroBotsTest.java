package com.veneer.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SuroBotsTest {
    @Test void onlyFirstColumnAndIgnoreCase(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("bots.txt");
        Files.writeString(file, "\uFEFF # ignored\r\n\nAlex;ignored;more\r\naLEX;other\n;empty\n Bot_2 ");
        assertEquals(Set.of("alex","bot_2"), SuroBots.read(file));
    }

    @Test void removalAndEmptyRoster(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("bots.txt");
        Files.writeString(file, "Alpha;one\nBeta;two");
        var snapshot = SuroBots.read(file);
        Files.writeString(file, "beta");
        assertEquals(Set.of("beta"), SuroBots.read(file));
        assertEquals(2, snapshot.size());
        Files.writeString(file, "");
        assertTrue(SuroBots.read(file).isEmpty());
    }
}
