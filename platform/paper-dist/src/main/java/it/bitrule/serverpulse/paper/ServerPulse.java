package it.bitrule.serverpulse.paper;

import it.bitrule.serverpulse.manager.ServerManagerImpl;
import it.bitrule.serverpulse.paper.manager.PaperServerManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class ServerPulse extends JavaPlugin {

    @Override
    public void onEnable() {
        this.saveDefaultConfig();

        ServerManagerImpl.setInstance(
                new PaperServerManager(this)
        );
    }
}