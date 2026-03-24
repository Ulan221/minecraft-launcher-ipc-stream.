package ru.minecraft.launcher.ipc.listener.impl;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import ru.minecraft.launcher.ipc.listener.MessageListenerManager;
import ru.minecraft.launcher.ipc.message.Message;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;


/**
 * Default implementation of the {@link MessageListenerManager} interface.
 * <p>
 * This class manages listeners for different types of messages by maintaining
 * a mapping between message classes and lists of corresponding consumers.
 * It allows multiple listeners to be registered for the same message type,
 * supports removal of specific listeners, and invokes all registered listeners
 * when a message of the corresponding type is received.
 * </p>
 *
 * <p>
 * This implementation ensures that:
 * <ul>
 *     <li>Multiple listeners can be registered for a single message type.</li>
 *     <li>Listeners can be removed individually or by message type.</li>
 *     <li>All registered listeners for a message type are invoked when a message is received.</li>
 * </ul>
 * </p>
 */
@Slf4j
public class DefaultMessageListener implements MessageListenerManager {

    private final ClassValue<List<Consumer<? extends Message>>> listeners = new ClassValue<>() {
        @Override
        protected List<Consumer<? extends Message>> computeValue(final Class<?> type) {
            return new LinkedList<>();
        }
    };

    @Override
    public <T extends Message> void addMessageListener(@NonNull final Class<T> type, @NonNull final Consumer<T> listener) {
        final List<Consumer<? extends Message>> list = listeners.get(type);
        list.add(listener);
    }

    @Override
    public void removeMessageListenerByType(final Class<? extends Message> type) {
        final List<Consumer<? extends Message>> list = listeners.get(type);
        list.clear();
    }

    @Override
    public <T extends Message> void removeMessageListener(@NonNull final Class<T> type, @NonNull final Consumer<T> listener) {
        final List<Consumer<? extends Message>> list = listeners.get(type);
        list.remove(listener);
    }

    @Override
    public <T extends Message> void invokeMessageListenerByType(@NonNull final T message) {
        final List<Consumer<? extends Message>> list = listeners.get(message.getClass());
        for (Consumer<? extends Message> listener : list) {
            try {
                @SuppressWarnings("unchecked") final Consumer<T> typedListener = (Consumer<T>) listener;
                typedListener.accept(message);
            } catch (Exception e) {
                log.error("Error while executing listener", e);
            }
        }
    }
}

