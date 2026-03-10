package it.bitrule.serverpulse.paper.listener;

import it.bitrule.serverpulse.paper.strategy.WeatherChangeStrategy;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.WeatherChangeEvent;

@RequiredArgsConstructor
public final class WeatherChangeListener implements Listener {

    private final @NonNull WeatherChangeStrategy weatherChangeStrategy;

    @EventHandler
    public void onWeatherChangeEvent(final @NonNull WeatherChangeEvent ev) {
        this.weatherChangeStrategy.execute(null);
    }
}