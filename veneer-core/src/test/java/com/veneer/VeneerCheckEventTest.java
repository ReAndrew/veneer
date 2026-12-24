package com.veneer;

import com.veneer.api.VeneerCheckEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VeneerCheckEventTest {
    @Test void cancellationBelongsToOneAttempt() {
        for (var kind : VeneerCheckEvent.Kind.values()) {
            var event = new VeneerCheckEvent(null, null, kind, true);
            assertTrue(event.isAsynchronous());
            assertSame(kind, event.getKind());
            assertSame(VeneerCheckEvent.getHandlerList(), event.getHandlers());
            assertFalse(event.isCancelled());
            event.setCancelled(true);
            assertTrue(event.isCancelled());
            assertFalse(new VeneerCheckEvent(null, null, kind, false).isCancelled());
        }
    }
}
