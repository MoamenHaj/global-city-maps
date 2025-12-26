package org.gcm.client;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.gcm.common.Message;
import org.gcm.common.dto.PoiDto;
import org.gcm.common.dto.TourDto; // ✅ Use TourDto (Matches Server)
import org.gcm.common.enums.MessageType;
import org.gcm.client.ClientSession;
import org.gcm.client.GcmClient;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AddTourController {

    @FXML private TextField tfCityId, tfName, tfPrice;
    @FXML private TextArea taDesc;
    @FXML private Label lblStatus;

    // ✅ NEW: The UI element to show/select POIs
    @FXML private ListView<PoiDto> lvPois;

    @FXML
    public void initialize() {
        // ✅ Enable multiple selection (Hold Ctrl/Cmd to select multiple)
        lvPois.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Listener: When User types City ID, load that City's POIs automatically
        tfCityId.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) { // When focus lost
                loadPoisForCity();
            }
        });
    }

    private void loadPoisForCity() {
        try {
            Long cityId = Long.parseLong(tfCityId.getText());

            // Ask Server for POIs in this city
            GcmClient.getInstance().sendRequest(new Message(MessageType.GET_CITY_POIS, cityId));

            // Wait for response (Simplified for example; usually handled in ClientMain response handler)
            // ideally, your GcmClient handles the callback to populate 'lvPois'
            System.out.println("Requesting POIs for city: " + cityId);

        } catch (NumberFormatException e) {
            // Ignore invalid input
        }
    }

    // Call this method when Server sends back the GET_CITY_POIS_RESPONSE
    public void setPoisList(List<PoiDto> pois) {
        ObservableList<PoiDto> observablePois = FXCollections.observableArrayList(pois);
        lvPois.setItems(observablePois);
    }

    @FXML
    public void handleSubmit() {
        try {
            // 1. Get Data from UI
            Long cityId = Long.parseLong(tfCityId.getText());
            String name = tfName.getText();
            String desc = taDesc.getText();
            // Handle empty price safely
            double price = tfPrice.getText().isEmpty() ? 0.0 : Double.parseDouble(tfPrice.getText());

            // 2. ✅ Get Selected POIs from the ListView
            ObservableList<PoiDto> selectedItems = lvPois.getSelectionModel().getSelectedItems();

            List<Long> poiIds = new ArrayList<>();
            for (PoiDto p : selectedItems) {
                poiIds.add(p.getId()); // Collect the IDs
            }

            // Debugging: Prove we have IDs
            System.out.println("Selected POI IDs: " + poiIds);

            // 3. ✅ Create TourDto (Use DTO, not Payload, to match your Server Fix)
            TourDto tourDto = new TourDto(0L, cityId, name, desc, price, "2h");
            tourDto.setPoiIds(poiIds); // <--- CRITICAL: Attach the IDs!

            // 4. ✅ Send ADD_TOUR_REQUEST (Immediate Add)
            // Do NOT use WORKER_UPDATE_REQUEST unless you want Manager Approval workflow
            Message msg = new Message(MessageType.ADD_TOUR_REQUEST, tourDto);

            new Thread(() -> {
                try {
                    GcmClient.getInstance().sendRequest(msg);
                    javafx.application.Platform.runLater(() -> lblStatus.setText("Tour Created!"));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (NumberFormatException e) {
            lblStatus.setText("Invalid City ID or Price");
        }
    }
}