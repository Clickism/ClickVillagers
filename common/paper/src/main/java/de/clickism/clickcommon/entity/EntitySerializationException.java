package de.clickism.clickcommon.entity;

public class EntitySerializationException extends Exception {
    public EntitySerializationException(String message) {
        super(message);
    }

    public EntitySerializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
