package org.gcm.client.ui.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.PoiDto;
import org.gcm.common.enums.MessageType;
import org.gcm.common.serialization.JavaSerializer;

import java.io.IOException;

public class AddPoiController {

    @FXML private TextField tfCityId;
    @FXML private TextField tfName;
    @FXML private TextArea taDesc;
    @FXML private TextField tfType;
    @FXML private TextField tfLat;
    @FXML private TextField tfLng;
    @FXML private Label lblStatus;

    private Long passedCityId;
    private PoiDto editingPoi;

    public void setPoiData(CityDto city, PoiDto poi) {
        if (city != null) {
            this.passedCityId = city.getCityId();
            if (tfCityId != null) {
                tfCityId.setText(String.valueOf(city.getCityId()));
                tfCityId.setDisable(true);
            }
        }
        if (poi != null) {
            this.editingPoi = poi;
            if (tfName != null) tfName.setText(poi.getName());
            if (taDesc != null) taDesc.setText(poi.getDescription());
            if (tfLat != null) tfLat.setText(String.valueOf(poi.getLat()));
            if (tfLng != null) tfLng.setText(String.valueOf(poi.getLng()));
            if (lblStatus != null) lblStatus.setText("Editing: " + poi.getName());
        }
    }

    @FXML
    public void handleSubmit() {
        try {
            String name = tfName.getText();
            String description = taDesc.getText();
            double latitude = Double.parseDouble(tfLat.getText());
            double longitude = Double.parseDouble(tfLng.getText());

            if (name.isEmpty() || passedCityId == null) {
                showAlert("Error", "Name and City ID are required.");
                return;
            }

            boolean isEdit = (editingPoi != null && editingPoi.getId() != null && editingPoi.getId() > 0);

            Long poiId = isEdit ? editingPoi.getId() : 0L;

            PoiDto dto = new PoiDto(
                    poiId,
                    name,
                    description,
                    latitude,
                    longitude,
                    0L
            );
            dto.setCityId(passedCityId);

            if (isEdit) {
                String payload = JavaSerializer.toString(dto);

                Object[] data = new Object[] {
                        1L,
                        "POI",
                        poiId,
                        "UPDATE",
                        payload
                };

                GcmClient.getInstance().sendRequest(new Message(MessageType.WORKER_UPDATE_REQUEST, data));
                showAlert("Submitted", "POI update request sent to manager approval.");
            } else {
                GcmClient.getInstance().sendRequest(new Message(MessageType.ADD_POI_REQUEST, dto));
                showAlert("Submitted", "New POI request sent to manager approval.");
            }

            handleBackToPoiManagement();

        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Latitude and Longitude must be numeric values.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Unexpected error: " + e.getMessage());
        }
    }


    private void handleBackToPoiManagement() {
        try {
            Stage stage = (Stage) tfName.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/AddPoiView.fxml"));
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Could not return to POI Management window.");
        }
    }

    @FXML
    public void handleBack() {
        try {
            Stage stage = null;

            if (lblStatus != null && lblStatus.getScene() != null) {
                stage = (Stage) lblStatus.getScene().getWindow();
            } else if (tfName != null && tfName.getScene() != null) {
                stage = (Stage) tfName.getScene().getWindow();
            }

            if (stage != null) {
                stage.close();
            } else {
                System.err.println("Could not find stage to close!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void showAlert(String title, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}