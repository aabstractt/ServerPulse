package it.bitrule.serverpulse.paper;

import io.nats.client.Nats;
import it.bitrule.serverpulse.manager.AbstractServerManager;
import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.nats.NatsClient;
import it.bitrule.serverpulse.paper.listener.PlayerJoinListener;
import it.bitrule.serverpulse.paper.listener.PlayerConnectionCloseListener;
import it.bitrule.serverpulse.paper.listener.WhitelistToggleListener;
import it.bitrule.serverpulse.paper.manager.PaperServerManager;
import it.bitrule.serverpulse.strategy.PlayersCountStrategy;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class ServerPulse extends JavaPlugin {

    @Override
    public void onEnable() {
        this.saveDefaultConfig();

        final String natsAddress = this.getConfig().getString("nats-address");
        if (natsAddress == null || natsAddress.isBlank()) {
            throw new IllegalStateException("Could not find the nats address in the config");
        }

        // Set the default count supplier
        // to the player count strategy at the paper platform
        PlayersCountStrategy.getInstance().setCountSupplier(
                () -> Bukkit.getOnlinePlayers().size()
        );

        AbstractServerManager.setInstance(
                new PaperServerManager(this)
        );

        NatsClient.connect(natsAddress, ServerManager.getInstance().currentId());

        final PluginManager pluginManager = this.getServer().getPluginManager();
        pluginManager.registerEvents(new WhitelistToggleListener(), this);
        pluginManager.registerEvents(new PlayerJoinListener(), this);
        pluginManager.registerEvents(new PlayerConnectionCloseListener(), this);
    }
}