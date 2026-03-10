package it.bitrule.serverpulse.listener;

import it.bitrule.serverpulse.component.ServerInfo;
import it.bitrule.serverpulse.manager.ServerManager;
import lombok.NonNull;

public final class ServerTickIncomingMessageListener {

    public void onMessage(
            final @NonNull String origin,
            final boolean whitelisted,
            final int playersCount,
            final long timestamp
    ) {
        final ServerManager serverManager = ServerManager.getInstance();
        if (serverManager.current().getName().equals(origin)) return;

        final ServerInfo serverInfo = serverManager.findById(origin);
        if (serverInfo == null) {
            throw new IllegalStateException("Could not find the server associated with the origin " + origin);
        }

        serverInfo.setWhitelisted(whitelisted);
        serverInfo.setLastHeartbeat(timestamp);

        if (playersCount == -1) return;

        serverInfo.setPlayersCount(playersCount);
    }
}