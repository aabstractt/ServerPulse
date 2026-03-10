package it.bitrule.serverpulse.paper.listener.nats;

import com.google.protobuf.Message;
import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.nats.IncomingMessageListener;
import it.bitrule.serverpulse.paper.manager.PaperServerManager;
import it.bitrule.serverpulse.paper.proto.WorldTickBody;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

public final class WorldTickIncomingMessageListener extends IncomingMessageListener<WorldTickBody> {

    public final static @NonNull String TOPIC = "paper.world.tick";

    private final @NonNull JavaPlugin owner;

    public WorldTickIncomingMessageListener(
            final @NonNull JavaPlugin owner
    ) {
        super(WorldTickBody.parser(), WorldTickIncomingMessageListener.TOPIC);
        this.owner = owner;
    }

    /**
     * Called when a message is received
     *
     * @param origin the origin of the message
     * @param msg    the message
     * @return the message to send back to the origin. This only applies if the origin expects a response
     */
    @Override
    public @Nullable Message onMessage(@NonNull String origin, @NonNull WorldTickBody msg) {
        Bukkit.getGlobalRegionScheduler().run(
                this.owner,
                ignored -> ((PaperServerManager) ServerManager.getInstance()).onWorldTick(origin, msg)
        );

        return null;
    }
}