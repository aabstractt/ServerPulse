package it.bitrule.serverpulse.listener;

import com.google.protobuf.Message;
import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.manager.AbstractServerManager;
import it.bitrule.serverpulse.nats.IncomingMessageListener;
import it.bitrule.serverpulse.proto.ServerHeartbeatBody;
import lombok.NonNull;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ServerHeartbeatIncomingMessageListener extends IncomingMessageListener<ServerHeartbeatBody> {

    public final static @NonNull String TOPIC = "serverpulse.heartbeat";

    public ServerHeartbeatIncomingMessageListener() {
        super(ServerHeartbeatBody.parser(), TOPIC);
    }

    /**
     * Called when a message is received
     *
     * @param origin the origin of the message
     * @param msg    the message
     * @return the message to send back to the origin. This only applies if the origin expects a response
     */
    @Override
    public @Nullable Message onMessage(@NonNull String origin, @NotNull ServerHeartbeatBody msg) {
        System.out.println("Received heartbeat from " + origin);

        ((AbstractServerManager) ServerManager.getInstance()).onHeartbeat(msg, origin);
        return null;
    }
}