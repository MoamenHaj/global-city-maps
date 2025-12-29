package org.gcm.server.net.handlers;

import org.gcm.common.Message;
import org.gcm.server.common.JavaSerializer;
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.PoiDto;
import org.gcm.common.enums.MessageType;
import org.gcm.common.ocsf.ConnectionToClient;
import org.gcm.server.common.JavaSerializer; // ✅ keep this one if that's your real path
import org.gcm.server.service.RequestService;

public class RequestHandler {

    private final RequestService requestService;

    public RequestHandler(RequestService requestService) {
        this.requestService = requestService;
    }

    public void handleWorkerUpdate(Message request, ConnectionToClient client) {
        try {
            Object[] data = (Object[]) request.getData();

            Long userId = (Long) data[0];
            String entityType = (String) data[1];
            Long relatedId = (Long) data[2];
            String actionType = (String) data[3];
            String encodedPayload = (String) data[4];

            boolean success = requestService.createRequest(
                    userId, entityType, relatedId, actionType, encodedPayload
            );

            HandlerUtil.safeSend(client, new Message(MessageType.WORKER_UPDATE_RESPONSE, success));
            System.out.println("✅ " + entityType + " request saved for Manager approval.");

        } catch (Exception e) {
            e.printStackTrace();
            HandlerUtil.safeSend(client, new Message(MessageType.ERROR_RESPONSE, "Failed to process worker request."));
        }
    }

    public void handleGetPending(Message request, ConnectionToClient client) {
        HandlerUtil.safeSend(client,
                new Message(MessageType.GET_PENDING_REQUESTS_RESPONSE, requestService.getPendingRequests())
        );
    }

    public void handleApprove(Message request, ConnectionToClient client) {
        boolean approved = requestService.approveRequest((Long) request.getData());
        HandlerUtil.safeSend(client, new Message(MessageType.APPROVE_REQUEST_RESPONSE, approved));
    }

    public void handleReject(Message request, ConnectionToClient client) {
        boolean rejected = requestService.rejectRequest((Long) request.getData());
        HandlerUtil.safeSend(client, new Message(MessageType.REJECT_REQUEST_RESPONSE, rejected));
    }

    public void handleAddCityRequest(Message request, ConnectionToClient client) {
        String serializedData;

        if (request.getData() instanceof String cityName) {
            CityDto tempDto = new CityDto(0L, cityName, "Pending Description", 0, 0.0, "$");
            serializedData = JavaSerializer.toString(tempDto);
        } else if (request.getData() instanceof CityDto cityDto) {
            serializedData = JavaSerializer.toString(cityDto);
        } else {
            HandlerUtil.safeSend(client, new Message(MessageType.ERROR_RESPONSE, "Invalid City Data"));
            return;
        }

        boolean cityReqCreated = requestService.createRequest(
                1L,
                "CITY",
                null,
                "CREATE",
                serializedData
        );

        HandlerUtil.safeSend(client, new Message(MessageType.ADD_CITY_RESPONSE, cityReqCreated));
        System.out.println("🏙️ City creation request sent to manager approval.");
    }

    public void handleUpdateCityRequest(Message request, ConnectionToClient client) {
        CityDto cityDto = (CityDto) request.getData();
        String serializedCity = JavaSerializer.toString(cityDto);

        boolean updateReqCreated = requestService.createRequest(
                1L,
                "CITY",
                cityDto.getCityId(),
                "UPDATE",
                serializedCity
        );

        HandlerUtil.safeSend(client, new Message(MessageType.UPDATE_CITY_RESPONSE, updateReqCreated));
    }

    public void handleDeleteCityRequest(Message request, ConnectionToClient client) {
        Long cityId = (Long) request.getData();

        boolean deleting = requestService.createRequest(
                1L,
                "CITY",
                cityId,
                "DELETE",
                ""
        );

        HandlerUtil.safeSend(client, new Message(MessageType.DELETE_CITY_RESPONSE, deleting));
    }

    public void handleAddPoiRequest(Message request, ConnectionToClient client) {
        PoiDto poiDto = (PoiDto) request.getData();
        String serializedPoi = JavaSerializer.toString(poiDto);

        boolean poiReqCreated = requestService.createRequest(
                1L,
                "POI",
                null,
                "CREATE",
                serializedPoi
        );

        HandlerUtil.safeSend(client, new Message(MessageType.ADD_POI_RESPONSE, poiReqCreated));
    }
}
