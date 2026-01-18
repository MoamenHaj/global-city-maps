package org.gcm.server.net.handlers;

import org.gcm.common.Message;
import org.gcm.common.dto.SupportRequestDto;
import org.gcm.common.enums.MessageType;
import org.gcm.common.ocsf.ConnectionToClient;
import org.gcm.server.service.SupportService;

import java.util.List;

public class SupportHandler {
    private final SupportService supportService;

    public SupportHandler() {
        this.supportService = SupportService.getInstance();
    }

    public void handleCreateRequest(Message request, ConnectionToClient client) {
        SupportRequestDto dto = (SupportRequestDto) request.getData();

        // Return the DTO with the Bot response inside it
        SupportRequestDto result =
                supportService.createRequest(dto.getUserId(), dto.getSubject(), dto.getDescription());

        HandlerUtil.safeSend(client, new Message(MessageType.CREATE_SUPPORT_REQUEST_RESPONSE, result));
    }

    public void handleGetAllRequests(Message request, ConnectionToClient client) {
        List<SupportRequestDto> list = supportService.getAllRequests();
        HandlerUtil.safeSend(client, new Message(MessageType.GET_ALL_SUPPORT_REQUESTS_RESPONSE, list));
    }

    // ✅ NEW: Customer notifications/inbox (only his requests + system notifications)
    public void handleGetUserRequests(Message request, ConnectionToClient client) {
        Long userId = (Long) request.getData();
        // Return ONLY "system notification" rows (filtered by subject)
        List<SupportRequestDto> list = supportService.getNotificationRequestsByUserId(userId);
        HandlerUtil.safeSend(client, new Message(MessageType.GET_USER_SUPPORT_REQUESTS_RESPONSE, list));
    }



    public void handleAnswerRequest(Message request, ConnectionToClient client) {
        // Expecting an Object[] { Long requestId, String answer }
        Object[] data = (Object[]) request.getData();
        Long requestId = (Long) data[0];
        String answer = (String) data[1];

        boolean success = supportService.answerRequest(requestId, answer);
        HandlerUtil.safeSend(client, new Message(MessageType.ANSWER_SUPPORT_REQUEST_RESPONSE, success));
    }
}
