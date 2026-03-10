package it.bitrule.serverpulse.paper.manager;

import it.bitrule.serverpulse.component.ServerInfoImpl;
import it.bitrule.serverpulse.manager.AbstractServerManager;
import it.bitrule.serverpulse.paper.ServerPulse;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;

public final class PaperServerManager extends AbstractServerManager {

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
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                owner,
                ignored -> this.doTick(
                        Bukkit.getOnlinePlayers().size(),
                        Bukkit.hasWhitelist()
                ),
                3L,
                20L
        );
    }
}