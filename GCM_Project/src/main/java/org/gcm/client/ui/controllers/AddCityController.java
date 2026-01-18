package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.gcm.client.net.GcmClient;
import org.gcm.client.session.ClientSession;
import org.gcm.common.Message;
import org.gcm.common.dto.*;
import org.gcm.common.enums.MessageType;
import org.gcm.common.serialization.JavaSerializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Optional;

public class AddCityController {

    // --- City fields (MUST match FXML fx:id) ---
    @FXML private TextField tfName;
    @FXML private TextArea taDesc;
    @FXML private Label lblStatus;
    @FXML private Label lblTitle;
    @FXML private Button btnSubmit;

    // --- Tours table (MUST match FXML fx:id) ---
    @FXML private TableView<TourDto> tvTours;
    @FXML private TableColumn<TourDto, String> colTourName;
    @FXML private TableColumn<TourDto, Number> colTourPrice;
    @FXML private TableColumn<TourDto, String> colTourDesc;

    // --- POIs table (MUST match FXML fx:id) ---
    @FXML private TableView<PoiDto> tvPois;
    @FXML private TableColumn<PoiDto, String> colPoiName;
    @FXML private TableColumn<PoiDto, Number> colPoiLat;
    @FXML private TableColumn<PoiDto, Number> colPoiLng;
    @FXML private TableColumn<PoiDto, String> colPoiDesc;

    private final ObservableList<TourDto> tours = FXCollections.observableArrayList();
    private final ObservableList<PoiDto> pois = FXCollections.observableArrayList();

    private Long cityIdToEdit = null;

    @FXML
    public void initialize() {
        // Tours
        tvTours.setItems(tours);
        colTourName.setCellValueFactory(new PropertyValueFactory<>("tourName"));
        colTourPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colTourDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        // POIs (matches your PoiDto getters)
        tvPois.setItems(pois);
        colPoiName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPoiLat.setCellValueFactory(new PropertyValueFactory<>("lat"));
        colPoiLng.setCellValueFactory(new PropertyValueFactory<>("lng"));
        colPoiDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        lblStatus.setText("");
    }


    // ✅ Editing city (keep your existing behavior)
    public void setCityData(CityDto city) {
        if (city != null) {
            this.cityIdToEdit = city.getCityId();
            tfName.setText(city.getCityName());
            taDesc.setText(city.getDescription());

            if (lblTitle != null) lblTitle.setText("Edit City");
            if (btnSubmit != null) btnSubmit.setText("Save Changes");

            // IMPORTANT: for EDIT mode, we keep tours/pois locked to avoid changing behavior.
            // If you WANT editing tours/pois too, that's a second feature.
        }
    }

    // ----------------------
    // Tours buttons
    // ----------------------
    @FXML
    public void handleAddTour() {
        TourDto t = showTourDialog(null);
        if (t != null) tours.add(t);
    }

    @FXML
    public void handleEditTour() {
        TourDto selected = (tvTours == null) ? null : tvTours.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setText("Select a tour to edit.");
            return;
        }
        TourDto updated = showTourDialog(selected);
        if (updated != null) {
            int idx = tours.indexOf(selected);
            tours.set(idx, updated);
        }
    }

    @FXML
    public void handleRemoveTour() {
        TourDto selected = (tvTours == null) ? null : tvTours.getSelectionModel().getSelectedItem();
        if (selected != null) tours.remove(selected);
    }

    // ----------------------
    // POIs buttons
    // ----------------------
    @FXML
    public void handleAddPoi() {
        PoiDto p = showPoiDialog(null);
        if (p != null) pois.add(p);
    }

    @FXML
    public void handleEditPoi() {
        PoiDto selected = (tvPois == null) ? null : tvPois.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setText("Select a POI to edit.");
            return;
        }
        PoiDto updated = showPoiDialog(selected);
        if (updated != null) {
            int idx = pois.indexOf(selected);
            pois.set(idx, updated);
        }
    }

    @FXML
    public void handleRemovePoi() {
        PoiDto selected = (tvPois == null) ? null : tvPois.getSelectionModel().getSelectedItem();
        if (selected != null) pois.remove(selected);
    }

    // ----------------------
    // Submit
    // ----------------------
    @FXML
    public void handleSubmit() {
        String name = tfName.getText() == null ? "" : tfName.getText().trim();
        String desc = taDesc.getText() == null ? "" : taDesc.getText().trim();

        if (name.isEmpty() || desc.isEmpty()) {
            lblStatus.setText("City name and description are required.");
            return;
        }

        UserDto user = ClientSession.getInstance().getUser();

        // You used: new CityDto(id,name,desc,0,0.0,"$")
        CityDto cityData = new CityDto(cityIdToEdit, name, desc, 0, 0.0, "$");

        String action = (cityIdToEdit == null) ? "CREATE" : "UPDATE";
        Long relatedId = cityIdToEdit;

        // ✅ IMPORTANT: CREATE sends bundle, UPDATE sends city only (safe and consistent)
        String payload;
        if ("CREATE".equals(action)) {
            CityCreationBundleDto bundle = new CityCreationBundleDto(
                    cityData,
                    new ArrayList<>(tours),
                    new ArrayList<>(pois)
            );
            payload = JavaSerializer.toString(bundle);
        } else {
            payload = JavaSerializer.toString(cityData);
        }

        Object[] reqData = { user.getId(), "CITY", relatedId, action, payload };

        new Thread(() -> {
            GcmClient.getInstance().sendRequest(new Message(MessageType.WORKER_UPDATE_REQUEST, reqData));
            Object response = GcmClient.getInstance().waitForResponse(5000);

            Platform.runLater(() -> {
                if (response instanceof Message resMsg) {
                    if (resMsg.getType() == MessageType.WORKER_UPDATE_RESPONSE
                            && Boolean.TRUE.equals(resMsg.getData())) {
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
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ----------------------
    // Dialogs (simple)
    // ----------------------

    private TourDto showTourDialog(TourDto existing) {
        Dialog<TourDto> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Tour" : "Edit Tour");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField tfTourName = new TextField(existing == null ? "" : existing.getTourName());
        TextField tfPrice = new TextField(existing == null ? "" : String.valueOf(existing.getPrice()));
        TextField tfDesc = new TextField(existing == null ? "" : existing.getDescription());

        GridPane gp = new GridPane();
        gp.setHgap(10); gp.setVgap(10);
        gp.addRow(0, new Label("Name:"), tfTourName);
        gp.addRow(1, new Label("Price:"), tfPrice);
        gp.addRow(2, new Label("Description:"), tfDesc);

        dialog.getDialogPane().setContent(gp);

        dialog.setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            String n = tfTourName.getText().trim();
            if (n.isEmpty()) return null;

            double price = 0.0;
            try { price = Double.parseDouble(tfPrice.getText().trim()); } catch (Exception ignored) {}

            TourDto t = new TourDto();
            t.setTourName(n);
            t.setPrice(price);
            t.setDescription(tfDesc.getText());

            return t;
        });

        Optional<TourDto> res = dialog.showAndWait();
        return res.orElse(null);
    }

    private PoiDto showPoiDialog(PoiDto existing) {
        Dialog<PoiDto> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add POI" : "Edit POI");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField tfName = new TextField(existing == null ? "" : existing.getName());
        TextField tfLat  = new TextField(existing == null ? "" : String.valueOf(existing.getLat()));
        TextField tfLng  = new TextField(existing == null ? "" : String.valueOf(existing.getLng()));
        TextField tfDesc = new TextField(existing == null ? "" : existing.getDescription());

        GridPane gp = new GridPane();
        gp.setHgap(10);
        gp.setVgap(10);
        gp.addRow(0, new Label("Name:"), tfName);
        gp.addRow(1, new Label("Lat:"), tfLat);
        gp.addRow(2, new Label("Lng:"), tfLng);
        gp.addRow(3, new Label("Description:"), tfDesc);

        dialog.getDialogPane().setContent(gp);

        dialog.setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            String name = tfName.getText().trim();
            if (name.isEmpty()) return null;

            double lat = parseDouble(tfLat.getText());
            double lng = parseDouble(tfLng.getText());

            Long poiId  = (existing == null) ? null : existing.getId();
            Long cityId = (existing == null) ? null : existing.getCityId();

            return new PoiDto(
                    poiId,              // keep ID on edit, null on create
                    name,
                    tfDesc.getText(),
                    lat,
                    lng,
                    cityId              // keep cityId if editing
            );
        });

        return dialog.showAndWait().orElse(null);
    }


    private double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
    }
}
