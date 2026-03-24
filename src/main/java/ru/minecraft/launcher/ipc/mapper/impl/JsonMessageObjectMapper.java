package ru.minecraft.launcher.ipc.mapper.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.typeadapters.RuntimeTypeAdapterFactory;
import lombok.NonNull;
import ru.minecraft.launcher.ipc.exception.mapper.InvalidMessageFormatMapperException;
import ru.minecraft.launcher.ipc.mapper.MessageObjectMapper;
import ru.minecraft.launcher.ipc.message.Message;

import java.nio.charset.StandardCharsets;
import java.util.List;


/**
 * {@code JsonMessageObjectMapper} is an implementation of {@link MessageObjectMapper} that uses JSON for message serialization and deserialization.
 * <p>
 * This class utilizes Gson to convert {@link Message} objects into JSON-formatted byte arrays and vice versa.
 * It also supports dynamic registration of message types to enable polymorphic serialization.
 * </p>
 */
public class JsonMessageObjectMapper implements MessageObjectMapper {
    private final Gson gson;
    private final RuntimeTypeAdapterFactory<Message> adapterFactory;

    /**
     * Constructs a {@code JsonMessageObjectMapper} instance with a configured Gson instance.
     * <p>
     * It initializes a {@link RuntimeTypeAdapterFactory} to handle polymorphic serialization of message types.
     * </p>
     */
    public JsonMessageObjectMapper() {
        adapterFactory = RuntimeTypeAdapterFactory.of(Message.class, "messageType");
        gson = new GsonBuilder().registerTypeAdapterFactory(adapterFactory)
                .create();
    }

    @Override
    public byte[] mapToBytes(@NonNull final Message message) {
        return gson.toJson(message, Message.class).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public Message mapToObject(@NonNull final byte[] bytes) throws InvalidMessageFormatMapperException {
        if (bytes.length == 0) {
            throw new InvalidMessageFormatMapperException();
        }
        try {
            return gson.fromJson(new String(bytes, StandardCharsets.UTF_8), Message.class);
        } catch (Exception e) {
            throw new InvalidMessageFormatMapperException(e);
        }
    }

    @Override
    public void registerMessageType(@NonNull final Class<? extends Message> message) {
        adapterFactory.registerSubtype(message, message.getSimpleName());
    }

    @Override
    public void registerMessageTypeList(@NonNull final List<Class<? extends Message>> messageTypeList) {
        for (Class<? extends Message> messageType : messageTypeList) {
            registerMessageType(messageType);
        }
    }
}
