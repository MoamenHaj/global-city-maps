package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.gcm.client.net.GcmClient;
import org.gcm.client.session.ClientSession;
import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.SearchResultDto;
import org.gcm.common.dto.UserDto;
import org.gcm.common.enums.MessageType;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CatalogController {

    @FXML private Button btnReports; // For Content/Company Managers

    @FXML private TilePane gridCities;
    @FXML private Label lblWelcome;
    @FXML private Label lblRole;

    // --- Menu Buttons ---
    @FXML private Button btnContentDashboard; // For content management
    @FXML private Button btnMessageBox;       // For manager approvals
    @FXML private Button btnNotifications;

    // --- NEW BUTTONS (You must add fx:id to your FXML!) ---
    @FXML private Button btnSupport;          // For Customers to ASK
    @FXML private Button btnServiceRequests;  // For Workers to ANSWER

    @FXML private Button btnLogin;
    @FXML private Button btnRegister;
    @FXML private Button btnLogout;
    @FXML private Button btnCustomerHistory;
    @FXML private Button btnMyCard;
    public static CatalogController instance;
    private volatile List<CityDto> lastCities = new ArrayList<>();

    public void initialize() {
        instance = this;

        UserDto currentUser = ClientSession.getInstance().getUser();
        boolean loggedIn = (currentUser != null);

        // ---------------------------
        // SAFETY RESET (hide all first)
        // ---------------------------
        setButtonVisible(btnContentDashboard, false);
        setButtonVisible(btnMessageBox, false);
        setButtonVisible(btnSupport, false);
        setButtonVisible(btnServiceRequests, false);
        setButtonVisible(btnReports, false);

        setButtonVisible(btnCustomerHistory, false);
        setButtonVisible(btnMyCard, false);

        if (lblRole != null) {
            lblRole.setVisible(false);
            lblRole.setManaged(false);
        }

        // ---------------------------
        // AUTH BUTTONS
        // ---------------------------
        setButtonVisible(btnLogin, !loggedIn);
        setButtonVisible(btnRegister, !loggedIn);
        setButtonVisible(btnLogout, loggedIn);

        // ---------------------------
        // LOGIC
        // ---------------------------
        if (loggedIn) {

            lblWelcome.setText(currentUser.getUsername());

            String role = currentUser.getRole();

            if (lblRole != null) {
                lblRole.setText(role);
                lblRole.setVisible(true);
                lblRole.setManaged(true);
            }

            boolean isManager  = "ADMIN".equalsIgnoreCase(role) || "MANAGER".equalsIgnoreCase(role);
            boolean isWorker   = "CONTENT_WORKER".equalsIgnoreCase(role) || "CONTENT_MANAGER".equalsIgnoreCase(role);
            boolean isCustomer = "CUSTOMER".equalsIgnoreCase(role);

            // ---------------------------
            // ROLE PERMISSIONS
            // ---------------------------

            // Content Dashboard → Manager + Worker
            if (isManager || isWorker) {
                setButtonVisible(btnContentDashboard, true);
            }

            // Message Box → Manager only
            if (isManager) {
                setButtonVisible(btnCustomerHistory, true);
                setButtonVisible(btnMessageBox, true);
            }

            // Support system
            if (isCustomer) {
                setButtonVisible(btnSupport, true);
            } else if (isManager || isWorker) {
                setButtonVisible(btnServiceRequests, true);
            }

            // Reports → Manager + Admin + Content Manager
            if ("CONTENT_MANAGER".equalsIgnoreCase(role)
                    || "MANAGER".equalsIgnoreCase(role)
                    || "ADMIN".equalsIgnoreCase(role)) {
                setButtonVisible(btnReports, true);
            }

            // ---------------------------
            // CUSTOMER ONLY UI
            // ---------------------------
            if (isCustomer) {
                setButtonVisible(btnMyCard, true);
            }

        } else {

            // ---------------------------
            // GUEST MODE
            // ---------------------------
            lblWelcome.setText("Guest");

            if (lblRole != null) {
                lblRole.setText("");
                lblRole.setVisible(false);
                lblRole.setManaged(false);
            }
        }

        requestCatalogAndCounts();
    }

    // Helper to safely hide/show buttons
    private void setButtonVisible(Button btn, boolean visible) {
        if (btn != null) {
            btn.setVisible(visible);
            btn.setManaged(visible);
        }
    }

    // --- ACTIONS ---

    // 1. For Customers: Open the "Ask Question" form
    @FXML
    public void handleOpenSupport() {
        try {
            org.gcm.client.App.ClientMain.setRoot("SupportView");
        } catch (IOException e) { e.printStackTrace(); }
    }

    // 2. For Workers: Open the "Answer Requests" table
    @FXML
    public void handleOpenServiceRequests() {
        try {
            // This loads the FXML file ServiceWorkerView.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/ServiceWorkerView.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) { e.printStackTrace(); }
    }

    // for feature10 i didnt change : ( handleLogout, openLogin,openRegister,handleRefresh
    // ,openContentDashboard , handleOpenNotifications , openMessageBox ,)

    private void requestCatalogAndCounts() {
        GcmClient.getInstance().sendRequest(new Message(MessageType.GET_CATALOG_REQUEST, null));
        GcmClient.getInstance().sendRequest(new Message(MessageType.GET_TOURS_COUNT_PER_CITY, null));
    }

    public void onServerMessage(Message msg) {
        if (msg == null) return;
        switch (msg.getType()) {
            case GET_CATALOG_RESPONSE:
                List<CityDto> cities = (List<CityDto>) msg.getData();
                if (cities == null) cities = new ArrayList<>();
                lastCities = cities;
                List<CityDto> finalCities = cities;
                Platform.runLater(() -> displayCities(finalCities));
                break;
            case GET_TOURS_COUNT_PER_CITY_RESPONSE:
                Platform.runLater(() -> displayCities(lastCities));
                break;
        }
    }

    private void displayCities(List<CityDto> cities) {
        if (gridCities == null) return;
        gridCities.getChildren().clear();
        if (cities == null) return;
        Map<Long, Integer> counts = GcmClient.getInstance().getToursCountPerCity();

        for (CityDto city : cities) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/CityCard.fxml"));
                VBox card = loader.load();
                int count = (counts == null) ? 0 : counts.getOrDefault(city.getCityId(), 0);
                Label name = (Label) card.lookup("#lblCityName");
                Label desc = (Label) card.lookup("#lblCityDesc");
                Button viewTours = (Button) card.lookup("#btnViewTours");
                if (name != null) name.setText(city.getCityName() + " (" + count + " tours)");
                if (desc != null) desc.setText(city.getDescription() == null ? "" : city.getDescription());
                if (viewTours != null) viewTours.setOnAction(e -> handleViewCity(city));
                gridCities.getChildren().add(card);
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private void handleViewCity(CityDto city) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/CityToursView.fxml"));
            javafx.scene.Parent root = loader.load();
            CityToursController controller = loader.getController();
            controller.setCityData(city);
            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    public void handleLogout() {
        try {
            ClientSession.getInstance().logout();
            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(
                    FXMLLoader.load(getClass().getResource("/org/gcm/client/CatalogView.fxml"))
            ));
        } catch (IOException e) { e.printStackTrace(); }
    }


    @FXML
    public void openLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/LoginView.fxml"));
            javafx.scene.Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            loginStage.setTitle("Login");
            loginStage.setScene(new Scene(root));
            loginStage.showAndWait();

            // ✅ after login window closes, reload catalog UI (refresh buttons + welcome)
            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/org/gcm/client/CatalogView.fxml"))));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void openRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/RegisterView.fxml"));
            javafx.scene.Parent root = loader.load();

            Stage stage = new Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Register");
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void loadRealCatalogData() {
        new Thread(() -> {
            try {
                GcmClient.getInstance().sendRequest(new Message(MessageType.GET_CATALOG_REQUEST, null));
                Object response = GcmClient.getInstance().waitForResponse(5000);

                if (response instanceof Message) {
                    Message msg = (Message) response;
                    if (msg.getType() == MessageType.GET_CATALOG_RESPONSE) {
                        List<CityDto> cities = (List<CityDto>) msg.getData();
                        Platform.runLater(() -> displayCities(cities));
                    }
                }
                else if (response instanceof List) {
                    List<CityDto> cities = (List<CityDto>) response;
                    Platform.runLater(() -> displayCities(cities));
                }
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
    // This receives the list from GcmClient and updates the screen
    public void updateCatalog(java.util.List<org.gcm.common.dto.CityDto> cities) {
        javafx.application.Platform.runLater(() -> {
            if (cities != null) {
                // Save to local variable
                this.lastCities = cities;
                // Call the method that draws the cards (you already have this method)
                displayCities(cities);
            }
        });
    }
    @FXML
    private void handleRefresh() {
        new Thread(() -> {
            try {
                // 1) Ask server for counts (updates GcmClient map)
                GcmClient.getInstance().sendRequest(
                        new Message(MessageType.GET_TOURS_COUNT_PER_CITY, null)
                );
                GcmClient.getInstance().waitForResponse(5000);

                // 2) Ask server for catalog cities again (whatever your message type is)
                GcmClient.getInstance().sendRequest(
                        new Message(MessageType.GET_CATALOG_REQUEST, null)
                );
                Object resp = GcmClient.getInstance().waitForResponse(5000);

                // 3) Cast response to your cities list type
                @SuppressWarnings("unchecked")
                List<CityDto> cities = (List<CityDto>) resp;

                // 4) Redraw UI
                javafx.application.Platform.runLater(() -> displayCities(cities));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    @FXML
    public void openCustomerHistory() {
        try {
            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(
                    FXMLLoader.load(getClass().getResource("/org/gcm/client/ManagerCustomerHistoryView.fxml"))
            ));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void openMyCard() {
        try {
            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(
                    FXMLLoader.load(getClass().getResource("/org/gcm/client/CustomerCardView.fxml"))
            ));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void openContentDashboard() {
        try {
            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/org/gcm/client/ContentDashboard.fxml"))));
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    private void handleOpenNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/NotificationsView.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 700); // FORCE SIZE

            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void openMessageBox() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/ManagerRequestsView.fxml"));
            javafx.scene.Parent root = loader.load();

            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Manager Requests");

        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    public void handleOpenReports() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/ReportsView.fxml"));
            javafx.scene.Parent root = loader.load();
            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Periodical Reports");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private int searchSeq = 0;

    private void handleLiveSearch(String q) {
        final int seq = ++searchSeq;
        final String needle = (q == null) ? "" : q.trim();

        if (needle.isEmpty()) {
            loadRealCatalogData();
            return;
        }

        new Thread(() -> {
            try {
                GcmClient.getInstance().sendRequest(
                        new Message(MessageType.SEARCH_CATALOG_REQUEST, needle)
                );

                Object resp = GcmClient.getInstance().waitForResponse(5000);
                if (seq != searchSeq) return;

                List<SearchResultDto> results = extractSearchResults(resp);
                if (results == null) results = java.util.Collections.emptyList();

                final List<SearchResultDto> finalResults = results;
                Platform.runLater(() -> {
                    if (seq != searchSeq) return;
                    displaySearchResults(finalResults);
                });

            } catch (Exception e) {

                Platform.runLater(() -> {
                    if (seq != searchSeq) return;
                    gridCities.getChildren().clear();
                });
            }
        }).start();
    }

    @SuppressWarnings("unchecked")
    private List<SearchResultDto> extractSearchResults(Object resp) {
        if (resp == null) return null;

        Object payload = resp;
        if (resp instanceof Message msg) {
            if (msg.getType() != MessageType.SEARCH_CATALOG_RESPONSE) return null;
            payload = msg.getData();
        }

        if (!(payload instanceof List<?> raw)) return null;
        if (raw.isEmpty()) return java.util.Collections.emptyList();

        Object first = raw.get(0);
        if (!(first instanceof SearchResultDto)) return null;

        return (List<SearchResultDto>) raw;
    }
    private void displaySearchResults(List<SearchResultDto> results) {
        gridCities.getChildren().clear();

        if (results == null || results.isEmpty()) {
            Label empty = new Label("No results");
            empty.setStyle("-fx-text-fill: #333; -fx-font-size: 14px;");
            gridCities.getChildren().add(empty);
            return;
        }

        for (SearchResultDto r : results) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/SearchResultCard.fxml"));
                VBox card = loader.load();

                SearchResultCardController c = loader.getController();
                c.setData(r);

                card.setOnMouseClicked(e -> {
                    Long tourFilter = r.isCity() ? null : r.getTourId();
                    openCityById(r.getCityId(), r.getCityName(), r.getCityDesc(), tourFilter);
                });

                gridCities.getChildren().add(card);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    private void openCityById(Long cityId, String cityName, String cityDesc, Long tourIdFilter) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gcm/client/CityToursView.fxml"));
            javafx.scene.Parent root = loader.load();

            CityToursController controller = loader.getController();
            controller.setCityFromSearch(cityId, cityName, cityDesc, tourIdFilter);

            Stage stage = (Stage) gridCities.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}