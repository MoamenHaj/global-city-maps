package org.gcm.server.net.handlers;

import org.gcm.common.Message;
import org.gcm.common.enums.MessageType;
import org.gcm.common.ocsf.ConnectionToClient;
import org.gcm.server.service.CustomerCardService;

public class CustomerCardHandler {
    private final CustomerCardService service;



    public CustomerCardHandler(CustomerCardService service) {
        this.service = service;
    }

    public void handleGetCard(Message req, ConnectionToClient client) {
        Long userId = (Long) req.getData();
        HandlerUtil.safeSend(client,
                new Message(MessageType.GET_CUSTOMER_CARD_RESPONSE, service.getCustomerCard(userId)));
    }

    public void handleUpdateCard(Message req, ConnectionToClient client) {
        boolean ok = service.updateCustomerCard((org.gcm.common.dto.CustomerCardDto) req.getData());
        HandlerUtil.safeSend(client,
                new Message(MessageType.UPDATE_CUSTOMER_CARD_RESPONSE, ok));
    }
    public void handleGetAllCustomers(Message req, ConnectionToClient client) {
        HandlerUtil.safeSend(
                client,
                new Message(
                        MessageType.GET_ALL_CUSTOMERS_RESPONSE,
                        service.getAllCustomers()
                )
        );
    }



}
