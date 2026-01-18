package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.gcm.client.net.GcmClient;
import org.gcm.client.session.ClientSession;
import org.gcm.common.Message;
import org.gcm.common.dto.CustomerCardDto;
import org.gcm.common.dto.PurchaseReportDto;
import org.gcm.common.enums.MessageType;

import java.io.IOException;

public class CustomerCardController {

    @FXML private TextField tfUsername;
    @FXML private TextField tfEmail;
    @FXML private TextField tfPhone;
    @FXML private Label lblStatus;

    @FXML private TableView<PurchaseReportDto> tblHistory;
    @FXML private TableColumn<PurchaseReportDto, String> colCity;
    @FXML private TableColumn<PurchaseReportDto, String> colType;
    @FXML private TableColumn<PurchaseReportDto, String> colDate;
    @FXML private TableColumn<PurchaseReportDto, String> colMapName;


    private CustomerCardDto currentCard;

    @FXML
    public void initialize() {
        colMapName.setCellValueFactory(new PropertyValueFactory<>("tourName"));
        colCity.setCellValueFactory(new PropertyValueFactory<>("cityName"));
        colType.setCellValueFactory(new PropertyValueFactory<>("purchaseType"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));

        loadMyCard();
    }

    private void loadMyCard() {
        Long myId = ClientSession.getInstance().getUser().getId();

        new Thread(() -> {
            try {
                GcmClient.getInstance().sendRequest(
                        new Message(MessageType.GET_CUSTOMER_CARD_REQUEST, myId)
                );

                Object resp = GcmClient.getInstance().waitForResponse(5000);
                CustomerCardDto dto = (CustomerCardDto) resp;

                Platform.runLater(() -> {
                    currentCard = dto;
                    if (dto == null) {
                        lblStatus.setText("Failed to load card.");
                        return;
                    }

                    tfUsername.setText(dto.getUsername());
                    tfEmail.setText(dto.getEmail());
                    tfPhone.setText(dto.getPhone());
                    tblHistory.getItems().setAll(dto.getPurchases());
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> lblStatus.setText("Failed to load card."));
            }
        }).start();
    }

    @FXML
    private void handleSave() {
        if (currentCard == null) return;

        currentCard.setUsername(tfUsername.getText().trim());
        currentCard.setEmail(tfEmail.getText().trim());
        currentCard.setPhone(tfPhone.getText().trim());

        new Thread(() -> {
            try {
                GcmClient.getInstance().sendRequest(
                        new Message(MessageType.UPDATE_CUSTOMER_CARD_REQUEST, currentCard)
                );

                Object resp = GcmClient.getInstance().waitForResponse(5000);
                boolean ok = (boolean) resp;

                Platform.runLater(() -> lblStatus.setText(ok ? "Saved " : "Save failed "));
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> lblStatus.setText("Save failed "));
            }
        }).start();
    }

    @FXML
    private void handleBack() {
        try {
            Stage stage = (Stage) tblHistory.getScene().getWindow();
            stage.setScene(new Scene(
                    FXMLLoader.load(getClass().getResource("/org/gcm/client/CatalogView.fxml"))
            ));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
