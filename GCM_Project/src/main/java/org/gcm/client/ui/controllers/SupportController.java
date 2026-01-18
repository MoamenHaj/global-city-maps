package org.gcm.client.ui.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.gcm.client.net.GcmClient;
import org.gcm.client.session.ClientSession;
import org.gcm.common.Message;
import org.gcm.common.dto.SupportRequestDto;
import org.gcm.common.enums.MessageType;
import org.gcm.client.App.ClientMain;

public class SupportController {

    @FXML private TextField tfSubject;
    @FXML private TextArea taDescription;
    @FXML private Button btnSubmit;
    @FXML private Button btnBack;

    // These allow us to show/hide the Bot's answer area
    @FXML private VBox responseBox;
    @FXML private TextArea taResponse;

    @FXML
    public void initialize() {
        System.out.println("SUPPORT SCREEN IS LOADING...");
        // Hide the response box when the screen loads
        if (responseBox != null) {
            responseBox.setVisible(false);
        }
    }

    @FXML
    void handleSubmit(ActionEvent event) {
        String subject = tfSubject.getText();
        String desc = taDescription.getText();

        if (subject == null || subject.isEmpty() || desc == null || desc.isEmpty()) {
            showAlert("Error", "Please fill in all fields.");
            return;
        }

        try {
            //   the static helper method from  ClientSession class
            Long currentUserId = ClientSession.getCurrentUserId();

            if (currentUserId == null) {
                showAlert("Error", "You must be logged in.");
                return;
            }

            // Create the DTO
            SupportRequestDto requestDto = new SupportRequestDto(
                    null,
                    currentUserId,
                    subject,
                    desc,
                    null,
                    "OPEN",
                    null
            );

            // Send Request
            GcmClient client = GcmClient.getInstance();
            client.sendRequest(new Message(MessageType.CREATE_SUPPORT_REQUEST, requestDto));

            // Wait for response
            Object responseObj = client.waitForResponse(5000);

            if (responseObj instanceof SupportRequestDto) {
                handleServerResponse((SupportRequestDto) responseObj);
            } else {
                showAlert("Error", "Unexpected response from server.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Connection Error", "Could not send request: " + e.getMessage());
        }
    }

    private void handleServerResponse(SupportRequestDto response) {
        // Check if the Bot answered immediately
        if ("TREATED_BY_BOT".equals(response.getStatus())) {
            responseBox.setVisible(true);
            taResponse.setText(response.getResponse());
            showAlert("Automatic Reply", "The system has an immediate answer for you below.");
        } else {
            // It went to a human representative and the status is : OPEN
            responseBox.setVisible(false);
            showAlert("Success", "Your request has been sent to a representative. We will contact you soon.");
            // Clear the form
            tfSubject.clear();
            taDescription.clear();
        }
    }

    @FXML
    void handleBack(ActionEvent event) {
        try {
            ClientMain.setRoot("CatalogView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}