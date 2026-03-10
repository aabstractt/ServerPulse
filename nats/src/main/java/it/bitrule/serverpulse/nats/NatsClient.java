package it.bitrule.serverpulse.nats;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import io.nats.client.Connection;
import io.nats.client.Dispatcher;
import io.nats.client.Nats;
import io.nats.client.impl.Headers;
import it.bitrule.serverpulse.nats.utils.MultiValuedMap;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.EmptyStackException;
import java.util.concurrent.TimeoutException;

public final class NatsClient {

    private final static @NonNull MultiValuedMap<String, IncomingMessageListener<? extends Message>> listeners = new MultiValuedMap<>();

    private static @Nullable Connection natsConnection = null;
    private static @Nullable Dispatcher natsDispatcher = null;
    private static @Nullable String subscriptionId = null;

    @SuppressWarnings("unchecked")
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
                throw new IllegalStateException("Could not find the 'topic' of the message");
            }

            final IncomingMessageListener<Message> listener = (IncomingMessageListener<Message>) listeners.get(topic);
            if (listener == null) {
                throw new IllegalStateException("Could not find the listener for the topic '" + topic + "'");
            }

            Message protoMsg;
            try {
                protoMsg = listener.getParser().parseFrom(msg.getData());
            } catch (InvalidProtocolBufferException e) {
                throw new RuntimeException("Could not parse the message sent to '" + topic + "'", e);
            }

            final Message protoOutput = listener.onMessage(origin, protoMsg);
            if (protoOutput == null) return;

            final String replyTo = msg.getReplyTo();
            if (replyTo == null || replyTo.isBlank()) {
                throw new IllegalStateException("Could not find the reply to in the message sent to " + topic);
            }

            dispatch(replyTo)
                    .body(protoOutput)
                    .topic(topic)
                    .publish();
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

    public static void subscribe(
            final @NonNull IncomingMessageListener<? extends Message> listener
    ) {
        listeners.put(listener.getTopic(), listener);
    }
}