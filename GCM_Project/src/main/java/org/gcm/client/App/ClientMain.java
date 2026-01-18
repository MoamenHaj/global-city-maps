package org.gcm.client.App;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.gcm.client.net.GcmClient;

import java.io.IOException;

public class ClientMain extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage primaryStage) throws Exception {
        ClientMain.primaryStage = primaryStage;   // ✅ SAVE IT (this is the missing line)

        try {
            GcmClient.initialize("localhost".trim(), 5555);
        } catch (IOException e) {
            System.err.println("Could not connect to server!");
            e.printStackTrace();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/CatalogView.fxml"));
        Parent root = loader.load();
        primaryStage.setTitle("GCM Catalog - Main Menu");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        if (primaryStage == null) {
            throw new IllegalStateException("ClientMain.primaryStage is null. Did you forget to assign it in start()?");
        }
        FXMLLoader loader = new FXMLLoader(ClientMain.class.getResource("/org/gcm/client/" + fxml + ".fxml"));
        Parent root = loader.load();
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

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