package ru.minecraft.launcher.ipc.exception.messageio;

import java.io.IOException;

/**
 * Exception thrown when there is an error while writing a message.
 * <p>
 * This exception extends {@link MessageIOException} and is typically thrown
 * when there is a failure in writing a message to a destination, such as a
 * file, network socket, or any other I/O medium.
 * </p>
 * <p>
 * Common causes for this exception include issues like:
 * <ul>
 *     <li>I/O errors while writing data.</li>
 *     <li>Write permission problems on the destination file or socket.</li>
 *     <li>Network connectivity issues that prevent successful data transmission.</li>
 *     <li>Disk space or file system issues preventing write operations.</li>
 * </ul>
 * </p>
 * <p>
 * This exception can be used to signal problems during the process of writing
 * data to various output destinations, allowing the calling code to handle these
 * situations appropriately.
 * </p>
 *
 * @see MessageIOException
 */
public class DataWritingMessageIOException extends MessageIOException {

    /**
     * Constructs a new {@code DataWritingMessageIOException} with the default error message.
     */
    public DataWritingMessageIOException() {
        super("Error writing message.");
    }

    /**
     * Constructs a new {@code DataWritingMessageIOException} with a specified cause.
     *
     * @param e the cause of the exception (typically an {@link IOException} that occurred during writing).
     */
    public DataWritingMessageIOException(final IOException e) {
        super("Error writing message.", e);
    }

}
