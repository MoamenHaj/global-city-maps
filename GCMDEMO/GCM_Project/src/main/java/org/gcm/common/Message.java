package org.gcm.common;

import org.gcm.common.enums.MessageType;

import java.io.Serial;
import java.io.Serializable;

// مهم جداً: must implement Serializable لكي ينتقل عبر الشبكة
public class Message implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private MessageType type;  // نوع الرسالة (مثلاً: هات الكتالوج)
    private Object data;       // البيانات (مثلاً: السعر الجديد، أو القائمة نفسها)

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