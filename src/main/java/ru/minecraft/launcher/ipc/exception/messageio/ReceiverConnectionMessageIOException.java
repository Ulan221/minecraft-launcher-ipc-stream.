package ru.minecraft.launcher.ipc.exception.messageio;

import java.io.IOException;

/**
 * Exception thrown when a connection to the receiver fails.
 * <p>
 * This exception extends {@link MessageIOException} and is typically thrown when there is a failure
 * while attempting to establish a connection with the receiver of a message. This could happen due to
 * network issues, incorrect configuration, or unavailability of the receiver.
 * </p>
 * <p>
 * Common causes include:
 * <ul>
 *     <li>The receiver being down or unavailable.</li>
 *     <li>Network failures that prevent the establishment of a connection.</li>
 *     <li>Incorrect connection settings, such as wrong host or port.</li>
 *     <li>Timeouts during the connection attempt.</li>
 * </ul>
 * </p>
 * <p>
 * This exception should be thrown when a connection attempt to the message receiver cannot be made,
 * and it allows the calling code to handle these issues, potentially by retrying the connection
 * or notifying the user about the failure.
 * </p>
 *
 * @see MessageIOException
 */
public class ReceiverConnectionMessageIOException extends MessageIOException {

    /**
     * Constructs a new {@code ReceiverConnectionMessageIOException} with the default error message.
     */
    public ReceiverConnectionMessageIOException() {
        super("Failed to connect to receiver.");
    }

    /**
     * Constructs a new {@code ReceiverConnectionMessageIOException} with a specified cause.
     *
     * @param e the cause of the exception (typically an {@link IOException} that occurred during the connection attempt).
     */
    public ReceiverConnectionMessageIOException(final IOException e) {
        super("Failed to connect to receiver.", e);
    }
}
