package it.bitrule.serverpulse.strategy;

import it.bitrule.serverpulse.component.ServerInfoImpl;
import it.bitrule.serverpulse.listener.ServerWhitelistStateIncomingMessageListener;
import it.bitrule.serverpulse.manager.AbstractServerManager;
import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.nats.NatsClient;
import it.bitrule.serverpulse.proto.ServerWhitelistStateBody;
import lombok.Getter;

public final class WhitelistStrategy {

    @Getter private final static WhitelistStrategy instance = new WhitelistStrategy();

    public void execute(final boolean state) {
        final ServerInfoImpl currentServerInfo = (ServerInfoImpl) ServerManager.getInstance().current();
        currentServerInfo.setWhitelisted(state);

        NatsClient.dispatch(AbstractServerManager.EVERYONE_IDENTIFIER)
                .body(ServerWhitelistStateBody.newBuilder()
                        .setWhitelisted(state)
                        .setHeartbeat(System.currentTimeMillis())
                )
                .topic(ServerWhitelistStateIncomingMessageListener.TOPIC)
                .publish();
    }
}