package ru.minecraft.launcher.ipc.messageio.impl;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import ru.minecraft.launcher.ipc.exception.messageio.DataWritingMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.MessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.MessageProcessingIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverAlreadyConnectedMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverConnectionMessageIOException;
import ru.minecraft.launcher.ipc.messageio.MessageIO;

import java.io.Closeable;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.ClosedWatchServiceException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * {@code FileMessageHandler} is responsible for handling file-based message transmission and reception.
 * It listens for new files created in a specified directory, sends data as byte arrays to files,
 * and can be used to interact with files within the given directory for message-based communication.
 *
 * <p>This class uses {@link WatchService} to monitor a directory for the creation of new files.
 * It implements the {@link MessageIO} interface to provide functionality for sending data to files,
 * and also implements {@link Closeable} to ensure proper cleanup of resources when the handler is no longer needed.</p>
 *
 * <p>It is designed to be used for applications that require file-based communication for message exchange,
 * where each message corresponds to a file, and the creation of the file signals the arrival of a new message.</p>
 */
@Slf4j
public class FileMessageIO implements MessageIO {
    private final Path input;
    private final Path output;
    private WatchService watchService;
    private Consumer<byte[]> callback;

    /**
     * Constructs a {@code FileMessageIO} instance with specified input and output directories.
     *
     * @param input  the directory to monitor for new files (incoming messages)
     * @param output the directory where messages will be written (outgoing data)
     */
    public FileMessageIO(@NonNull final Path input, @NonNull final Path output) throws MessageIOException {
        this.input = input;
        this.output = output;
        deleteOldInputs(input);
    }

    private void deleteOldInputs(@NonNull final Path input) throws MessageProcessingIOException {
        try (var paths = Files.walk(input)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".mclmsg"))
                    .filter(Files::isWritable)
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            log.warn("Failed to delete file: {}, {}", path, e.getMessage());
                        }
                    });
        } catch (IOException e) {
            throw new MessageProcessingIOException(e);
        }
    }

    @Override
    public void send(@NonNull final byte[] data) throws DataWritingMessageIOException {
        final String uuid = UUID.randomUUID().toString();
        final String temporaryFileName = "message_" + uuid;
        final String fileName = temporaryFileName + ".mclmsg";
        final Path outputFilePath = output.resolve(fileName);

        Path tempFile = null;

        try {
            tempFile = Files.createTempFile(temporaryFileName, "mclmsg");

            if (outputFilePath.getParent() != null && !Files.exists(outputFilePath.getParent())) {
                Files.createDirectories(outputFilePath.getParent());
            }

            Files.write(tempFile, data);
            Files.move(tempFile, outputFilePath);
            log.info("Message written successfully: {}", outputFilePath);
        } catch (IOException e) {
            log.error("Failed to write message to file: {}", outputFilePath);
            throw new DataWritingMessageIOException(e);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException e) {
                    log.warn("Failed to delete temporary file: {}", tempFile);
                }
            }
        }
    }

    @Override
    public void setCallback(@NonNull final Consumer<byte[]> callback) {
        this.callback = callback;
    }

    @Override
    public void startListener()
            throws ReceiverConnectionMessageIOException, ReceiverAlreadyConnectedMessageIOException {

        if (watchService != null) {
            throw new ReceiverAlreadyConnectedMessageIOException();
        }

        try {
            this.watchService = FileSystems.getDefault()
                    .newWatchService();
            input.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);
        } catch (IOException e) {
            throw new ReceiverConnectionMessageIOException(e);
        }

        try {
            processIncomingFiles();
        } catch (IOException e) {
            throw new ReceiverConnectionMessageIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ReceiverConnectionMessageIOException(new IOException(e));
        } finally {
            watchService = null;
        }
    }

    private void processIncomingFiles() throws IOException, InterruptedException {
        while (true) {
            final WatchKey key;
            try {
                key = watchService.take();
            } catch (ClosedWatchServiceException e) {
                log.info("WatchService closed. Stopping listener.");
                break;
            } catch (InterruptedException e) {
                log.info("Thread interrupted. Stopping listener.");
                Thread.currentThread().interrupt();
                throw (e);
            }

            for (WatchEvent<?> event : key.pollEvents()) {
                if (event.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                    final Path newFile = input.resolve((Path) event.context());
                    processNewFile(newFile);
                }
            }
            key.reset();
        }
    }

    private void processNewFile(final Path newFile) {
        log.debug("Start file processed: {}", newFile);

        try (RandomAccessFile file = new RandomAccessFile(newFile.toFile(), "rw");
             FileChannel channel = file.getChannel();
             FileLock lock = channel.lock()) {

            if (callback != null && Files.isReadable(newFile)) {
                final byte[] fileData = new byte[(int) file.length()];
                file.readFully(fileData);
                callback.accept(fileData);
            }

        } catch (Exception e) {
            log.warn("File disappeared before it could be processed: {}", newFile);
        } finally {
            try {
                Files.deleteIfExists(newFile);
                log.info("File deleted: {}", newFile);
            } catch (IOException e) {
                log.warn("Failed to delete file: {}", newFile);
            }
        }
    }

    @Override
    public void close() throws ReceiverConnectionMessageIOException {
        try {
            if (watchService != null) {
                watchService.close();
            }
        } catch (IOException e) {
            throw new ReceiverConnectionMessageIOException(e);
        } finally {
            watchService = null;
        }
    }
}

