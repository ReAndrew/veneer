package com.veneer.api;

import java.util.Set;
import java.util.UUID;

/**
 * Immutable view of observations for one session. Brand, language and version
 * strings can be null. Concurrent updates may become visible on the next read.
 */
public record ClientProfile(UUID playerId, long createdAtMillis, String brand,
                            ClientType clientType, Set<String> channels, String language,
                            String observedVersion, String claimedVersion,
                            Verdict brandPresent, Verdict protocolMismatch,
                            Verdict fakePlayer, Verdict exploitPreventer, Verdict languagePresent) {
    public ClientProfile {
        channels = Set.copyOf(channels);
    }

    public enum ClientType { VANILLA, FABRIC, FORGE, UNKNOWN }

    /** UNKNOWN means the check has no usable result yet. */
    public enum Verdict { DETECTED, NOT_DETECTED, UNKNOWN }
}
