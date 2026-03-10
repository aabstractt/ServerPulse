package it.bitrule.serverpulse.listener;

import com.google.protobuf.Message;
import it.bitrule.serverpulse.component.ServerInfoImpl;
import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.nats.IncomingMessageListener;
import it.bitrule.serverpulse.proto.ServerTickBody;
import lombok.NonNull;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ServerTickIncomingMessageListener extends IncomingMessageListener<ServerTickBody> {

    public final static @NonNull String TOPIC = "serverpulse.tick";

    public ServerTickIncomingMessageListener() {
        super(ServerTickBody.parser(), TOPIC);
    }

    /**
     * Called when a message is received
     *
     * @param origin the origin of the message
     * @param msg    the message
     * @return the message to send back to the origin. This only applies if the origin expects a response
     */
    @Override
    public @Nullable Message onMessage(@NonNull String origin, @NotNull ServerTickBody msg) {
        final ServerManager serverManager = ServerManager.getInstance();
        if (serverManager.currentId().equals(origin)) return null;

        final ServerInfoImpl serverInfo = (ServerInfoImpl) serverManager.findById(origin);
        if (serverInfo == null) {
            throw new IllegalStateException("Could not find the server associated with the origin " + origin);
        }

        final long lastHeartbeat = serverInfo.getLastHeartbeat();
        if (lastHeartbeat != -1L && lastHeartbeat > msg.getLastHeartbeat()) return null;

        //serverInfo.setWhitelisted(msg.getWhitelisted());
        serverInfo.setLastHeartbeat(msg.getLastHeartbeat());

        final int playersCount = msg.getPlayersCount();
        if (playersCount == -1) return null;

        serverInfo.setPlayersCount(playersCount);

        return null;
    }
}