package ru.minecraft.launcher.ipc.stream;

import ru.minecraft.launcher.ipc.exception.messageio.DataWritingMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverAlreadyConnectedMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverConnectionMessageIOException;
import ru.minecraft.launcher.ipc.message.Message;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * {@code MessageStream} interface defines the contract for classes that handle message sending,
 * listening, and receiving through file-based communication.
 *
 * <p>This interface provides methods to send messages as files, register listeners for specific
 * types of messages, and start the listener that processes incoming messages.</p>
 *
 * <p>Implementations of this interface may handle different types of messages, and each message
 * type may have its own listener to process it when received. The system supports asynchronous
 * processing of messages via file-based communication.</p>
 *
 * <p>For example, an implementation may use a specific file handler for storing messages as files,
 * and a processor to serialize and deserialize messages.</p>
 */
public interface MessageStream extends AutoCloseable {

    /**
     * Sends a message by serializing it and storing it in the specified file path.
     *
     * @param message the message to send
     * @throws IOException if an I/O error occurs during message serialization or writing to the file
     */
    void sendMessage(Message message) throws IOException, DataWritingMessageIOException;

    /**
     * Registers a listener for a specific message type. The listener will be invoked whenever
     * a message of the specified type is received.
     *
     * @param type     the class of the message type to listenFor for
     * @param listener the listener that will handle the received message
     */
    <T extends Message> void addMessageListener(Class<T> type, Consumer<T> listener);

    /**
     * Starts the message listener. This method begins listening for incoming messages and
     * invokes the corresponding listener based on the message type.
     *
     * @throws IOException if an I/O error occurs while listening for messages
     */
    void startMessageListener() throws IOException, ReceiverAlreadyConnectedMessageIOException, ReceiverConnectionMessageIOException, InterruptedException;
}
