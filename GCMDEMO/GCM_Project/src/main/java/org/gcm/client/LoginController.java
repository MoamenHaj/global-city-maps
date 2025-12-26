package org.gcm.client;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.gcm.common.Message;
import org.gcm.common.dto.UserDto;
import org.gcm.common.enums.MessageType;

import java.io.IOException;

public class LoginController {

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblStatus;

    @FXML
    public void handleLogin() {
        String user = tfUsername.getText();
        String pass = pfPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblStatus.setText("Please enter username and password.");
            return;
        }

        new Thread(() -> {
            try {
                GcmClient client = GcmClient.getInstance();
                // Send login request
                String[] loginData = {user, pass};
                client.sendRequest(new Message(MessageType.LOGIN_REQUEST, loginData));

                // Wait for response
                Object response = client.waitForResponse();

                Platform.runLater(() -> {
                    // DEBUG: Keep this to see what happens
                    if (response != null) {
                        System.out.println("DEBUG Check: " + response.getClass().getName());
                    }

                    // --- FIX IS HERE ---
                    // The console showed we are receiving 'UserDto', not 'Message'
                    if (response instanceof UserDto) {
                        UserDto loggedUser = (UserDto) response;
                        ClientSession.getInstance().setUser(loggedUser);
                        System.out.println("Login Successful: " + loggedUser.getUsername());

                        // Proceed to next screen
                        loadMainView();

                    } else if (response instanceof Message) {
                        // Handle case where server DOES send a Message wrapper (safety check)
                        Message msg = (Message) response;
                        if (msg.getData() instanceof UserDto) {
                            UserDto loggedUser = (UserDto) msg.getData();
                            System.out.println("Login Successful (via Message): " + loggedUser.getUsername());
                            loadMainView();
                        } else {
                            lblStatus.setText("Login failed (Invalid Data).");
                        }
                    } else {
                        // If response is null or unknown
                        lblStatus.setText("Invalid username or password.");
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> lblStatus.setText("Connection Error."));
            }
        }).start();
    }

    @FXML
    public void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/RegisterView.fxml"));
            Parent root = loader.load();

            // الحصول على الـ Stage الحالي
            Stage stage = (Stage) tfUsername.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Error opening registration screen.");
        }
    }

    private void loadMainView() {
        try {
            // تحميل ملف الكتالوج
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/CatalogView.fxml"));
            Parent root = loader.load();

            // الحصول على النافذة الحالية (Stage)
            Stage stage = (Stage) tfUsername.getScene().getWindow();

            // تغيير المشهد
            stage.setTitle("GCM Catalog - Main Menu");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Error loading main view.");
        }
    }
}