package org.gcm.server.net.handlers;

import org.gcm.common.Message;
import org.gcm.common.dto.MapResponseDto;
import org.gcm.common.enums.MessageType;
import org.gcm.common.ocsf.ConnectionToClient;
import org.gcm.server.entity.AppUser;
import org.gcm.server.repo.GcmRepository;
import org.gcm.server.service.MapService;

public class MapHandler {

    private final MapService mapService;
    private final GcmRepository repository;

    public MapHandler(MapService mapService, GcmRepository repository) {
        this.mapService = mapService;
        this.repository = repository;
    }

    public void handleGetMap(Message request, ConnectionToClient client) {
        try {
            Object[] params = (Object[]) request.getData();
            Long tId = (Long) params[0];
            Long uId = (Long) params[1];

            AppUser userEntity = repository.findById(AppUser.class, uId);

            MapResponseDto response = mapService.getMapForTour(tId, userEntity);
            HandlerUtil.safeSend(client, new Message(MessageType.GET_MAP_RESPONSE, response));

        } catch (IllegalAccessException e) {
            HandlerUtil.safeSend(client, new Message(MessageType.ERROR_RESPONSE, e.getMessage()));

        } catch (Exception e) {
            e.printStackTrace();
            HandlerUtil.safeSend(client, new Message(
                    MessageType.ERROR_RESPONSE,
                    "Failed to load map: " + e.getMessage()
            ));
        }
    }

}
