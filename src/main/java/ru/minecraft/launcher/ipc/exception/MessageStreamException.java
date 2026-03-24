package ru.minecraft.launcher.ipc.exception;

import lombok.experimental.StandardException;

/**
 * Base class for exceptions related to errors in message stream processing.
 * <p>
 * This exception serves as the root exception for all errors that occur during
 * the processing of message streams in the IPC (Inter-Process Communication) system.
 * It can be extended by more specific exceptions to represent different types of errors
 * that may arise in message streaming operations.
 * </p>
 * <p>
 * This class is typically used to indicate errors that prevent normal message
 * processing or disrupt the flow of message data within the system.
 * </p>
 */
@StandardException
public class MessageStreamException extends Exception {

    protected MessageStreamException() {
    }

    protected MessageStreamException(final String message) {
        super(message);
    }

    protected MessageStreamException(final String message, final Throwable cause) {
        super(message, cause);
    }

    protected MessageStreamException(final Throwable cause) {
        super(cause);
    }

    protected MessageStreamException(final String message, final Throwable cause, final boolean enableSuppression,
                                     final boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}