package ru.minecraft.launcher.ipc.listener.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.minecraft.launcher.ipc.message.Message;

import java.util.function.Consumer;


class DefaultMessageListenerTest {
    private DefaultMessageListener listenerManager;

    @BeforeEach
    void setUp() {
        listenerManager = new DefaultMessageListener();
    }

    static class TestMessage implements Message {
    }

    @Test
    void testAddAndInvokeMessageListener() {
        final TestMessage testMessage = new TestMessage();
        final Consumer<TestMessage> mockListener = Mockito.mock(Consumer.class);
        listenerManager.addMessageListener(TestMessage.class, mockListener);
        listenerManager.invokeMessageListenerByType(testMessage);

        Mockito.verify(mockListener, Mockito.times(1)).accept(testMessage);
    }

    @Test
    void testRemoveMessageListenerByType() {
        final Consumer<TestMessage> mockListener = Mockito.mock(Consumer.class);
        listenerManager.addMessageListener(TestMessage.class, mockListener);
        listenerManager.removeMessageListenerByType(TestMessage.class);
        final TestMessage testMessage = new TestMessage();
        listenerManager.invokeMessageListenerByType(testMessage);

        Mockito.verify(mockListener, Mockito.never()).accept(Mockito.any());
    }

    @Test
    void testRemoveSpecificMessageListener() {
        final Consumer<TestMessage> mockListener1 = Mockito.mock(Consumer.class);
        final Consumer<TestMessage> mockListener2 = Mockito.mock(Consumer.class);
        listenerManager.addMessageListener(TestMessage.class, mockListener1);
        listenerManager.addMessageListener(TestMessage.class, mockListener2);
        listenerManager.removeMessageListener(TestMessage.class, mockListener1);
        final TestMessage testMessage = new TestMessage();
        listenerManager.invokeMessageListenerByType(testMessage);

        Mockito.verify(mockListener1, Mockito.never()).accept(Mockito.any());
        Mockito.verify(mockListener2, Mockito.times(1)).accept(testMessage);
    }
}
