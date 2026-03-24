package ru.minecraft.launcher.ipc.stream.impl;


import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import ru.minecraft.launcher.ipc.exception.mapper.InvalidMessageFormatMapperException;
import ru.minecraft.launcher.ipc.exception.messageio.DataWritingMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverAlreadyConnectedMessageIOException;
import ru.minecraft.launcher.ipc.exception.messageio.ReceiverConnectionMessageIOException;
import ru.minecraft.launcher.ipc.listener.MessageListenerManager;
import ru.minecraft.launcher.ipc.mapper.MessageObjectMapper;
import ru.minecraft.launcher.ipc.message.Message;
import ru.minecraft.launcher.ipc.messageio.MessageIO;

import java.io.IOException;
import java.util.function.Consumer;

@Slf4j
class DefaultMessageStreamTest {

    @Mock
    private MessageIO messageIO;

    @Mock
    private MessageObjectMapper messageObjectMapper;

    @Mock
    private MessageListenerManager messageListenerManager;

    private DefaultMessageStream defaultMessageStream;
    private Message message;
    private byte[] messageData;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        defaultMessageStream = new DefaultMessageStream(messageIO, messageObjectMapper, messageListenerManager);
        message = Mockito.mock(Message.class);
        messageData = new byte[]{1, 2, 3};
    }

    @Test
    void sendMessage_WhenMessageIsMapped_ShouldCallMessageIOSend() throws DataWritingMessageIOException, IOException {
        Mockito.when(messageObjectMapper.mapToBytes(message)).thenReturn(messageData);
        defaultMessageStream.sendMessage(message);
        Mockito.verify(messageIO).send(messageData);
    }

    @Test
    void testSendMessage_ShouldThrowException() throws DataWritingMessageIOException, IOException {
        Mockito.when(messageObjectMapper.mapToBytes(message)).thenReturn(messageData);
        Mockito.doThrow(new DataWritingMessageIOException())
                .when(messageIO).send(messageData);
        Assertions.assertThrows(DataWritingMessageIOException.class, () -> defaultMessageStream.sendMessage(message));
    }

    @Test
    void testAddMessageListener_ShouldAddListenerToMessageListenerManager_WhenValidMessageTypeAndListenerAreProvided() {
        final Class<Message> messageType = Message.class;
        final Consumer<Message> listener = Mockito.mock(Consumer.class);
        defaultMessageStream.addMessageListener(messageType, listener);
        Mockito.verify(messageListenerManager).addMessageListener(messageType, listener);
    }

    @Test
    void testStartMessageListener() throws InvalidMessageFormatMapperException, InterruptedException, ReceiverAlreadyConnectedMessageIOException, ReceiverConnectionMessageIOException {
        Mockito.when(messageObjectMapper.mapToObject(messageData)).thenReturn(message);
        defaultMessageStream.startMessageListener();
        Mockito.verify(messageIO).setCallback(Mockito.any());
        Mockito.verify(messageIO).startListener();
    }

    @Test
    void testStartMessageListener_ShouldHandleReceiverAlreadyConnectedMessageIOException() throws Exception {
        Mockito.doThrow(new ReceiverAlreadyConnectedMessageIOException())
                .when(messageIO).startListener();
        Assertions.assertThrows(ReceiverAlreadyConnectedMessageIOException.class, () -> defaultMessageStream.startMessageListener());
        Mockito.verify(messageIO).close();
    }

    @Test
    void testStartMessageListener_ShouldHandleReceiverConnectionMessageIOException() throws Exception {
        Mockito.doThrow(new ReceiverConnectionMessageIOException())
                .when(messageIO).startListener();
        Assertions.assertThrows(ReceiverConnectionMessageIOException.class, () -> defaultMessageStream.startMessageListener());
        Mockito.verify(messageIO).close();
    }

    @Test
    void testStartMessageListener_ShouldHandleInterruptedException() throws Exception {
        Mockito.doThrow(new InterruptedException())
                .when(messageIO).startListener();
        Assertions.assertThrows(InterruptedException.class, () -> defaultMessageStream.startMessageListener());
        Mockito.verify(messageIO).close();
    }

    @Test
    void testStartMessageListener_ShouldHandleErrorInCallback() throws InvalidMessageFormatMapperException, InterruptedException, ReceiverAlreadyConnectedMessageIOException, ReceiverConnectionMessageIOException {
        Mockito.when(messageObjectMapper.mapToObject(messageData)).thenReturn(message);
        Mockito.doThrow(new RuntimeException("Callback processing error"))
                .when(messageListenerManager).invokeMessageListenerByType(Mockito.any());
        Assertions.assertDoesNotThrow(() -> defaultMessageStream.startMessageListener());
        Mockito.verify(messageIO).setCallback(Mockito.any());
        Mockito.verify(messageIO).startListener();
    }

    @Test
    void testStartMessageListener_ShouldHandleExceptions() throws InvalidMessageFormatMapperException, ReceiverAlreadyConnectedMessageIOException, ReceiverConnectionMessageIOException, InterruptedException {
        Mockito.when(messageObjectMapper.mapToObject(messageData)).thenThrow(new RuntimeException("Exception"));
        defaultMessageStream.startMessageListener();
        Mockito.verify(messageListenerManager, Mockito.never()).invokeMessageListenerByType(Mockito.any());
    }
}
