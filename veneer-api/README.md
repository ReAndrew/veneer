# Veneer Java API v1

Use Java 21 and a Full or Lite build containing this API. Only the plugin goes in
the server plugins directory. Keep the API jar on the compile classpath only.
For Gradle Kotlin DSL, copy the API jar into your project's libs folder and use

```kotlin
dependencies {
    compileOnly(files("libs/veneer-api-1.0.2.jar"))
}
```

For Maven, run `mvn -pl veneer-api -am install` in the Veneer checkout and add

```xml
<dependency>
    <groupId>com.veneer</groupId>
    <artifactId>veneer-api</artifactId>
    <version>1.0.2</version>
    <scope>provided</scope>
</dependency>
```

Declare `depend: [Veneer]` in your plugin.yml so Bukkit loads the service provider
first. Do not shade the API classes. Bukkit uses the class identity for lookup.

```java
import com.veneer.api.VeneerApi;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.UUID;

public final class Example extends JavaPlugin {
    public void inspect(UUID id) {
        VeneerApi api = Bukkit.getServicesManager().load(VeneerApi.class);
        if (api == null || api.apiVersion() != 1) return;
        api.profile(id).ifPresent(profile ->
            getLogger().info(id + " loader=" + profile.clientType()
                + " protocol mismatch=" + profile.protocolMismatch()));
    }
}
```

Call inspect from a command or after login. A missing profile means there is no
current record. A profile may still be incomplete. Read again for new data.
Each snapshot includes the profile creation time, brand, loader estimate, channels,
language, observed and claimed versions and check results. Strings can be null.
Treat client-supplied values as untrusted. VANILLA is also the initial estimate
when no channels have arrived. UNKNOWN indicates an unresolved check.
DETECTED means the named condition holds, so brandPresent and languagePresent
indicate available data. No single result establishes cheating.

Use api.runningModules() for the immutable set of started module IDs.
Service registration lasts from startup through disable. Resolve the service
again after a reload and discard old references.

## Extending Veneer

Compile against the API from the same build and declare a dependency on Veneer.
Register a Bukkit listener for `VeneerCheckEvent` to cancel mod, language,
protocol or spoof checks before they start. Cancelling `Kind.SPOOF` skips
the entire detection attempt, including FakeVanilla alerts and follow-up scans.
Check getKind() and getTarget() for each
attempt, including retries. The initiator can be null. Respect isAsynchronous()
and the server's region threading rules.

Implement `VeneerProvider` to supply optional report lines and filter online
names from command suggestions, inventory menus and the web list.
Return an immutable set of lowercase names from `hiddenMenuNames()` to
exclude offline accounts from inventory pages as well. Veneer reads this
snapshot before querying the database. Keep both callbacks free of I/O.

In your plugin's onEnable use

```java
getServer().getServicesManager().register(VeneerProvider.class, provider,
        this, ServicePriority.Normal);
```

All active providers can append report lines. A single hideFromLists result of
true hides that entry. This filter has no effect on scan permissions or stored
history. Unregister your services on disable. Neither extension requires a
provider to be installed for normal Veneer operation.
