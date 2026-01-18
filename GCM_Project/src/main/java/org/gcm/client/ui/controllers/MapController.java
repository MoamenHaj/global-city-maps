package org.gcm.client.ui.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.gcm.client.session.ClientSession;
import org.gcm.client.net.GcmClient;
import org.gcm.client.ui.view.MapView;
import org.gcm.common.Message;
import org.gcm.common.dto.MapResponseDto;
import org.gcm.common.dto.TourDto;
import org.gcm.common.enums.MessageType;

import java.io.IOException;

public class MapController {

    @FXML private Label lblTitle;
    @FXML private StackPane mapContainer;
    @FXML private javafx.scene.control.Button btnDownload;

    private MapView mapView;
    private TourDto currentTour;

    public void initialize() {

        mapView = new MapView();
        mapContainer.getChildren().add(mapView);
        
        mapView.prefWidthProperty().bind(mapContainer.widthProperty());
        mapView.prefHeightProperty().bind(mapContainer.heightProperty());
    }

    public void setTourData(TourDto tour) {
        this.currentTour = tour;
        lblTitle.setText("Map: " + tour.getTourName());

        logActivity(tour.getCityId(), "VIEW");

        loadMapData();
    }

    //  Download Handler
    @FXML
    public void handleDownload() {
        if (currentTour == null) return;

        // A. Log the "DOWNLOAD" activity
        logActivity(currentTour.getCityId(), "DOWNLOAD");

        // B. Show success message (Simulating the download)
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Download");
        alert.setHeaderText(null);
        alert.setContentText("The map has been saved to your device.");
        alert.showAndWait();
    }
    //  method to send the log Activity
    private void logActivity(Long cityId, String type) {
        try {
            Long currentUserId = ClientSession.getInstance().getUser().getId();
            // Send [UserId, CityId, "VIEW"]
            Object[] data = new Object[]{ currentUserId, cityId, "VIEW" };
            GcmClient.getInstance().sendRequest(new Message(MessageType.LOG_ACTIVITY, data));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadMapData() {
        try {
            Long userId = ClientSession.getCurrentUserId();
            GcmClient.getInstance().sendRequest(
                    new Message(MessageType.GET_MAP_REQUEST, new Object[]{currentTour.getTourId(), userId})
            );

            Object response = GcmClient.getInstance().waitForResponse(5000);
            if (response instanceof MapResponseDto mapData) {
                if (mapData.getPois() != null && !mapData.getPois().isEmpty()) {
                    mapView.setPois(mapData.getPois());
                } else {
                    System.out.println("DEBUG: MapResponseDto returned EMPTY pois list");
                }
            } else {
                System.out.println("DEBUG: Unexpected response type: " + response);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(msg);
        alert.showAndWait();
        handleBack();
    }

    @FXML
    public void handleBack() {
        try {
            Stage stage = (Stage) lblTitle.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/org/gcm/client/CatalogView.fxml"))));
        } catch (IOException e) { e.printStackTrace(); }
    }
}