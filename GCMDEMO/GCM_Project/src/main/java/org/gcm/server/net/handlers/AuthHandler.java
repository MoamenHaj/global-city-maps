package org.gcm.server.net.handlers;

import org.gcm.common.Message;
import org.gcm.common.enums.MessageType;
import org.gcm.common.ocsf.ConnectionToClient;
import org.gcm.server.service.UserService;

public class AuthHandler {

    private final UserService userService;

    public AuthHandler(UserService userService) {
        this.userService = userService;
    }

    public boolean canHandle(MessageType type) {
        return type == MessageType.LOGIN_REQUEST || type == MessageType.REGISTER_REQUEST;
    }

    public void handle(Message request, ConnectionToClient client) throws Exception {
        switch (request.getType()) {
            case LOGIN_REQUEST: {
                String[] creds = (String[]) request.getData();
                client.sendToClient(new Message(MessageType.LOGIN_RESPONSE,
                        userService.login(creds[0], creds[1])));
                break;
            }

            case REGISTER_REQUEST: {
                if (request.getData() instanceof String[]) {
                    String[] regData = (String[]) request.getData();
                    boolean success = userService.register(
                            regData[0], regData[1], regData[2], regData[3], regData[4], regData[5]
                    );
                    client.sendToClient(new Message(MessageType.REGISTER_RESPONSE, success));
                }
                break;
            }
        }
    }
}

