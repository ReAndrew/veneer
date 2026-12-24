package com.veneer.api;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Read-only Bukkit service. All lookups are in memory and safe from region threads. */
public interface VeneerApi {
    /** Major version of the service contract. */
    default int apiVersion() { return 1; }

    /** IDs of modules that successfully started. */
    Set<String> runningModules();

    /** Empty if no live profile exists. Never starts a probe or creates a profile. */
    Optional<ClientProfile> profile(UUID playerId);
}
