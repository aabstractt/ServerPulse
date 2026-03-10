package it.bitrule.serverpulse.nats;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.protobuf.Parser;
import io.nats.client.Connection;
import io.nats.client.Dispatcher;
import io.nats.client.Nats;
import io.nats.client.impl.Headers;
import it.bitrule.serverpulse.nats.utils.MultiValuedMap;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.EmptyStackException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;

public final class NatsClient {

    private final static @NonNull MultiValuedMap<String, IncomingMessageListener<Message>> listeners = new MultiValuedMap<>();
    private final static @NonNull Map<String, Parser<Message>> parsers = new HashMap<>();

    public final static @NonNull String EVERYONE_IDENTIFIER = "__everyone__";

    private static @Nullable Connection natsConnection = null;
    private static @Nullable Dispatcher natsDispatcher = null;
    private static @Nullable String subscriptionId = null;

    public static void connect(final @NonNull String address, final @NonNull String subscriptionId) {
        try {
            final Connection connection = Nats.connectReconnectOnConnect("nats://" + address);
            if (connection.getStatus() != Connection.Status.CONNECTED) {
                throw new IllegalStateException("Nats status is not 'connected'");
            }

            natsConnection = connection;
        } catch (final Exception ex) {
            throw new IllegalStateException("Could not establish the nats connection", ex);
        }

        natsDispatcher = natsConnection.createDispatcher(msg -> {
            final Headers headers = msg.getHeaders();
            if (headers.isEmpty()) {
                throw new IllegalStateException("Could not find the headers of the message");
            }

            final String origin = headers.getFirst("origin");
            if (origin == null || origin.isBlank()) {
                throw new IllegalStateException("Could not find the 'origin' of the message");
            }

            final String topic = headers.getFirst("topic");
            if (topic == null || topic.isBlank()) {
                throw new IllegalStateException("Could not find the 'topic' header of the message");
            }

            final List<IncomingMessageListener<Message>> registeredListeners = listeners.get(topic);
            if (registeredListeners == null) {
                throw new IllegalStateException("Could not find the registered listeners for the topic '" + topic + "'");
            }

            final Parser<Message> parser = parsers.get(topic);
            if (parser == null) {
                throw new IllegalStateException("Could not find the parser for the topic '" + topic + "'");
            }

            Message protoMsg;
            try {
                protoMsg = parser.parseFrom(msg.getData());
            } catch (InvalidProtocolBufferException e) {
                throw new RuntimeException("Could not parse the message sent to '" + topic + "'", e);
            }

            for (final IncomingMessageListener<Message> listener : registeredListeners) {
                final Message protoOutput = listener.onMessage(origin, protoMsg);
                if (protoOutput == null) continue;

                final String replyTo = msg.getReplyTo();
                if (replyTo == null || replyTo.isBlank()) {
                    throw new IllegalStateException("Could not find the reply to in the message sent to " + topic);
                }

                dispatch(replyTo)
                        .body(protoOutput)
                        .topic(topic)
                        .publish();
            }
        });
        NatsClient.subscriptionId = subscriptionId;
    }

    public static @NonNull MessageDispatcher dispatch(final @NonNull String subject) {
        if (natsConnection == null) {
            throw new IllegalStateException("The nats connection is not initialized");
        }

        if (natsDispatcher == null) {
            throw new IllegalStateException("The dispatcher is not initialized");
        }

        if (subscriptionId == null) {
            throw new IllegalStateException("The subscription id is not initialized");
        }

        return new MessageDispatcher(natsConnection, subscriptionId, subject);
    }

    public static void shutdown() {
        if (natsConnection == null) {
            throw new IllegalStateException("Trying to shutdown the nats client while the connection is null");
        }

        if (natsConnection.getStatus().equals(Connection.Status.CLOSED)) {
            throw new EmptyStackException();
        }

        try {
            natsConnection.drain(Duration.ofSeconds(5)).join();
            natsConnection.close();
        } catch (InterruptedException e) {
            throw new RuntimeException("Interrupted while closing the connection", e);
        } catch (TimeoutException e) {
            throw new RuntimeException("Could not drain the connection", e);
        }
    }

    @SuppressWarnings("unchecked")
    public static void subscribe(
            final @NonNull IncomingMessageListener<? extends Message> listener
    ) {
        listeners.put(listener.getTopic(), (IncomingMessageListener<Message>) listener);
        parsers.put(listener.getTopic(), (Parser<Message>) listener.getParser());
    }

    public static void listen(final @NonNull String subject) {
        if (natsConnection == null) {
            throw new IllegalStateException("The nats connection is not initialized");
        }

        if (natsDispatcher == null) {
            throw new IllegalStateException("The dispatcher is not initialized");
        }

        if (subscriptionId == null) {
            throw new IllegalStateException("The subscription id is not initialized");
        }

        natsDispatcher.subscribe(subject);
    }
}