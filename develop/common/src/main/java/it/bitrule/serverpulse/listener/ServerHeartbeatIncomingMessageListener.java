package it.bitrule.serverpulse.listener;

import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.manager.AbstractServerManager;
import lombok.NonNull;

public final class ServerHeartbeatIncomingMessageListener {

    public void onMessage(
            final @NonNull String origin,
            final @NonNull String group,
            final boolean whitelisted,
            final long timestamp
    ) {
        ((AbstractServerManager) ServerManager.getInstance()).onHeartbeat(
                origin,
                group,
                whitelisted,
                timestamp
        );
    }
}