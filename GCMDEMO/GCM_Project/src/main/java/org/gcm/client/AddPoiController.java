package org.gcm.client;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.PoiDto;
import org.gcm.common.enums.MessageType;

public class AddPoiController {

    @FXML private TextField tfName, tfCityId, tfLat, tfLng;
    @FXML private TextArea taDesc;
    @FXML private Label lblStatus;

    // Internal state
    private Long passedCityId;
    private PoiDto editingPoi;

    // ✅ METHOD 1: RECEIVE DATA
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

    // ✅ METHOD 2: SUBMIT
    @FXML
    public void handleSubmit() {
        try {
            String name = tfName.getText();
            String desc = taDesc.getText();

            Long cityId;
            if (tfCityId.getText().isEmpty() && passedCityId != null) {
                cityId = passedCityId;
            } else {
                cityId = Long.parseLong(tfCityId.getText());
            }

            double lat = tfLat.getText().isEmpty() ? 0.0 : Double.parseDouble(tfLat.getText());
            double lng = tfLng.getText().isEmpty() ? 0.0 : Double.parseDouble(tfLng.getText());

            Long idToSend = (editingPoi != null) ? editingPoi.getId() : 0L;

            PoiDto poiToSend = new PoiDto(idToSend, name, desc, lat, lng, 0);
            poiToSend.setCityId(cityId);

            // Send Request
            Message msg = new Message(MessageType.ADD_POI_REQUEST, poiToSend);
            GcmClient.getInstance().sendRequest(msg);

            lblStatus.setText("Request Sent!");

            // Optional: Close window automatically on success
            // handleBack();

        } catch (NumberFormatException e) {
            lblStatus.setText("Invalid ID or Coordinates");
        }
    }

    // ✅ METHOD 3: HANDLE BACK (Fixes your Crash)
    @FXML
    public void handleBack() {
        try {
            // Option 1: Try to get stage from a component we know exists
            Stage stage = null;

            if (lblStatus != null && lblStatus.getScene() != null) {
                stage = (Stage) lblStatus.getScene().getWindow();
            } else if (tfName != null && tfName.getScene() != null) {
                stage = (Stage) tfName.getScene().getWindow();
            }

            // Option 2: Close it
            if (stage != null) {
                stage.close();
            } else {
                System.err.println("❌ Could not find stage to close!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}