package com.veneer;

import com.veneer.api.ClientProfile.ClientType;
import com.veneer.api.ClientProfile.Verdict;
import com.veneer.core.PlayerProfile;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BukkitVeneerApiTest {
    @Test
    void snapshotsDoNotCreateOrModifyProfiles() {
        var profiles = new HashMap<UUID, PlayerProfile>();
        var id = UUID.randomUUID();
        var api = new BukkitVeneerApi(profiles::get, Set.of("spoof"));
        assertTrue(api.profile(id).isEmpty());
        assertTrue(profiles.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> api.runningModules().clear());

        var live = new PlayerProfile();
        profiles.put(id, live);
        live.addChannel("fabric:test");
        var first = api.profile(id).orElseThrow();
        assertEquals(ClientType.FABRIC, first.clientType());
        assertEquals(Verdict.UNKNOWN, first.protocolMismatch());
        assertThrows(UnsupportedOperationException.class, () -> first.channels().clear());
        live.removeChannel("fabric:test");
        live.setVersionProbe("1.21", "1.20", true);
        assertEquals(Set.of("fabric:test"), first.channels());
        var next = api.profile(id).orElseThrow();
        assertTrue(next.channels().isEmpty());
        assertEquals(Verdict.DETECTED, next.protocolMismatch());
        profiles.remove(id);
        assertTrue(api.profile(id).isEmpty());
    }
}
