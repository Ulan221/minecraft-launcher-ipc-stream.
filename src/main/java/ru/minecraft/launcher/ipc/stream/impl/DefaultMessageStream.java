package ru.minecraft.launcher.ipc.stream.impl;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import ru.minecraft.launcher.ipc.exception.messageio.DataWritingMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverAlreadyConnectedMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverConnectionMessageIOException;
import ru.minecraft.launcher.ipc.listener.MessageListenerManager;
import ru.minecraft.launcher.ipc.mapper.MessageObjectMapper;
import ru.minecraft.launcher.ipc.mapper.impl.JsonMessageObjectMapper;
import ru.minecraft.launcher.ipc.message.Message;
import ru.minecraft.launcher.ipc.messageio.MessageIO;
import ru.minecraft.launcher.ipc.messageio.impl.FileMessageIO;
import ru.minecraft.launcher.ipc.stream.MessageStream;

import java.io.Closeable;
import java.io.IOException;
import java.util.function.Consumer;


/**
 * The {@code DefaultMessageStream} class provides the default implementation of the {@link MessageStream} interface.
 * It handles the sending and receiving of messages via file-based communication and manages listeners for different
 * types of messages.
 *
 * <p>This implementation uses {@link JsonMessageObjectMapper} to serialize and deserialize messages and interacts
 * with the {@link FileMessageIO} to manage the file-based transport layer. It supports adding message listeners
 * for specific types of messages and starts a listener that processes incoming messages in a separate thread.</p>
 *
 * <p>Messages are sent as byte arrays, and their content is stored in files within a specified directory. The system
 * listens for new files and processes them, invoking the corresponding listener based on the message type.</p>
 */
@Slf4j
public class DefaultMessageStream implements MessageStream, Closeable {

    private final MessageIO messageIO;
    private final MessageObjectMapper messageObjectMapper;
    private final MessageListenerManager messageListenerManager;

    /**
     * Constructs a {@code DefaultMessageStream} with the specified components for message I/O, object mapping,
     * and listener management.
     *
     * @param messageIO              the message I/O handler that sends and receives messages
     * @param messageObjectMapper    the object mapper that serializes and deserializes message objects
     * @param messageListenerManager the manager that handles the registration and invocation of message listeners
     */
    public DefaultMessageStream(@NonNull final MessageIO messageIO,
                                @NonNull final MessageObjectMapper messageObjectMapper,
                                @NonNull final MessageListenerManager messageListenerManager) {
        this.messageIO = messageIO;
        this.messageObjectMapper = messageObjectMapper;
        this.messageListenerManager = messageListenerManager;
    }

    @Override
    public void sendMessage(@NonNull final Message message) throws IOException, DataWritingMessageIOException {
        messageIO.send(messageObjectMapper.mapToBytes(message));
    }

    @Override
    public <T extends Message> void addMessageListener(@NonNull final Class<T> type, @NonNull final Consumer<T> listener) {
        messageListenerManager.addMessageListener(type, listener);
    }

    @Override
    public void startMessageListener() throws ReceiverAlreadyConnectedMessageIOException, ReceiverConnectionMessageIOException, InterruptedException {
        try {
            messageIO.setCallback(fileData -> {
                try {
                    final Message message = messageObjectMapper.mapToObject(fileData);
                    messageListenerManager.invokeMessageListenerByType(message);
                } catch (Exception e) {
                    log.error("Error processing message: {}", e.getMessage());
                }
            });
            messageIO.startListener();
        } catch (InterruptedException e) {
            log.warn("The message listening thread was interrupted: {}", e.getMessage());
            Thread.currentThread().interrupt();
            throw new InterruptedException();
        } catch (ReceiverConnectionMessageIOException | ReceiverAlreadyConnectedMessageIOException e) {
            log.error("Error in connection or message receiver: {}", e.getMessage());
            throw e;
        } finally {
            close();
        }
    }

    /**
     * Stops the message listener by closing the {@link MessageIO} and releasing associated resources.
     */
    @Override
    public void close() {
        try {
            messageIO.close();
            log.info("Message listener stopped");
        } catch (Exception e) {
            log.error("Error stopping message listener: {}", e.getMessage());
        }
    }
}
