package it.bitrule.serverpulse.component;

import lombok.NonNull;

public interface ServerInfo {

    /**
     * The name of the server assigned on their config and
     * loaded when becomes online. This name must be unique
     * across all network-wide servers.
     * @return the name of the server
     */
    @NonNull String getName();

    /**
     * The group that the server is assigned to. This group
     * is used to group servers together and to filter servers
     * by their group.
     * @return the group of the server
     */
    @NonNull String getGroup();

    /**
     * If the server is whitelisted or not.
     * @return true if the server is whitelisted, false otherwise
     */
    boolean isWhitelisted();

    /**
     * The player count of the server. This method is thread-safe
     * and the value is real-time updated.
     * @return the player count of the server
     */
    int getPlayersCount();

    /**
     * The last heartbeat of the server, this means the last time
     * the server sent a tick of their players count or their whitelist status.
     * This method is thread-safe and the value is real-time updated.
     * @return the last heartbeat of the server
     */
    long getLastHeartbeat();
}