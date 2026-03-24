package ru.minecraft.launcher.ipc.exception.mapper;

/**
 * Exception thrown when a message format is invalid during mapping.
 * <p>
 * This exception is a subclass of {@link MapperException}.
 * It is typically used in situations where the message format does not conform
 * to the expected structure, which can occur during data transformation or
 * message processing operations. Examples include incorrect or corrupted data
 * that cannot be correctly parsed or mapped to the expected format.
 * </p>
 * <p>
 * Common scenarios where this exception might be thrown:
 * <ul>
 *     <li>Message data is in an unsupported or unrecognized format.</li>
 *     <li>Parsing errors due to malformed input.</li>
 *     <li>Conversion of data from one format to another fails due to mismatched structures.</li>
 * </ul>
 * </p>
 * <p>
 * The default message provided by this exception is "Message format is invalid."
 * </p>
 *
 * @see MapperException
 */
public class InvalidMessageFormatMapperException extends MapperException {

    /**
     * Constructs a new {@code InvalidMessageFormatMapperException} with the default detail message.
     * The default message is "Message format is invalid."
     */
    public InvalidMessageFormatMapperException() {
        super("Message format is invalid.");
    }

    /**
     * Constructs a new {@code InvalidMessageFormatMapperException} with a specified cause.
     *
     * @param e the cause of the exception (typically an {@link Exception} that occurred during mapping).
     */
    public InvalidMessageFormatMapperException(final Exception e) {
        super("Message format is invalid.", e);
    }
}
