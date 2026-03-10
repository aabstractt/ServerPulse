package it.bitrule.serverpulse.paper.listener;

import com.destroystokyo.paper.event.server.WhitelistToggleEvent;
import it.bitrule.serverpulse.strategy.WhitelistStrategy;
import lombok.NonNull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class WhitelistToggleListener implements Listener {

    @EventHandler
    public void onWhitelistToggleEvent(final @NonNull WhitelistToggleEvent ev) {
        WhitelistStrategy.getInstance().execute(ev.isEnabled());
    }
}