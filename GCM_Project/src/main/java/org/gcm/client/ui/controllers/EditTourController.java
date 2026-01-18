package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.gcm.client.session.ClientSession;
import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.PoiDto;
import org.gcm.common.dto.TourDto;
import org.gcm.common.enums.MessageType;
import org.gcm.common.serialization.JavaSerializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EditTourController {

    @FXML private TextField tfName, tfPrice, tfDuration;
    @FXML private TextArea taDescription;

    @FXML private ComboBox<PoiDto> cmbPois;
    @FXML private ListView<PoiDto> lvRoute;

    private ObservableList<PoiDto> routeList = FXCollections.observableArrayList();

    private TourDto currentTour;
    private Long currentCityId;

    @FXML
    public void initialize() {
        GcmClient.editTourController = this;
        // 1. Bind UI List
        lvRoute.setItems(routeList);

        // 2. Auto-Numbering for the Route List
        lvRoute.setCellFactory(param -> new ListCell<PoiDto>() {
            @Override
            protected void updateItem(PoiDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText((getIndex() + 1) + ". " + item.getName());
                }
            }
        });

        // 3. FIXED: Custom rendering for ComboBox POIs (Displays Name instead of Object address)
        cmbPois.setCellFactory(lv -> new ListCell<PoiDto>() {
            @Override
            protected void updateItem(PoiDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        // This ensures the selected item also shows the name correctly
        cmbPois.setButtonCell(new ListCell<PoiDto>() {
            @Override
            protected void updateItem(PoiDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
    }

    public void setTourData(CityDto city, TourDto tour) {
        this.currentCityId = city.getCityId();
        this.currentTour = tour;

        // Request POIs from server
        Message msg = new Message(MessageType.GET_CITY_POIS, currentCityId);
        GcmClient.getInstance().sendRequest(msg);

        if (tour != null) {
            tfName.setText(tour.getTourName());
            taDescription.setText(tour.getDescription());
            tfPrice.setText(String.valueOf(tour.getPrice()));
            tfDuration.setText(tour.getDuration());
        }
    }

    // FIXED: Uses Platform.runLater for thread-safe UI updates from the server
    public void setPoisList(List<PoiDto> pois) {
        Platform.runLater(() -> {
            if (pois != null) {
                cmbPois.setItems(FXCollections.observableArrayList(pois));
            }
        });
    }

    // --- BUTTON ACTIONS ---

    @FXML
    public void handleAddPoi() {
        PoiDto selected = cmbPois.getValue();
        if (selected == null) return;

        if (routeList.stream().anyMatch(p -> p.getId().equals(selected.getId()))) {
            showAlert("Duplicate", "This POI is already in the route.");
            return;
        }
        routeList.add(selected);
    }

    @FXML
    public void handleRemovePoi() {
        PoiDto selected = lvRoute.getSelectionModel().getSelectedItem();
        if (selected != null) routeList.remove(selected);
    }

    @FXML
    public void handleSave() {
        try {
            TourDto tourToSend = getTourDto();

            boolean isEdit = (currentTour != null && currentTour.getTourId() != null && currentTour.getTourId() > 0);

            String action = isEdit ? "UPDATE" : "CREATE";
            Long relatedId = isEdit ? currentTour.getTourId() : null;

            Object[] reqData = new Object[] {
                    ClientSession.getInstance().getUser().getId(),
                    "TOUR",
                    relatedId,                  // ✅ null for CREATE, real id for UPDATE
                    action,                     // ✅ CREATE or UPDATE
                    JavaSerializer.toString(tourToSend)
            };

            GcmClient.getInstance().sendRequest(new Message(MessageType.WORKER_UPDATE_REQUEST, reqData));
            handleCancel();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private TourDto getTourDto() {
        List<Long> orderedPoiIds = new ArrayList<>();
        for (PoiDto p : routeList) {
            orderedPoiIds.add(p.getId()); //
        }

        TourDto tourToSend = new TourDto(
                (currentTour != null ? currentTour.getTourId() : 0L),
                currentCityId,
                tfName.getText(),
                taDescription.getText(),
                Double.parseDouble(tfPrice.getText()),
                tfDuration.getText()
        );

        // ✅ CRITICAL FIX: Add the IDs to the DTO so the server receives them
        tourToSend.setPoiIds(orderedPoiIds);
        return tourToSend;
    }

    @FXML
    public void handleMoveUp() {
        int index = lvRoute.getSelectionModel().getSelectedIndex();
        if (index > 0) {
            PoiDto item = routeList.remove(index);
            routeList.add(index - 1, item);
            lvRoute.getSelectionModel().select(index - 1);
        }
    }

    @FXML
    public void handleMoveDown() {
        int index = lvRoute.getSelectionModel().getSelectedIndex();
        if (index >= 0 && index < routeList.size() - 1) {
            PoiDto item = routeList.remove(index);
            routeList.add(index + 1, item);
            lvRoute.getSelectionModel().select(index + 1);
        }
    }
    @FXML
    public void handleCancel() {
        try {
            Stage stage = (Stage) tfName.getScene().getWindow();
            // Ensure this path matches your project structure exactly
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/ContentDashboard.fxml"));
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Could not return to Content Management.");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }


}