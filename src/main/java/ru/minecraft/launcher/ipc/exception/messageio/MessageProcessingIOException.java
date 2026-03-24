package ru.minecraft.launcher.ipc.exception.messageio;

import java.io.IOException;

/**
 * Exception thrown when a failure occurs while attempting to delete a message file.
 * <p>
 * This exception indicates that an error occurred during the deletion process,
 * possibly due to file locks, permission issues, or I/O errors.
 * </p>
 */
public class MessageProcessingIOException extends MessageIOException {

    /**
     * Constructs a new {@code DeleteMessageIOException} with a default error message.
     */
    public MessageProcessingIOException(final IOException e) {
        super("Failed to delete message", e);
    }
}

