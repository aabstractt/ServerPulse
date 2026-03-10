package it.bitrule.serverpulse.paper.listener;

import com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent;
import it.bitrule.serverpulse.strategy.PlayersCountStrategy;
import lombok.NonNull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class PlayerConnectionCloseListener implements Listener {

    @EventHandler
    public void onPlayerConnectionCloseEvent(final @NonNull PlayerConnectionCloseEvent ev) {
        // TODO: Idk if here the server already knows if the player is online or not
        PlayersCountStrategy.getInstance().execute();
    }
}