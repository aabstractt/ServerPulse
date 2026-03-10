package it.bitrule.serverpulse.strategy;

import it.bitrule.serverpulse.component.ServerInfo;
import it.bitrule.serverpulse.listener.ServerTickIncomingMessageListener;
import it.bitrule.serverpulse.manager.AbstractServerManager;
import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.nats.NatsClient;
import it.bitrule.serverpulse.proto.ServerTickBody;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public final class PlayersCountStrategy {

    @Getter private final static @NonNull PlayersCountStrategy instance = new PlayersCountStrategy();

    /**
     * This supplier will help to do less code when we call the {@link #execute()} method
     * so now we can just call {@link #execute()} without worrying about the count value
     * because we will get it from the supplier.
     */
    @Setter private @Nullable Supplier<Integer> countSupplier = null;

    public void execute() {
        if (this.countSupplier == null) {
            throw new IllegalStateException("The count supplier is not set");
        }

        final ServerInfo currentServerInfo = ServerManager.getInstance().current();

        final int previousCount = currentServerInfo.getPlayersCount();
        final int newCount = this.countSupplier.get();

        if (previousCount == newCount) return;

        // TODO: Emit the message to the nats system
        // but i need implement protobuf and my nats messaging system

        NatsClient.dispatch(AbstractServerManager.EVERYONE_IDENTIFIER)
                .body(ServerTickBody.newBuilder()
                        .setPreviousPlayersCount(previousCount)
                        .setPlayersCount(newCount)
                        .setLastHeartbeat(currentServerInfo.getLastHeartbeat())
                        .build()
                )
                .topic(ServerTickIncomingMessageListener.TOPIC)
                .publish();
    }
}