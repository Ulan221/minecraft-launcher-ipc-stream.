package ru.minecraft.launcher.ipc.mapper;

import ru.minecraft.launcher.ipc.exception.mapper.InvalidMessageFormatMapperException;
import ru.minecraft.launcher.ipc.message.Message;

import java.util.List;

/**
 * The {@code MessageObjectMapper} interface defines the contract for mapping {@link Message} objects to byte arrays
 * and vice versa.
 * <p>
 * Implementations of this interface should provide the logic to serialize a {@link Message} object into a byte array
 * and to deserialize a byte array back into a {@link Message} object.
 * </p>
 *
 * @see Message
 */
public interface MessageObjectMapper {

    /**
     * Converts a {@link Message} object to a byte array representation.
     * <p>
     * This method should handle the serialization of the {@link Message} into a format that can be sent over a
     * network, written to a file, or otherwise transmitted.
     * </p>
     *
     * @param message the {@link Message} object to serialize
     * @return the byte array representation of the {@link Message}
     */
    byte[] mapToBytes(Message message);

    /**
     * Converts a byte array back into a {@link Message} object.
     * <p>
     * This method should handle the deserialization of a byte array back into a {@link Message} object, allowing
     * the original message data to be reconstructed from its serialized form.
     * </p>
     *
     * @param bytes the byte array to deserialize
     * @return the deserialized {@link Message} object
     * @throws InvalidMessageFormatMapperException if the byte array format is invalid or cannot be mapped to a message
     */
    Message mapToObject(byte[] bytes) throws InvalidMessageFormatMapperException;

    /**
     * Registers a new message type for serialization and deserialization.
     * <p>
     * This method associates a message class with its corresponding identifier to ensure correct processing.
     * </p>
     *
     * @param messageType the message type to register
     */
    void registerMessageType(Class<? extends Message> messageType);

    /**
     * Registers multiple message types for serialization and deserialization.
     * <p>
     * This method allows batch registration of message types, ensuring they can be properly mapped during processing.
     * </p>
     *
     * @param messageTypeList the list of message types to register
     */
    void registerMessageTypeList(List<Class<? extends Message>> messageTypeList);
}
