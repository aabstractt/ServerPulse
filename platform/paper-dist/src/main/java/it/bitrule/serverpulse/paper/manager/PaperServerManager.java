package it.bitrule.serverpulse.paper.manager;

import it.bitrule.serverpulse.component.ServerInfoImpl;
import it.bitrule.serverpulse.manager.AbstractServerManager;
import it.bitrule.serverpulse.nats.NatsClient;
import it.bitrule.serverpulse.paper.ServerPulse;
import it.bitrule.serverpulse.paper.listener.ThunderChangeListener;
import it.bitrule.serverpulse.paper.listener.WeatherChangeListener;
import it.bitrule.serverpulse.paper.listener.nats.WorldTickIncomingMessageListener;
import it.bitrule.serverpulse.paper.proto.WorldInfo;
import it.bitrule.serverpulse.paper.proto.WorldTickBody;
import it.bitrule.serverpulse.paper.strategy.WeatherChangeStrategy;
import it.bitrule.serverpulse.proto.ServerHeartbeatBody;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class PaperServerManager extends AbstractServerManager {

    private final @NonNull WeatherChangeStrategy weatherChangeStrategy;
    /**
     * The id of the server that we have associated our climate
     */
    private @Nullable String climateAssociatedServerId = null;

    public PaperServerManager(final @NonNull ServerPulse owner) {
        final ConfigurationSection serverSection = owner.getConfig().getConfigurationSection("server");
        if (serverSection == null) {
            throw new IllegalStateException("Could not find the server section in the config");
        }

        final String id = serverSection.isString("id") ? serverSection.getString("id") : null;
        if (id == null) {
            throw new IllegalStateException("Could not find the id of the server");
        }

        final String group = serverSection.isString("group") ? serverSection.getString("group") : null;
        if (group == null) {
            throw new IllegalStateException("Could not find the group of the server");
        }

        this.current = new ServerInfoImpl(id, group);

        this.weatherChangeStrategy = new WeatherChangeStrategy(
                () -> Objects.equals(this.climateAssociatedServerId, id)
        );
        Bukkit.getPluginManager().registerEvents(new WeatherChangeListener(this.weatherChangeStrategy), owner);
        Bukkit.getPluginManager().registerEvents(new ThunderChangeListener(this.weatherChangeStrategy), owner);

        NatsClient.subscribe(new WorldTickIncomingMessageListener(owner));

        Bukkit.getGlobalRegionScheduler().runDelayed(
                owner,
                ignored -> {
                    if (this.climateAssociatedServerId != null) return;

                    this.climateAssociatedServerId = id;
                    this.weatherChangeStrategy.execute(null);
                },
                35L
        );
    }

    public void onWorldTick(final @NonNull String origin, final @NonNull WorldTickBody msg) {
        if (Objects.equals(this.climateAssociatedServerId, origin)) return;

        this.climateAssociatedServerId = origin;

        for (final WorldInfo worldInfo : msg.getEntriesList()) {
            final World bukkitWorld = Bukkit.getWorld(worldInfo.getName());
            if (bukkitWorld == null) continue;

            bukkitWorld.setClearWeatherDuration(worldInfo.getClearWeatherDuration());
            bukkitWorld.setWeatherDuration(worldInfo.getWeatherDuration());
            bukkitWorld.setThunderDuration(worldInfo.getThunderDuration());
            bukkitWorld.setTime(worldInfo.getTime());
        }
    }

    @Override
    public boolean onHeartbeat(@NonNull ServerHeartbeatBody msg, @NonNull String id) {
        final boolean notOk = !super.onHeartbeat(msg, id);
        if (notOk) return false;

        if (!Objects.equals(this.climateAssociatedServerId, this.currentId())) return true;

        this.weatherChangeStrategy.execute(id);
        return true;
    }
}