package ru.minecraft.launcher.ipc.messageio.impl;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import ru.minecraft.launcher.ipc.exception.messageio.MessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverAlreadyConnectedMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverConnectionMessageIOException;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.ClosedWatchServiceException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
class FileMessageIOTest {
    @TempDir
    private Path tempDir;

    private Path inputDir;
    private Path outputDir;
    private FileMessageIO fileMessageIO;
    private byte[] data;

    @BeforeEach
    void setUp() throws IOException, MessageIOException {
        data = "Test message".getBytes();
        inputDir = Files.createDirectory(tempDir.resolve("input"));
        outputDir = Files.createDirectory(tempDir.resolve("output"));
        fileMessageIO = new FileMessageIO(inputDir, outputDir);
    }

    @AfterEach
    void tearDown() throws ReceiverConnectionMessageIOException {
        fileMessageIO.close();
    }

    @Test
    void testSend_Success_WithMoving() throws Exception {
        fileMessageIO.send(data);
        final File[] files = outputDir.toFile().listFiles();
        Assertions.assertNotNull(files);
        Assertions.assertTrue(files.length > 0, "File should be created in outputDir.");

        final File sentFile = files[0];
        final Path movedFile = inputDir.resolve(sentFile.getName());
        Files.move(sentFile.toPath(), movedFile);

        Assertions.assertTrue(Files.exists(movedFile), "File should be successfully moved to inputDir.");
        Assertions.assertFalse(Files.exists(sentFile.toPath()), "The file should no longer exist in the outputDir.");
    }

    @Test
    void testClose_ShouldWrapIOException() throws Exception {
        final FileMessageIO tempFileMessageIO = new FileMessageIO(inputDir, outputDir);
        final WatchService mockWatchService = Mockito.mock(WatchService.class);
        final WatchKey mockKey = Mockito.mock(WatchKey.class);
        Mockito.when(mockWatchService.take()).thenReturn(mockKey);
        Mockito.when(mockKey.reset()).thenReturn(true);
        Mockito.doThrow(new IOException("test")).when(mockWatchService).close();

        final Field field = FileMessageIO.class.getDeclaredField("watchService");
        field.setAccessible(true);
        field.set(tempFileMessageIO, mockWatchService);

        Assertions.assertThrows(ReceiverConnectionMessageIOException.class, tempFileMessageIO::close);
    }

    @Test
    void testProcessIncomingFiles_ShouldThrowReceiverConnectionMessageIOException_OnInterrupt() throws Exception {
        final Throwable exception = runListenerThreadAndReturnException();

        Assertions.assertNotNull(exception, "Expected ReceiverConnectionMessageIOException to be thrown");
        Assertions.assertInstanceOf(ReceiverConnectionMessageIOException.class, exception);
        Assertions.assertInstanceOf(IOException.class, exception.getCause());
        Assertions.assertInstanceOf(InterruptedException.class, exception.getCause().getCause());
    }

    private Throwable runListenerThreadAndReturnException() throws InterruptedException {
        final AtomicReference<Throwable> exceptionRef = new AtomicReference<>();

        final Thread localListenerThread = new Thread(() -> {
            try {
                fileMessageIO.startListener();
            } catch (ReceiverConnectionMessageIOException e) {
                exceptionRef.set(e);
            } catch (ReceiverAlreadyConnectedMessageIOException ignored) {
                log.warn("Receiver is already connected, ignoring the exception.");
            }
        });

        localListenerThread.start();
        localListenerThread.interrupt();
        localListenerThread.join();

        return exceptionRef.get();
    }

    @Test
    void testStartListener_ShouldProcessIncomingFiles_ViaReflection() throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);
        final byte[][] receivedData = new byte[1][];
        fileMessageIO.setCallback(dataBytes -> {
            receivedData[0] = dataBytes;
            latch.countDown();
        });

        fileMessageIO.send(data);

        final File sentFile = Objects.requireNonNull(outputDir.toFile().listFiles())[0];
        final Path moved = inputDir.resolve(sentFile.getName());
        Files.move(sentFile.toPath(), moved);

        final Method proc = FileMessageIO.class.getDeclaredMethod("processNewFile", Path.class);
        proc.setAccessible(true);
        proc.invoke(fileMessageIO, moved);

        Assertions.assertEquals(0, latch.getCount(), "Callback was not called");
        Assertions.assertArrayEquals(data, receivedData[0]);
    }

    @Test
    void testProcessIncomingFiles_ShouldTriggerCallback_OnEntryCreate() throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);
        final byte[][] received = new byte[1][];
        fileMessageIO.setCallback(bytes -> {
            received[0] = bytes;
            latch.countDown();
        });

        final Path testFile = inputDir.resolve("incoming.dat");
        Files.write(testFile, data);

        final WatchService mockWatchService = Mockito.mock(WatchService.class);
        final WatchKey mockKey = Mockito.mock(WatchKey.class);
        final WatchEvent<Path> mockEvent = Mockito.mock(WatchEvent.class);

        Mockito.when(mockWatchService.take()).thenReturn(mockKey).thenThrow(new ClosedWatchServiceException());
        Mockito.when(mockKey.pollEvents()).thenReturn(List.of(mockEvent));
        Mockito.when(mockEvent.kind()).thenReturn(StandardWatchEventKinds.ENTRY_CREATE);
        Mockito.when(mockEvent.context()).thenReturn(Path.of("incoming.dat"));
        Mockito.when(mockKey.reset()).thenReturn(true);

        final Field field = FileMessageIO.class.getDeclaredField("watchService");
        field.setAccessible(true);
        field.set(fileMessageIO, mockWatchService);

        final Method process = FileMessageIO.class.getDeclaredMethod("processIncomingFiles");
        process.setAccessible(true);
        process.invoke(fileMessageIO);

        Assertions.assertEquals(0, latch.getCount(), "Callback was not called");
        Assertions.assertArrayEquals(data, received[0]);
    }
}
