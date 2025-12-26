package org.gcm.client;

import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.enums.MessageType;
import java.io.IOException;
import java.util.List;

public class ClientTest {
    public static void main(String[] args) {
        try {
            // 1. الاتصال بالسيرفر
            System.out.println("--- Client Starting ---");
            GcmClient.initialize("localhost", 5555);
            GcmClient client = GcmClient.getInstance();

            // 2. إرسال طلب "هات الكتالوج"
            Message request = new Message(MessageType.GET_CATALOG_REQUEST, null);
            client.sendRequest(request);

            // 3. انتظار الرد وطباعته
            System.out.println("⏳ Waiting for server response...");
            Object response = client.waitForResponse();

            if (response instanceof List) {
                List<CityDto> cities = (List<CityDto>) response;
                System.out.println("\n✅ Catalog Received:");
                for (CityDto city : cities) {
                    System.out.println(city.toString());
                }
            }

            // إغلاق العميل
            client.closeConnection();
            System.exit(0);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}