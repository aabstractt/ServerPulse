package it.bitrule.serverpulse.component;

import lombok.Data;
import lombok.NonNull;

@Data
public final class ServerInfoImpl implements ServerInfo {

    private final @NonNull String name;
    private final @NonNull String group;

    private final @NonNull Object lock = new Object();
    /**
     * If the server is whitelisted or not
     */
    private boolean whitelisted = false;
    /**
     * The last time the server was heard from
     */
    private long lastHeartbeat = 0L;
    /**
     * The players count of the server. This player
     * count is real time, when someone joins or leaves
     * the server, this value will be updated. If the
     * players count is -1, it means the server should
     * send a heartbeat to the nats server
     */
    private int playersCount = -1;

    /**
     * Set if the server is whitelisted or not. This
     * method is thread safe and only the setter method
     * is synchronized to avoid concurrent modification or
     * avoiding another thread to set the value
     * @param whitelisted if the server is whitelisted or not
     */
    public void setWhitelisted(final boolean whitelisted) {
        synchronized (this.lock) {
            this.whitelisted = whitelisted;
        }
    }

    /**
     * Set the players count of the server. This method
     * is thread safe and only the setter method is synchronized
     * to avoid concurrent modification or avoiding another thread
     * to set the value
     * @param playersCount the players count of the server
     */
    public void setPlayersCount(final int playersCount) {
        synchronized (this.lock) {
            this.playersCount = playersCount;
        }
    }
}