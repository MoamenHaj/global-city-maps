package org.gcm.server.net.handlers;

import org.gcm.common.Message;
import org.gcm.common.enums.MessageType;
import org.gcm.common.ocsf.ConnectionToClient;
import org.gcm.server.entity.AppUser;
import org.gcm.server.repo.GcmRepository;
import org.gcm.server.service.PurchaseService;

public class PurchaseHandler {

    private final GcmRepository repository;

    public PurchaseHandler(GcmRepository repository) {
        this.repository = repository;
    }

    public void handlePurchase(Message request, ConnectionToClient client) {
        Object[] pData = (Object[]) request.getData();
        Long pUserId = (Long) pData[0];
        Long pTourId = (Long) pData[1];

        AppUser user = repository.findById(AppUser.class, pUserId);
        if (user == null) {
            HandlerUtil.safeSend(client, new Message(MessageType.ERROR_RESPONSE, "User not found"));
            return;
        }

        boolean success = purchaseService.purchaseTour(pUserId, pTourId);
        HandlerUtil.safeSend(client, new Message(MessageType.PURCHASE_TOUR_RESPONSE, success));
    }

    private final PurchaseService purchaseService = PurchaseService.getInstance();

    public void handlePurchaseReport(Message request, ConnectionToClient client) {
        HandlerUtil.safeSend(client,
                new Message(MessageType.GET_PURCHASE_REPORT_RESPONSE, purchaseService.getPurchaseReport())
        );
    }

}

