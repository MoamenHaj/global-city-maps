package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.SupportRequestDto;
import org.gcm.common.enums.MessageType;

public class ServiceWorkerController {

    @FXML private TableView<SupportRequestDto> tableRequests;
    @FXML private TableColumn<SupportRequestDto, Long> colId;
    @FXML private TableColumn<SupportRequestDto, String> colSubject;
    @FXML private TableColumn<SupportRequestDto, String> colDescription;

    @FXML private TextArea taReply; // Area to write the answer
    @FXML private Button btnSendReply;
    @FXML private Label lblStatus;

    private ObservableList<SupportRequestDto> requestsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configure Columns
        colId.setCellValueFactory(cell -> new SimpleLongProperty(cell.getValue().getRequestId()).asObject());
        colSubject.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSubject()));
        colDescription.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));

        tableRequests.setItems(requestsList);

        // Load the OPEN requests
        loadOpenRequests();
    }

    private void loadOpenRequests() {
        new Thread(() -> {
            try {
                // Send the request
                GcmClient.getInstance().sendRequest(new Message(MessageType.GET_ALL_SUPPORT_REQUESTS, null));

                // Wait for response
                Object response = GcmClient.getInstance().waitForResponse(5000);

                // -----------------------------------------------------------
                // GcmClient extracts the data automatically, so 'response' IS the List.
                if (response instanceof java.util.List) {
                    java.util.List<SupportRequestDto> list = (java.util.List<SupportRequestDto>) response;

                    // Update the table on the JavaFX Application Thread
                    Platform.runLater(() -> {
                        requestsList.setAll(list);
                        //  Filter client-side if the server sends everything we need just open cases
                         requestsList.removeIf(req -> !"OPEN".equals(req.getStatus()));
                    });
                } else {
                    System.out.println("Error: Expected List but got " + (response != null ? response.getClass() : "null"));
                }
                // ----------------- if the requests didn't match look above------------------

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    public void handleSendReply() {
        SupportRequestDto selected = tableRequests.getSelectionModel().getSelectedItem();
        String answerText = taReply.getText();

        if (selected == null || answerText.isEmpty()) {
            lblStatus.setText("Select a request and write an answer.");
            return;
        }

        new Thread(() -> {
            try {
                // Send: [RequestId, AnswerString]
                Object[] data = new Object[]{selected.getRequestId(), answerText};
                GcmClient.getInstance().sendRequest(new Message(MessageType.ANSWER_SUPPORT_REQUEST, data));

                Object response = GcmClient.getInstance().waitForResponse(5000);

                Platform.runLater(() -> {
                    lblStatus.setText("Reply sent!");
                    taReply.clear();
                    loadOpenRequests(); // Refresh table
                });

            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
    @FXML
    public void handleBack() {
        try {
            // Adjust "CatalogView" to whatever your main worker menu is
            org.gcm.client.App.ClientMain.setRoot("CatalogView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
