package org.gcm.client;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.ModificationRequestDto;
import org.gcm.common.enums.MessageType;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ContentDashboardController {

    @FXML private TableView<CityDto> tableCities;
    @FXML private TableColumn<CityDto, String> colName;
    @FXML private TableColumn<CityDto, String> colVersion; // Keeping placeholders for layout
    @FXML private TableColumn<CityDto, String> colStatus;
    @FXML private TableColumn<CityDto, Void> colAction;
    @FXML private Button btnStats;
    
    // ✅ NEW: Pending Banner Controls
    @FXML private HBox boxPending;
    @FXML private Label lblPendingCount;

    @FXML
    public void initialize() {
        // 1. Setup Columns
        colName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCityName()));
        colVersion.setCellValueFactory(cell -> new SimpleStringProperty("v1.0"));
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty("Active"));

        // 2. Setup Actions (Manage + Delete)
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnManage = new Button("Manage");
            private final Button btnDelete = new Button("Delete");
            private final HBox pane = new HBox(10, btnManage, btnDelete);

            {
                // Manage Button Style
                btnManage.setStyle("-fx-background-color: #2962ff; -fx-text-fill: white; -fx-cursor: hand;");
                btnManage.setOnAction(event -> handleManageCity(getTableView().getItems().get(getIndex())));

                // ✅ RESTORED: Delete Button Logic
                btnDelete.setStyle("-fx-background-color: #ef5350; -fx-text-fill: white; -fx-cursor: hand;");
                btnDelete.setOnAction(event -> handleDeleteCity(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        // 3. Role-based UI
        String userRole = ClientSession.getInstance().getUser().getRole();
        if ("ADMIN".equalsIgnoreCase(userRole) || "Manager".equalsIgnoreCase(userRole)) {
            btnStats.setVisible(true);
            btnStats.setManaged(true);
            // ✅ Programmatic Action Setting to avoid FXML binding issues
            btnStats.setOnAction(e -> handleStats());
            
            // ✅ Fetch Pending Count first, then load cities (Sequential to avoid Socket error)
            fetchPendingCountAndCities();
        } else {
            btnStats.setVisible(false);
            btnStats.setManaged(false);
            // Hide pending box for non-managers
            boxPending.setVisible(false);
            boxPending.setManaged(false);
            
            // Just load cities
            loadCitiesFromServer();
        }
    }
    
    private void fetchPendingCountAndCities() {
        new Thread(() -> {
            try {
                // 1. Fetch Pending Requests
                GcmClient.getInstance().sendRequest(new Message(MessageType.GET_PENDING_REQUESTS, null));
                Object response = GcmClient.getInstance().waitForResponse();
                
                List<ModificationRequestDto> requests = null;
                if (response instanceof Message && ((Message)response).getType() == MessageType.GET_PENDING_REQUESTS_RESPONSE) {
                    requests = (List<ModificationRequestDto>) ((Message)response).getData();
                } else if (response instanceof List) {
                    requests = (List<ModificationRequestDto>) response;
                }
                
                if (requests != null) {
                    final int count = requests.size();
                    Platform.runLater(() -> {
                        if (count > 0) {
                            lblPendingCount.setText("There are " + count + " items waiting for approval.");
                            boxPending.setVisible(true);
                            boxPending.setManaged(true);
                        } else {
                            boxPending.setVisible(false);
                            boxPending.setManaged(false);
                        }
                    });
                }
                
                // 2. Fetch Cities (Chained in same thread)
                loadCitiesInternal();
                
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }

    // ✅ RESTORED: Add City Logic
    @FXML
    public void handleAddCity() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add City");
        dialog.setHeaderText("Create New City");
        dialog.setContentText("Enter City Name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (name.trim().isEmpty()) return;
            new Thread(() -> {
                try {
                    // Send Request
                    GcmClient.getInstance().sendRequest(new Message(MessageType.ADD_CITY_REQUEST, name));
                    // Refresh List
                    Thread.sleep(500); // Give server a moment
                    loadCitiesFromServer();
                } catch (Exception e) { e.printStackTrace(); }
            }).start();
        });
    }

    // ✅ RESTORED: Delete City Logic
    private void handleDeleteCity(CityDto city) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + city.getCityName() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                new Thread(() -> {
                    try {
                        // Send Delete Request (Make sure Server handles DELETE_CITY_REQUEST!)
                        GcmClient.getInstance().sendRequest(new Message(MessageType.DELETE_CITY_REQUEST, city.getCityId()));
                        Thread.sleep(500);
                        loadCitiesFromServer();
                    } catch (Exception e) { e.printStackTrace(); }
                }).start();
            }
        });
    }

    private void loadCitiesFromServer() {
        new Thread(this::loadCitiesInternal).start();
    }
    
    // Helper to run inside a thread
    private void loadCitiesInternal() {
        try {
            GcmClient.getInstance().sendRequest(new Message(MessageType.GET_CATALOG_REQUEST, null));

            // ✅ FIX: Capture as Object first
            Object response = GcmClient.getInstance().waitForResponse();

            // ✅ FIX: Check if it's the List directly (Automatic Unpacking)
            if (response instanceof java.util.List) {
                List<CityDto> cities = (List<CityDto>) response;
                Platform.runLater(() -> tableCities.setItems(FXCollections.observableArrayList(cities)));
            }
            // Fallback: If it IS a Message object
            else if (response instanceof Message) {
                Message msg = (Message) response;
                if (msg.getData() instanceof List) {
                    List<CityDto> cities = (List<CityDto>) msg.getData();
                    Platform.runLater(() -> tableCities.setItems(FXCollections.observableArrayList(cities)));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleManageCity(CityDto city) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/CityEditView.fxml"));
            Scene scene = new Scene(loader.load());
            CityEditController controller = loader.getController();
            controller.setCityData(city);
            Stage stage = (Stage) tableCities.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML public void handleBack() {
        try {
            Stage stage = (Stage) tableCities.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/org/gcm/client/CatalogView.fxml"))));
        } catch (IOException e) { e.printStackTrace(); }
    }
    
    public void handleStats() {
        try {
            Stage stage = (Stage) tableCities.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/org/gcm/client/ManagerStatsView.fxml"))));
        } catch (IOException e) { e.printStackTrace(); }
    }
}