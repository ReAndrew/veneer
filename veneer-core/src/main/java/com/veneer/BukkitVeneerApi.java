package com.veneer;

import com.veneer.api.ClientProfile;
import com.veneer.api.ClientProfile.Verdict;
import com.veneer.api.VeneerApi;
import com.veneer.core.PlayerProfile;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

final class BukkitVeneerApi implements VeneerApi {
    private final Function<UUID, PlayerProfile> lookup;
    private final Set<String> modules;

    BukkitVeneerApi(Function<UUID, PlayerProfile> lookup, Set<String> modules) {
        this.lookup = lookup;
        this.modules = Set.copyOf(modules);
    }

    @Override
    public Set<String> runningModules() {
        return modules;
    }

    @Override
    public Optional<ClientProfile> profile(UUID playerId) {
        PlayerProfile p = lookup.apply(playerId);
        if (p == null) return Optional.empty();
        return Optional.of(new ClientProfile(playerId, p.getJoinTime(), p.getBrand(),
                ClientProfile.ClientType.valueOf(p.clientType().name()), p.getChannels(),
                p.getLanguage(), p.getVersionReal(), p.getVersionClaimed(),
                Verdict.valueOf(p.brandVerdict().name()), Verdict.valueOf(p.protocolVerdict().name()),
                Verdict.valueOf(p.fakePlayerVerdict().name()), Verdict.valueOf(p.exploitPreventerVerdict().name()),
                Verdict.valueOf(p.languageVerdict().name())));
    }
}
