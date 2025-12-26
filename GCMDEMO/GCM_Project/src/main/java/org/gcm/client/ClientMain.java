package org.gcm.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ClientMain extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // 1. تهيئة الاتصال بالسيرفر قبل فتح الواجهة
        try {
            GcmClient.initialize("localhost", 5555);
        } catch (IOException e) {
            System.err.println("Could not connect to server!");
            e.printStackTrace();
            return;
        }

        // 2. تحميل ملف FXML
        // ملاحظة: المسار يبدأ بـ / ويشير إلى resources
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/LoginView.fxml"));
        Parent root = loader.load();

        primaryStage.setTitle("GCM Client Prototype");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    // إغلاق الاتصال عند إغلاق النافذة
    @Override
    public void stop() throws Exception {
        if (GcmClient.getInstance() != null) {
            GcmClient.getInstance().closeConnection();
        }
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}