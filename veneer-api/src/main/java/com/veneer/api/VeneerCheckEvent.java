package com.veneer.api;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** Fired before each scan attempt, including queued retries. Cancel to skip this attempt. */
public final class VeneerCheckEvent extends Event implements Cancellable {
    public enum Kind { MODS, LANGUAGE, VERSION, LANGUAGE_AND_VERSION, SPOOF }

    private static final HandlerList HANDLERS = new HandlerList();
    private final Player target;
    private final Player initiator;
    private final Kind kind;
    private boolean cancelled;

    public VeneerCheckEvent(Player target, Player initiator, Kind kind, boolean async) {
        super(async);
        this.target = target;
        this.initiator = initiator;
        this.kind = kind;
    }

    public Player getTarget() { return target; }
    /** Null for automated checks and requests without an initiating player. */
    public Player getInitiator() { return initiator; }
    public Kind getKind() { return kind; }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean value) { cancelled = value; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
