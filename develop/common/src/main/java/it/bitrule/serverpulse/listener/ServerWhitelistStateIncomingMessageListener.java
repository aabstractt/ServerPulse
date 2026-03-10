package it.bitrule.serverpulse.listener;

import com.google.protobuf.Message;
import it.bitrule.serverpulse.component.ServerInfoImpl;
import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.nats.IncomingMessageListener;
import it.bitrule.serverpulse.proto.ServerWhitelistStateBody;
import lombok.NonNull;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ServerWhitelistStateIncomingMessageListener extends IncomingMessageListener<ServerWhitelistStateBody> {

    public final static @NonNull String TOPIC = "serverpulse.whitelist";

    public ServerWhitelistStateIncomingMessageListener() {
        super(ServerWhitelistStateBody.parser(), TOPIC);
    }

    /**
     * Called when a message is received
     *
     * @param origin the origin of the message
     * @param msg    the message
     * @return the message to send back to the origin. This only applies if the origin expects a response
     */
    @Override
    public @Nullable Message onMessage(@NonNull String origin, @NotNull ServerWhitelistStateBody msg) {
        final ServerManager serverManager = ServerManager.getInstance();
        if (serverManager.currentId().equals(origin)) return null;

        final ServerInfoImpl serverInfo = (ServerInfoImpl) serverManager.findById(origin);
        if (serverInfo == null) {
            throw new IllegalStateException("Could not find the server associated with the origin " + origin);
        }

        serverInfo.setWhitelisted(msg.getWhitelisted());

        final long lastHeartbeat = serverInfo.getLastHeartbeat();
        if (lastHeartbeat != -1L && lastHeartbeat > msg.getHeartbeat()) return null;

        serverInfo.setLastHeartbeat(msg.getHeartbeat());

        return null;
    }
}