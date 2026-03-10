package it.bitrule.serverpulse.paper.strategy;

import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.nats.NatsClient;
import it.bitrule.serverpulse.paper.listener.nats.WorldTickIncomingMessageListener;
import it.bitrule.serverpulse.paper.proto.WorldInfo;
import it.bitrule.serverpulse.paper.proto.WorldTickBody;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

@RequiredArgsConstructor
public final class WeatherChangeStrategy {

    /**
     * If this server instance is the origin of the weather change
     */
    private final @NonNull BooleanSupplier isWeatherOrigin;

    public void execute(final @Nullable String subject) {
        if (!this.isWeatherOrigin.getAsBoolean()) return;

        final WorldTickBody.Builder builder = WorldTickBody.newBuilder();
        for (final World bukkitWorld : Bukkit.getWorlds()) {
            builder.addEntries(WorldInfo.newBuilder()
                    .setName(bukkitWorld.getName())
                    .setTime(bukkitWorld.getTime())
                    .setWeatherDuration(bukkitWorld.getWeatherDuration())
                    .setThunderDuration(bukkitWorld.getThunderDuration())
                    .setClearWeatherDuration(bukkitWorld.getClearWeatherDuration())
            );
        }

        NatsClient.dispatch(subject != null ? subject : ServerManager.getInstance().current().getGroup())
                .topic(WorldTickIncomingMessageListener.TOPIC)
                .body(builder)
                .publish();
    }
}