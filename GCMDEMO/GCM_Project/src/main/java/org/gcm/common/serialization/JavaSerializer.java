package org.gcm.common.serialization;

import java.io.*;
import java.util.Base64;

public class JavaSerializer {

    // Converts Object -> String (Safe for Database)
    public static String toString(Serializable object) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(object);
            oos.close();
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    // Converts String -> Object
    public static Object fromString(String base64String) {
        try {
            byte[] data = Base64.getDecoder().decode(base64String);
            ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data));
            return ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}