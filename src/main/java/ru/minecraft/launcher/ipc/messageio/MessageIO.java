package ru.minecraft.launcher.ipc.messageio;

import lombok.NonNull;
import ru.minecraft.launcher.ipc.exception.messageio.DataWritingMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverAlreadyConnectedMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverConnectionMessageIOException;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * The {@code MessageIO} interface defines methods for writing data to a file and monitoring a directory for new files.
 * <p>
 * It provides the following functionalities:
 * <ul>
 *     <li>Sending messages as byte arrays.</li>
 *     <li>Setting up a callback to handle data from new files.</li>
 *     <li>Starting directory monitoring and receiving notifications when new files are created.</li>
 * </ul>
 * Implementations of this interface should ensure proper resource management.
 */
public interface MessageIO extends AutoCloseable {

    /**
     * Sends data as a byte array.
     *
     * @param data the byte array containing the message data.
     * @throws IOException                   if an I/O error occurs while writing the data.
     * @throws DataWritingMessageIOException if a message writing error occurs.
     */
    void send(byte[] data) throws IOException, DataWritingMessageIOException;

    /**
     * Sets a callback handler that will be triggered when a new file is detected.
     *
     * @param callback the {@link Consumer} that processes the byte data of the new file.
     * @throws IllegalArgumentException if the provided {@code callback} is {@code null}.
     */
    void setCallback(@NonNull Consumer<byte[]> callback);

    /**
     * Starts monitoring the directory for new file creations.
     * <p>
     * This method blocks execution until a new file is detected.
     * Once a file is created, the registered callback is invoked.
     *
     * @throws InterruptedException                       if the thread is interrupted while waiting.
     * @throws ReceiverConnectionMessageIOException       if an error occurs while setting up the monitoring connection.
     * @throws ReceiverAlreadyConnectedMessageIOException if monitoring is already started.
     */
    void startListener() throws InterruptedException, ReceiverConnectionMessageIOException, ReceiverAlreadyConnectedMessageIOException;
}
