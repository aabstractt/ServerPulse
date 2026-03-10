package it.bitrule.serverpulse.manager;

import it.bitrule.serverpulse.component.ServerInfo;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * TODO: Implement logic for the climate changes
 * so we will determine the climate from the first server
 * that becomes online. if that server becomes offline,
 * we will change to the last server that became online.
 */
public interface ServerManager {

    /**
     * @return the current server
     */
    @NonNull ServerInfo current();

    /**
     * @return the id of the current server
     */
    @NonNull String currentId();

    /**
     * Finds the server associated with the given id
     * @param id the id of the server
     * @return the server associated with the given id
     */
    @Nullable ServerInfo findById(final @NonNull String id);

    /**
     * @return The servers subscribed to the server pulse subject
     */
    @NonNull Collection<ServerInfo> values();

    static @NonNull ServerManager getInstance() {
        return null;
    }
}