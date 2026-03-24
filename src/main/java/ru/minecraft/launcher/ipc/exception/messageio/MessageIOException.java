package ru.minecraft.launcher.ipc.exception.messageio;

import lombok.experimental.StandardException;
import ru.minecraft.launcher.ipc.exception.MessageStreamException;

/**
 * Base class for all exceptions related to input/output (I/O) errors in message processing.
 * <p>
 * This exception extends {@link MessageStreamException} and serves as the root exception
 * for all I/O-related issues in the message stream processing system. It is typically thrown
 * when there is a failure during the reading, writing, or transmission of messages.
 * </p>
 * <p>
 * Specific subclasses of this exception can be used to represent more specific types of I/O errors,
 * such as errors in writing or receiving messages, or connection-related issues.
 * </p>
 *
 * @see MessageStreamException
 */
@StandardException
public class MessageIOException extends MessageStreamException {

    protected MessageIOException() {
    }

    protected MessageIOException(final String message) {
        super(message);
    }

    protected MessageIOException(final String message, final Throwable cause) {
        super(message, cause);
    }

    protected MessageIOException(final Throwable cause) {
        super(cause);
    }

    protected MessageIOException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
