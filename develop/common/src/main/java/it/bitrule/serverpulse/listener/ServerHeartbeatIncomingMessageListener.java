package it.bitrule.serverpulse.listener;

import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.manager.ServerManagerImpl;
import lombok.NonNull;

public final class ServerHeartbeatIncomingMessageListener {

    public void onMessage(
            final @NonNull String origin,
            final @NonNull String group,
            final boolean whitelisted,
            final long timestamp
    ) {
        ((ServerManagerImpl) ServerManager.getInstance()).onHeartbeat(
                origin,
                group,
                whitelisted,
                timestamp
        );
    }
}