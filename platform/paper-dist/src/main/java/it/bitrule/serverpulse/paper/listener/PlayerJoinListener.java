package it.bitrule.serverpulse.paper.listener;

import it.bitrule.serverpulse.strategy.PlayersCountStrategy;
import lombok.NonNull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class PlayerJoinListener implements Listener {

    @EventHandler
    public void onPlayerJoinEvent(final @NonNull PlayerJoinEvent ev) {
        if (!ev.getPlayer().isConnected()) return;

        PlayersCountStrategy.getInstance().execute();
    }
}