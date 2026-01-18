package org.gcm.server.net.handlers;

import org.gcm.common.ocsf.ConnectionToClient;

import java.io.IOException;

public final class HandlerUtil {
    private HandlerUtil() {}

    public static void safeSend(ConnectionToClient client, Object msg) {
        try {
            client.sendToClient(msg);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
