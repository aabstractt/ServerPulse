package it.bitrule.serverpulse.strategy;

import it.bitrule.serverpulse.component.ServerInfo;
import it.bitrule.serverpulse.manager.ServerManager;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class LowestServerStrategy {

    @Getter private final static @NonNull LowestServerStrategy instance = new LowestServerStrategy();

    /**
     * Finds the lowest server that starts with the given prefix
     * @param prefix the prefix of the server
     * @param exceptSelf if true, the current server will be excluded
     * @return the lowest server that starts with the given prefix or null if no server starts with the given prefix
     */
    public @Nullable ServerInfo submit(
            final @NonNull String prefix,
            final boolean exceptSelf
    ) {
        final String currentServerId = ServerManager.getInstance().currentId();

        ServerInfo lowestServer = null;
        for (final ServerInfo serverInfo : ServerManager.getInstance().values()) {
            if (!serverInfo.getName().startsWith(prefix)) continue;
            if (exceptSelf && serverInfo.getName().equals(currentServerId)) continue;

            if (lowestServer != null && serverInfo.getPlayersCount() >= lowestServer.getPlayersCount()) continue;

            lowestServer = serverInfo;
        }

        return lowestServer;
    }
}