package it.bitrule.serverpulse.manager;

import it.bitrule.serverpulse.component.ServerInfo;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class ServerManager {

    private static @Nullable ServerManager instance = null;

    public static @NonNull ServerManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("The instance of the ServerManager is not set");
        }

        return instance;
    }

    public static void setInstance(final @NonNull ServerManager instance) {
        ServerManager.instance = instance;
    }

    protected final @NonNull Map<String, ServerInfo> entries = new ConcurrentHashMap<>();
    protected @Nullable ServerInfo current = null;

    public @NonNull ServerInfo current() {
        if (this.current == null) {
            throw new IllegalStateException("The current server is not set");
        }

        return this.current;
    }

    public @NonNull String currentId() {
        if (this.current == null) {
            throw new IllegalStateException("The current server is not set");
        }

        return this.current.getName();
    }

    /**
     * Finds the server associated with the given id
     * @param id the id of the server
     * @return the server associated with the given id
     */
    public @Nullable ServerInfo findById(final @NonNull String id) {
        return this.entries.get(id);
    }

    public @NonNull Collection<ServerInfo> values() {
        return this.entries.values();
    }

    protected void doTick(
            final int playersCount,
            final boolean whitelisted
    ) {
        if (this.current == null) {
            throw new IllegalStateException("Could not tick without an active server");
        }

        boolean changed = false;

        final int currentPlayersCount = this.current.getPlayersCount();
        if (currentPlayersCount != playersCount) {
            this.current.setPlayersCount(playersCount);
            changed = true;
        }

        final boolean currentWhitelisted = this.current.isWhitelisted();
        if (currentWhitelisted != whitelisted) {
            this.current.setWhitelisted(whitelisted);
            changed = true;
        }

        if (!changed) return;

        this.current.setLastHeartbeat(System.currentTimeMillis());

        // TODO: Send the server info through the nats messaging system
        // TODO: If the server don't have changes on their players count, we just send -1 at the heartbeat
        // this to avoid call the {@link #onTickPlayersCount(String, int)} method

        // TODO: If the players count is -1 it means the server should send a heartbeat to the nats server
    }

    public void onHeartbeat(
            final @NonNull String id,
            final @NonNull String group,
            final boolean whitelisted,
            final long timestamp
    ) {
        if (this.current == null) {
            throw new IllegalStateException("Could not listen a heartbeat without an active server");
        }

        if (this.current.getName().equals(id)) return;

        final ServerInfo serverInfo = this.entries.computeIfAbsent(id, k -> new ServerInfo(k, group));
        serverInfo.setWhitelisted(whitelisted);
        serverInfo.setLastHeartbeat(timestamp);
    }
}