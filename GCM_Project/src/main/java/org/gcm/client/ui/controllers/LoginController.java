package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.gcm.client.session.ClientSession;
import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.TourDto;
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

                String[] loginData = {user, pass};
                client.sendRequest(new Message(MessageType.LOGIN_REQUEST, loginData));


                Object response = client.waitForResponse(5000);

                Platform.runLater(() -> {
                    if (response instanceof UserDto) {
                        UserDto loggedUser = (UserDto) response;
                        ClientSession.getInstance().setUser(loggedUser);
                        System.out.println("Login Successful: " + loggedUser.getUsername());

                        continueAfterLogin();
                    }
                    else if (response instanceof Message) {
                        Message msg = (Message) response;
                        if (msg.getData() instanceof UserDto) {
                            UserDto loggedUser = (UserDto) msg.getData();

                            // ✅ IMPORTANT: set session!
                            ClientSession.getInstance().setUser(loggedUser);

                            System.out.println("Login Successful (via Message): " + loggedUser.getUsername());
                            loadMainView();
                        } else {
                            lblStatus.setText("Login failed (Invalid Data).");
                        }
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


            Stage stage = (Stage) tfUsername.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Error opening registration screen.");
        }
    }

    private void loadMainView() {
        // Catalog is already open underneath (login is a modal/popup)
        Stage stage = (Stage) tfUsername.getScene().getWindow();
        stage.close();
    }

    private void continueAfterLogin() {
        TourDto pending = ClientSession.getInstance().getPendingPurchaseTour();

        if (pending != null) {
            ClientSession.getInstance().clearPendingPurchaseTour();
            openPaymentModal(pending);   // ✅ go straight to payment
            return;
        }

        loadMainView(); // default: catalog
    }
    private void openPaymentModal(TourDto tour) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/PaymentView.fxml"));
            Parent root = loader.load();

            PaymentController controller = loader.getController();
            controller.setPaymentData(tour, null);

            Stage stage = new Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Secure Payment");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            // after successful payment (or cancel), go to catalog
            loadMainView();

        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Error opening payment screen.");
        }
    }
    @FXML
    public void handleCancel() {
        Stage stage = (Stage) tfUsername.getScene().getWindow();
        stage.close();
    }

}