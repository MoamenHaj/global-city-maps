package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.gcm.client.net.GcmClient;
import org.gcm.client.session.ClientSession;
import org.gcm.common.Message;
import org.gcm.common.dto.SupportRequestDto;
import org.gcm.common.dto.UserDto;
import org.gcm.common.enums.MessageType;

import java.io.IOException;
import java.util.List;

public class NotificationsController {

    @FXML private VBox listContainer;

    @FXML
    public void initialize() {
        loadNotifications();
    }

    @FXML
    public void handleRefresh() {
        loadNotifications();
    }

    private void loadNotifications() {
        listContainer.getChildren().clear();

        UserDto user = ClientSession.getInstance().getUser();
        if (user == null) {
            Label l = new Label("You must login to see notifications.");
            l.setStyle("-fx-text-fill: #666; -fx-font-size: 14px;");
            listContainer.getChildren().add(l);
            return;
        }

        Long userId = user.getId();

        new Thread(() -> {
            try {
                GcmClient.getInstance().sendRequest(
                        new Message(MessageType.GET_USER_SUPPORT_REQUESTS, userId)
                );

                Object resp = GcmClient.getInstance().waitForResponse(5000);

                List<SupportRequestDto> list = null;

                if (resp instanceof List) {
                    list = (List<SupportRequestDto>) resp;
                } else if (resp instanceof Message m && m.getType() == MessageType.GET_USER_SUPPORT_REQUESTS_RESPONSE) {
                    list = (List<SupportRequestDto>) m.getData();
                }

                List<SupportRequestDto> finalList = list;
                Platform.runLater(() -> render(finalList));

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    Label l = new Label("Failed to load notifications.");
                    l.setStyle("-fx-text-fill: #d32f2f; -fx-font-size: 14px;");
                    listContainer.getChildren().add(l);
                });
            }
        }).start();
    }

    private void render(List<SupportRequestDto> list) {
        listContainer.getChildren().clear();

        if (list == null || list.isEmpty()) {
            Label l = new Label("No messages.");
            l.setStyle("-fx-text-fill: #666; -fx-font-size: 14px;");
            listContainer.getChildren().add(l);
            return;
        }

        for (SupportRequestDto r : list) {
            // --- FILTER LOGIC ---
            // If the request was handled by the bot, skip it.
            // We only want to see OPEN (pending) or CLOSED (human/system) requests.
            if ("TREATED_BY_BOT".equals(r.getStatus())) {
                continue;
            }
            // --------------------

            VBox card = new VBox(6);
            card.setStyle("-fx-background-color: white; -fx-padding: 12; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 6, 0, 0, 2); " +
                    "-fx-background-radius: 6; -fx-border-color: #e0e0e0; -fx-border-radius: 6;");

            // 1. Subject
            Label title = new Label(r.getSubject());
            title.setStyle("-fx-font-weight: bold; -fx-text-fill: #0d1b2a; -fx-font-size: 15px;");

            // 2. Question
            Label question = new Label("You: " + r.getDescription());
            question.setWrapText(true);
            question.setStyle("-fx-text-fill: #666; -fx-font-size: 13px; -fx-font-style: italic;");

            card.getChildren().addAll(title, question);

            // 3. Human Reply (Green Box)
            if (r.getResponse() != null && !r.getResponse().isEmpty()) {
                Label answerLabel = new Label("Reply:");
                answerLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e7d32; -fx-font-size: 12px;");

                Label answerText = new Label(r.getResponse());
                answerText.setWrapText(true);
                answerText.setStyle("-fx-text-fill: #1b5e20; -fx-font-size: 13px;");

                VBox answerBox = new VBox(2, answerLabel, answerText);
                answerBox.setStyle("-fx-background-color: #e8f5e9; -fx-padding: 8; -fx-background-radius: 4;");

                card.getChildren().add(answerBox);
            } else {
                // Status is OPEN
                Label pending = new Label("(Waiting for support...)");
                pending.setStyle("-fx-text-fill: #f57c00; -fx-font-size: 11px;");
                card.getChildren().add(pending);
            }

            // 4. Date Footer
            String status = (r.getStatus() != null) ? r.getStatus() : "";
            String date = (r.getCreatedDate() != null) ? r.getCreatedDate().toString() : "";
            Label meta = new Label(status + " • " + date);
            meta.setStyle("-fx-text-fill: #999; -fx-font-size: 10px; -fx-padding: 5 0 0 0;");

            card.getChildren().add(meta);

            listContainer.getChildren().add(card);
        }
    }

    @FXML
    public void handleBack() {
        try {
            Stage stage = (Stage) listContainer.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/org/gcm/client/CatalogView.fxml"))));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
