    package ru.minecraft.launcher.ipc.exception.mapper;

    import lombok.experimental.StandardException;
    import ru.minecraft.launcher.ipc.exception.MessageStreamException;

    /**
     * Base class for exceptions that occur during message mapping operations.
     * <p>
     * This exception extends {@link MessageStreamException} and serves as a
     * base for more specific exceptions that arise from invalid or incorrect
     * message formats or mapping errors.
     * </p>
     * <p>
     * It is typically thrown when there are issues during the mapping of messages
     * from one format or structure to another, for instance, when a message
     * cannot be properly deserialized or when the format of a message is invalid.
     * </p>
     *
     * @see MessageStreamException
     */
    @StandardException
    public class MapperException extends MessageStreamException {
        protected MapperException() {
        }

        protected MapperException(final String message) {
            super(message);
        }

        protected MapperException(final String message, final Throwable cause) {
            super(message, cause);
        }

        protected MapperException(final Throwable cause) {
            super(cause);
        }

        protected MapperException(final String message, final Throwable cause, final boolean enableSuppression,
                                  final boolean writableStackTrace) {
            super(message, cause, enableSuppression, writableStackTrace);
        }
    }
