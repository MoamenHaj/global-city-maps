package org.gcm.client;

import org.gcm.common.Message;
import org.gcm.common.dto.PoiDto;
import org.gcm.common.enums.MessageType;
import org.gcm.ocsf.AbstractClient;
import java.io.IOException;
import java.util.List;

public class GcmClient extends AbstractClient {

    private static GcmClient instance;
    public static org.gcm.client.EditTourController editTourController;
    // لتخزين الرد القادم من السيرفر (سنحتاجه لاحقاً لربطه بالواجهة)
    private Object lastResponse;
    private boolean isWaitingForResponse = false;

    // Constructor
    private GcmClient(String host, int port) throws IOException {
        super(host, port);
        openConnection();
        System.out.println("✅ Client connected to server on " + host + ":" + port);
    }

    // Singleton Pattern: لضمان وجود عميل واحد فقط في التطبيق
    public static void initialize(String host, int port) throws IOException {
        if (instance == null) {
            instance = new GcmClient(host, port);
        }
    }

    public static GcmClient getInstance() {
        return instance;
    }

    /**
     * هذا الميثود يتم استدعاؤه أوتوماتيكياً عند وصول رسالة من السيرفر
     * (يقابل handleMessageFromServer في ChatClient)
     */
    @Override
    protected void handleMessageFromServer(Object msg) {
        if (msg instanceof Message) {
            Message message = (Message) msg;
            System.out.println("📩 Response received: " + message.getType());

            // -----------------------------------------------------------
            // ✅ NEW: ROUTING LOGIC (Send data to the active screen)
            // -----------------------------------------------------------
            switch (message.getType()) {
                case GET_CITY_POIS_RESPONSE:
                    // Check if the Edit Screen is open and waiting
                    if (editTourController != null) {
                        List<PoiDto> pois = (List<PoiDto>) message.getData();
                        // Update UI on the JavaFX Thread
                        javafx.application.Platform.runLater(() -> {
                            editTourController.setPoisList(pois);
                        });
                    }
                    break;

                // You can add more cases here later (e.g. for Refreshing tables)
            }

            // -----------------------------------------------------------
            // ✅ KEEP YOUR EXISTING LOGIC (For synchronous requests)
            // -----------------------------------------------------------
            lastResponse = message.getData();
            isWaitingForResponse = false;

        } else {
            System.out.println("Unknown message type received: " + msg.getClass());
        }
    }

    /**
     * إرسال طلب للسيرفر
     */
    public void sendRequest(Message message) {
        try {
            isWaitingForResponse = true;
            sendToServer(message);
        } catch (IOException e) {
            System.err.println("❌ Failed to send message to server.");
            e.printStackTrace();
        }
    }

    // دوال مساعدة لانتظار الرد (Blocking - بسيطة للمرحلة الحالية)
    public Object waitForResponse() {
        while (isWaitingForResponse) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        return lastResponse;
    }
}

