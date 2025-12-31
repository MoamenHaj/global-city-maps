package org.gcm.client.ui.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.gcm.client.session.ClientSession;
import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.UserDto;
import org.gcm.common.enums.MessageType;
import org.gcm.common.serialization.JavaSerializer;

import java.io.IOException;

public class AddCityController {
    @FXML private TextField tfName;
    @FXML private TextArea taDesc;
    @FXML private Label lblStatus;
    @FXML private Label lblTitle; // To change title to "Edit City"
    @FXML private Button btnSubmit;

    private Long cityIdToEdit = null;

    // ✅ Method to initialize form for EDITING
    public void setCityData(CityDto city) {
        if (city != null) {
            this.cityIdToEdit = city.getCityId();
            tfName.setText(city.getCityName());
            taDesc.setText(city.getDescription());
            
            if (lblTitle != null) lblTitle.setText("Edit City");
            if (btnSubmit != null) btnSubmit.setText("Save Changes");
        }
    }

    @FXML
    public void handleSubmit() {
        String name = tfName.getText();
        String desc = taDesc.getText();

        if(name.isEmpty() || desc.isEmpty()) {
            lblStatus.setText("All fields are required.");
            return;
        }

        UserDto user = ClientSession.getInstance().getUser();

        CityDto cityData = new CityDto(cityIdToEdit, name, desc, 0, 0.0, "$");

        String payload = JavaSerializer.toString(cityData);

        String action = (cityIdToEdit == null) ? "CREATE" : "UPDATE";
        Long relatedId = cityIdToEdit;

        Object[] reqData = { user.getId(), "CITY", relatedId, action, payload };

        new Thread(() -> {
            GcmClient.getInstance().sendRequest(new Message(MessageType.WORKER_UPDATE_REQUEST, reqData));

            Object response = GcmClient.getInstance().waitForResponse(5000);

            javafx.application.Platform.runLater(() -> {
                if (response instanceof Message) {
                    Message resMsg = (Message) response;
                    if (resMsg.getType() == MessageType.WORKER_UPDATE_RESPONSE && Boolean.TRUE.equals(resMsg.getData())) {
                        lblStatus.setText("Request sent to Manager!");
                        return;
                    }
                }
                lblStatus.setText("Request sent for approval!");
            });
        }).start();

    }
    
    @FXML
    public void handleBack() {
        try {
            Stage stage = (Stage) tfName.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/org/gcm/client/ContentDashboard.fxml"))));
        } catch (IOException e) { e.printStackTrace(); }
    }
}