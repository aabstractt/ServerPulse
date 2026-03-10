package it.bitrule.serverpulse.manager;

import it.bitrule.serverpulse.component.ServerInfo;
import it.bitrule.serverpulse.component.ServerInfoImpl;
import it.bitrule.serverpulse.listener.ServerHeartbeatIncomingMessageListener;
import it.bitrule.serverpulse.listener.ServerTickIncomingMessageListener;
import it.bitrule.serverpulse.listener.ServerWhitelistStateIncomingMessageListener;
import it.bitrule.serverpulse.nats.NatsClient;
import it.bitrule.serverpulse.proto.ServerHeartbeatBody;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractServerManager extends ServerManager {

    public final static @NonNull String EVERYONE_IDENTIFIER = "__serverpulse.everyone__";

    public static void setInstance(final @NonNull AbstractServerManager instance) {
        if (AbstractServerManager.instance != null) {
            throw new IllegalStateException("The instance of the ServerManagerImpl is already set");
        }

        AbstractServerManager.instance = instance;

        NatsClient.subscribe(new ServerWhitelistStateIncomingMessageListener());
        NatsClient.subscribe(new ServerHeartbeatIncomingMessageListener());
        NatsClient.subscribe(new ServerTickIncomingMessageListener());

        final String group = instance.current().getGroup();
        NatsClient.listen(instance.currentId());
        NatsClient.listen(EVERYONE_IDENTIFIER);
        NatsClient.listen(group);

        NatsClient.dispatch(EVERYONE_IDENTIFIER)
                .topic(ServerHeartbeatIncomingMessageListener.TOPIC)
                .body(ServerHeartbeatBody.newBuilder()
                        .setGroup(group)
                        .setTimestamp(System.currentTimeMillis())
                        .setWhitelisted(instance.current().isWhitelisted())
                        .setPlayersCount(-1)
                        .setShouldReply(true)
                )
                .publish();
    }

    protected final @NonNull Map<String, ServerInfo> entries = new ConcurrentHashMap<>();
    protected @Nullable ServerInfoImpl current = null;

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
        // this to avoid call the {@link #onTickPlayersCount(String, int)} method.
        // Also the server do tick when the an player joins or leaves the server, this to keep the
        // players count as real-time as possible, but we also send the players count every 3 seconds
        // this to prevent mismatches of the player count on all subscribed servers.


        // TODO: If the players count is -1 it means the server should send a heartbeat to the nats server
    }

    public boolean onHeartbeat(
            final @NonNull ServerHeartbeatBody msg,
            final @NonNull String id
    ) {
        if (this.current == null) {
            throw new IllegalStateException("Could not listen a heartbeat without an active server");
        }

        if (this.current.getName().equals(id)) return false;

        final String group = msg.getGroup();
        if (group.isBlank()) {
            throw new IllegalStateException("Could not find the group of the server");
        }

        final ServerInfoImpl serverInfo = (ServerInfoImpl) this.entries.computeIfAbsent(id, k -> new ServerInfoImpl(k, group));
        serverInfo.setPlayersCount(Math.max(0, msg.getPlayersCount()));
        serverInfo.setWhitelisted(msg.getWhitelisted());
        serverInfo.setLastHeartbeat(msg.getTimestamp());

        if (!msg.getShouldReply()) return false;

        NatsClient.dispatch(id)
                .topic(ServerHeartbeatIncomingMessageListener.TOPIC)
                .body(ServerHeartbeatBody.newBuilder()
                        .setGroup(this.current.getGroup())
                        .setTimestamp(System.currentTimeMillis())
                        .setWhitelisted(this.current.isWhitelisted())
                        .setPlayersCount(this.current.getPlayersCount())
                        .setShouldReply(false)
                )
                .publish();

        return true;
    }
}