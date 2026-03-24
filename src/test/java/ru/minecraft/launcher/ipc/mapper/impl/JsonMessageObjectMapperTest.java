package ru.minecraft.launcher.ipc.mapper.impl;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.minecraft.launcher.ipc.exception.mapper.InvalidMessageFormatMapperException;
import ru.minecraft.launcher.ipc.message.Message;

import java.nio.charset.StandardCharsets;
import java.util.List;

class JsonMessageObjectMapperTest {
    private JsonMessageObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new JsonMessageObjectMapper();
        mapper.registerMessageType(TestMessage.class);
    }

    @Test
    void testMapToBytes_ShouldSerializeMessage() {
        final TestMessage message = new TestMessage("test123");
        final byte[] result = mapper.mapToBytes(message);
        Assertions.assertNotNull(result);
        final String json = new String(result, StandardCharsets.UTF_8);
        Assertions.assertTrue(json.contains("\"content\":\"test123\""));
        Assertions.assertTrue(json.contains("\"messageType\":\"TestMessage\""));
    }

    @Test
    void testMapToObject_ShouldDeserializeMessage() throws InvalidMessageFormatMapperException {
        final String json = "{\"messageType\":\"TestMessage\",\"content\":\"Hello, world!\"}";
        final byte[] bytes = json.getBytes();
        final Message result = mapper.mapToObject(bytes);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result instanceof TestMessage);
        Assertions.assertEquals("Hello, world!", ((TestMessage) result).content());
    }

    @Test
    void testMapToObject_ShouldThrowExceptionOnInvalidFormat() {
        final byte[] invalidData = "invalid json".getBytes();
        Assertions.assertThrows(InvalidMessageFormatMapperException.class, () -> mapper.mapToObject(invalidData));
    }

    @Test
    void testRegisterMessageType_ShouldRegisterNewType() throws InvalidMessageFormatMapperException {
        mapper.registerMessageType(AnotherMessage1.class);
        final String json = "{\"messageType\":\"AnotherMessage1\",\"data\":\"test\"}";
        final byte[] bytes = json.getBytes();
        final Message result = mapper.mapToObject(bytes);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result instanceof AnotherMessage1);
    }

    @Test
    void testRegisterMessageTypeList_ShouldRegisterMultipleTypes() throws InvalidMessageFormatMapperException {
        mapper.registerMessageTypeList(List.of(AnotherMessage.class));
        final String json = "{\"messageType\":\"AnotherMessage\",\"data\":42}";
        final byte[] bytes = json.getBytes();
        final Message result = mapper.mapToObject(bytes);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result instanceof AnotherMessage);
        Assertions.assertEquals(42, ((AnotherMessage) result).data());

    }

    record TestMessage(String content) implements Message {

    }


    record AnotherMessage(int data) implements Message {

    }


    record AnotherMessage1(int data1) implements Message {

    }
}
