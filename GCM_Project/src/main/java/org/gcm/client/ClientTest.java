package org.gcm.client;

import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.enums.MessageType;
import java.io.IOException;
import java.util.List;

public class ClientTest {
    public static void main(String[] args) {
        try {
            System.out.println("--- Client Starting ---");
            GcmClient.initialize("localhost", 5555);
            GcmClient client = GcmClient.getInstance();

            Message request = new Message(MessageType.GET_CATALOG_REQUEST, null);
            client.sendRequest(request);

            System.out.println("⏳ Waiting for server response...");
            Object response = client.waitForResponse(5000);

            if (response instanceof List) {
                List<CityDto> cities = (List<CityDto>) response;
                System.out.println("\n Catalog Received:");
                for (CityDto city : cities) {
                    System.out.println(city.toString());
                }
            }

            client.closeConnection();
            System.exit(0);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}