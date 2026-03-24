
package ru.minecraft.launcher.ipc.listener;

import ru.minecraft.launcher.ipc.message.Message;

import java.util.function.Consumer;

/**
 * Interface for managing message listeners.
 * Provides methods to add, remove, and invoke listeners for specific message types.
 */
public interface MessageListenerManager {

    /**
     * Adds a listener for a specific message type.
     *
     * @param <T>      The type of the message that the listener will process.
     * @param type     The class of the message type.
     * @param listener The listener that will process messages of this type.
     */
    <T extends Message> void addMessageListener(Class<T> type, Consumer<T> listener);

    /**
     * Removes all listeners for a specific message type.
     *
     * @param type The class of the message type.
     */
     void removeMessageListenerByType(Class<? extends Message> type);

    /**
     * Removes a specific listener for a given message type.
     *
     * @param <T>      The type of the message for which the listener is being removed.
     * @param type     The class of the message type.
     * @param listener The listener to be removed.
     */
    <T extends Message> void removeMessageListener(Class<T> type, Consumer<T> listener);

    /**
     * Invokes the listener(s) to process a message of a specific type.
     *
     * @param <T>     The type of the message to be processed.
     * @param message The message to be passed to the listener(s).
     */
    <T extends Message> void invokeMessageListenerByType(T message);
}
