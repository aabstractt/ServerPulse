package it.bitrule.serverpulse.paper;

import lombok.NonNull;

public final class WorldInfo {

    private final @NonNull String name;
    private final int time;
    /**
     * The weather duration of the this world
     * in ticks. When the duration is over, the associated server
     * needs to update their weather duration again. So the server
     * needs to send a grpc request and the server will update the
     * weather duration of the world at their memory and emit a
     * message to the nats subject so all subscribed servers will
     * update their weather duration.
     */
    private final int weatherDuration;
    /**
     * The thunder duration of the this world
     * in ticks. When the duration is over, the associated server
     * needs to update their thunder duration again. So the server
     * needs to send a grpc request and the server will update the
     * thunder duration of the world at their memory and emit a
     * message to the nats subject so all subscribed servers will
     * update their thunder duration.
     */
    private final int thunderDuration;
    /**
     * The clear weather duration of the this world
     * in ticks. The clear weather ticks determine whether or not the world will be
     * allowed to rain or storm. If clear weather ticks are &gt; 0, the world will
     * not naturally do either until the duration has elapsed.
     */
    private final int clearWeatherDuration;
}