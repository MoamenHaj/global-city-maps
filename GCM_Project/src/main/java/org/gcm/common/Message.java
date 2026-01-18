package org.gcm.common;

import org.gcm.common.enums.MessageType;

import java.io.Serial;
import java.io.Serializable;

public class Message implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private MessageType type;
    private Object data;

    // Constructor
    public Message(MessageType type, Object data) {
        this.type = type;
        this.data = data;
    }

    // Getters
    public MessageType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }

    @Override
    public String toString() {
        return "Message{" + "type=" + type + ", data=" + data + '}';
    }
}