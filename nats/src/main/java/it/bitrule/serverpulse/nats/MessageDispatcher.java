package it.bitrule.serverpulse.nats;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.protobuf.Parser;
import com.google.protobuf.StringValue;
import io.nats.client.Connection;
import io.nats.client.impl.Headers;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public final class MessageDispatcher {

    private final @NonNull Connection connection;
    private final @NonNull String dispatcherId;
    private final @NonNull String subject;
    private @Nullable Message body;
    private @Nullable String topic;

    MessageDispatcher(
            final @NonNull Connection connection,
            final @NonNull String dispatcherId,
            final @NonNull String subject
    ) {
        this.connection = connection;
        this.dispatcherId = dispatcherId;
        this.subject = subject;
    }

    /**
     * Sets the body of the message to a message builder. This method
     * just wraps the message builder into a {@link Message} to avoid
     * unnecessary conversions
     * @param builder the builder of the message
     * @return this
     */
    public @NonNull MessageDispatcher body(final @NonNull Message.Builder builder) {
        return this.body(builder.build());
    }

    /**
     * Set the body of the message
     * @param body the body of the message
     * @return this
     */
    public @NonNull MessageDispatcher body(final @NonNull Message body) {
        this.body = body;
        return this;
    }

    /**
     * Set the body of the message to a string. This method just wraps the
     * java string into a {@link StringValue} protobuf message to avoid
     * unnecessary conversions
     * @param body the body of the message
     * @return this
     */
    public @NonNull MessageDispatcher body(final @NonNull String body) {
        this.body = StringValue.of(body);
        return this;
    }

    /**
     * The topic where the message will be published. This topic
     * helps to identify the message parser and their listener on the
     * nats subscribers
     * @param topic the topic of the message
     * @return this
     */
    public @NonNull MessageDispatcher topic(final @NonNull String topic) {
        this.topic = topic;
        return this;
    }

    public void publish() {
        if (this.topic == null) {
            throw new IllegalStateException("Could not find the topic header of the message");
        }

        if (this.body == null) {
            throw new IllegalStateException("Could not find the body of the message to publish");
        }

        this.connection.publish(
                this.subject,
                new Headers()
                        .add("origin", this.dispatcherId)
                        .add("topic", this.topic),
                this.body.toByteArray()
        );
    }

    /**
     * Publish the body and wait for the response. The response will be parsed using the provided parser
     * @param parser the parser to deserialize the response
     * @return the response
     * @param <M> the type of the response
     */
    @SuppressWarnings("unused")
    public <M extends Message> @NonNull CompletableFuture<M> await(final @NonNull Parser<M> parser, final @NonNull Duration timeout) {
        if (this.topic == null) {
            throw new IllegalStateException("Could not find the topic of the message");
        }

        if (this.body == null) {
            throw new IllegalStateException("Could not find the body of the message");
        }

        return this.connection.requestWithTimeout(
                this.subject,
                new Headers()
                        .add("origin", this.dispatcherId)
                        .add("topic", this.topic),
                this.body.toByteArray(),
                timeout
        ).thenApply(natsMsg -> {
            try {
                return parser.parseFrom(natsMsg.getData());
            } catch (final InvalidProtocolBufferException ex) {
                throw new IllegalStateException("Could not deserialize the message", ex);
            }
        });
    }
}