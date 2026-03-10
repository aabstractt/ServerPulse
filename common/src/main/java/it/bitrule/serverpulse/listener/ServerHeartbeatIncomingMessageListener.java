package it.bitrule.serverpulse.listener;

import it.bitrule.serverpulse.manager.ServerManager;
import lombok.NonNull;

public final class ServerHeartbeatIncomingMessageListener {

    public void onMessage(
            final @NonNull String origin,
            final @NonNull String group,
            final boolean whitelisted,
            final long timestamp
    ) {
        ServerManager.getInstance().onHeartbeat(
                origin,
                group,
                whitelisted,
                timestamp
        );
    }
}