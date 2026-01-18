package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.PeriodicalReportDto;
import org.gcm.common.enums.MessageType;

import java.time.LocalDate;
import java.util.List;

public class ReportsController {

    public static ReportsController instance; // Needed for GcmClient to find us

    @FXML private ComboBox<CityDto> comboCity;
    @FXML private DatePicker dpStart;
    @FXML private DatePicker dpEnd;

    @FXML private Label lblTotalPurchases;
    @FXML private Label lblSubscribers;
    @FXML private Label lblViews;

    @FXML private PieChart pieChart;
    @FXML private BarChart<String, Number> barChart;


    @FXML
    public void initialize() {
        instance = this;

        // 1. Default Dates (Last 30 Days)
        dpEnd.setValue(LocalDate.now());
        dpStart.setValue(LocalDate.now().minusDays(30));

        // 2. Configure the Dropdown to handle "All Cities"
        comboCity.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(CityDto city) {
                // IF city is null, show "All Cities"
                // IF city exists, show its name
                return (city == null) ? "All Cities" : city.getCityName();
            }

            @Override
            public CityDto fromString(String string) { return null; }
        });

        // 3. Request the list of cities from the Server
        GcmClient.getInstance().sendRequest(new Message(MessageType.GET_CATALOG_REQUEST, null));
    }

    @FXML
    public void handleGenerateReport() {
        System.out.println(" Sending request...");
        LocalDate start = dpStart.getValue();
        LocalDate end = dpEnd.getValue();
        CityDto selectedCity = comboCity.getValue();

        if (start == null || end == null || start.isAfter(end)) {
            showAlert("Error", "Please select a valid date range.");
            return;
        }

        Long cityId = (selectedCity == null) ? null : selectedCity.getCityId();

        // Send Request: Object[]{ cityId, startDate, endDate }
        Object[] params = new Object[]{ cityId, start, end };
        GcmClient.getInstance().sendRequest(new Message(MessageType.GET_PERIODICAL_REPORT, params));
    }

    // --- Handling Responses from Server ---
    public void onServerMessage(Message msg) {
        Platform.runLater(() -> {
            switch (msg.getType()) {
                case GET_CATALOG_RESPONSE:
                    List<CityDto> cities = (List<CityDto>) msg.getData();

                    // Clear any old items
                    comboCity.getItems().clear();

                    // A. Add "All Cities" (null) as the first option
                    comboCity.getItems().add(null);

                    // B. Add the real cities
                    comboCity.getItems().addAll(cities);

                    // C. Select "All Cities" by default
                    comboCity.getSelectionModel().selectFirst();
                    break;

                case GET_PERIODICAL_REPORT_RESPONSE:
                    PeriodicalReportDto report = (PeriodicalReportDto) msg.getData();
                    updateDashboard(report);
                    break;
            }
        });
    }

    private void updateDashboard(PeriodicalReportDto report) {
        // 1. Update Summary Numbers
        lblTotalPurchases.setText(String.valueOf(report.getOneTimePurchases()));
        lblSubscribers.setText(String.valueOf(report.getNewSubscribers()));
        lblViews.setText(String.valueOf(report.getMapViews() + report.getMapDownloads()));

        // 2. Update Pie Chart (Purchases vs Subscriptions)
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                new PieChart.Data("One-Time Purchases", report.getOneTimePurchases()),
                new PieChart.Data("New Subscribers", report.getNewSubscribers()),
                new PieChart.Data("Renewals", report.getRenewedSubs())
        );
        pieChart.setData(pieData);

        // 3. Update Bar Chart (Activity)
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("User Actions");
        series.getData().add(new XYChart.Data<>("Maps Owned", report.getTotalMaps()));
        series.getData().add(new XYChart.Data<>("Views", report.getMapViews()));
        series.getData().add(new XYChart.Data<>("Downloads", report.getMapDownloads()));

        barChart.getData().clear();
        barChart.getData().add(series);
    }

    @FXML
    public void handleBack() {
        try {
            // Adjust this to whatever your Manager's main menu is
            org.gcm.client.App.ClientMain.setRoot("CatalogView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}