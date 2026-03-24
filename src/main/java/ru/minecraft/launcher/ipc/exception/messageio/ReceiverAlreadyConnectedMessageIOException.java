package ru.minecraft.launcher.ipc.exception.messageio;

/**
 * Exception thrown when an attempt is made to connect to a receiver that is already connected.
 * <p>
 * This exception extends {@link MessageIOException} and is thrown when there is an attempt to establish a
 * connection to a receiver, but the connection already exists. It indicates that the receiver is already
 * connected and cannot accept a new connection.
 * </p>
 * <p>
 * This exception may be triggered by calling a connect method when a previous connection is still active
 * or by a logic flaw in the system where the same receiver is being connected to multiple times simultaneously.
 * </p>
 *
 * @see MessageIOException
 */
public class ReceiverAlreadyConnectedMessageIOException extends MessageIOException {

    /**
     * Constructs a new {@code ReceiverAlreadyConnectedMessageIOException} with the default error message.
     */
    public ReceiverAlreadyConnectedMessageIOException() {
        super("Already connected to the receiver.");
    }
}
