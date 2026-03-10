package it.bitrule.serverpulse.strategies;

import it.bitrule.serverpulse.component.ServerInfo;
import it.bitrule.serverpulse.manager.ServerManager;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class LowestServerStrategy {

    @Getter private final static @NonNull LowestServerStrategy instance = new LowestServerStrategy();

    public @Nullable ServerInfo submit(
            final @NonNull String startsWith,
            final boolean exceptSelf
    ) {
        final String currentServerId = ServerManager.getInstance().currentId();

        ServerInfo lowestServer = null;
        for (final ServerInfo serverInfo : ServerManager.getInstance().values()) {
            if (!serverInfo.getName().startsWith(startsWith)) continue;
            if (exceptSelf && serverInfo.getName().equals(currentServerId)) continue;

            if (lowestServer != null && serverInfo.getPlayersCount() >= lowestServer.getPlayersCount()) continue;

            lowestServer = serverInfo;
        }

        return lowestServer;
    }
}