package it.bitrule.serverpulse.nats;

import com.google.protobuf.Message;
import com.google.protobuf.Parser;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

@Data
public abstract class IncomingMessageListener<M extends Message> {

    private final @NonNull Parser<M> parser;
    private final @NonNull String topic;

    /**
     * Called when a message is received
     * @param origin the origin of the message
     * @param msg the message
     * @return the message to send back to the origin. This only applies if the origin expects a response
     */
    public abstract @Nullable Message onMessage(final @NonNull String origin, final @NonNull M msg);
}