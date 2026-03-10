package it.bitrule.serverpulse.paper;

import it.bitrule.serverpulse.manager.ServerManager;
import it.bitrule.serverpulse.paper.manager.ServerManagerImpl;
import org.bukkit.plugin.java.JavaPlugin;

public final class ServerPulse extends JavaPlugin {

    @Override
    public void onEnable() {
        this.saveDefaultConfig();

        ServerManager.setInstance(
                new ServerManagerImpl(this)
        );
    }
}