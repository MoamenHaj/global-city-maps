package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.gcm.client.session.ClientSession;
import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.TourDto;
import org.gcm.common.enums.MessageType;
import javafx.scene.control.ComboBox;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static java.time.temporal.ChronoUnit.MONTHS;

public class PaymentController {

    @FXML private Label lblTourInfo;
    @FXML private TextField tfCardNumber;
    @FXML private ComboBox<Integer> cbDay;
    @FXML private ComboBox<String> cbMonth;
    @FXML private ComboBox<Integer> cbYear;    @FXML private TextField tfCvv;
    @FXML private Label lblError;

    private TourDto tour;
    private Runnable onSuccessCallback;
    private LocalDate minDate; // tomorrow
    private static final List<String> MONTHS = List.of(
            "January","February","March","April","May","June",
            "July","August","September","October","November","December"
    );
    public void setPaymentData(TourDto tour, Runnable onSuccess) {
        this.tour = tour;
        this.onSuccessCallback = onSuccess;
        lblTourInfo.setText("Purchasing: " + tour.getTourName() + " ($" + tour.getPrice() + ")");
    }
    @FXML
    public void initialize() {
        if (ClientSession.getInstance().getUser() == null) {
            redirectToLogin();
            return;
        }
        minDate = LocalDate.now().plusDays(1); // ✅ tomorrow always

        // years from tomorrow
        int startYear = minDate.getYear();
        for (int y = startYear; y <= startYear + 12; y++) {
            cbYear.getItems().add(y);
        }

        cbMonth.getItems().addAll(MONTHS);

        cbYear.valueProperty().addListener((obs, o, n) -> refreshDays());
        cbMonth.valueProperty().addListener((obs, o, n) -> refreshDays());

        // preselect tomorrow
        cbYear.setValue(minDate.getYear());
        cbMonth.setValue(MONTHS.get(minDate.getMonthValue() - 1));
        refreshDays();
        cbDay.setValue(minDate.getDayOfMonth());
    }

    private void refreshDays() {
        Integer year = cbYear.getValue();
        String monthName = cbMonth.getValue();

        if (year == null || monthName == null) {
            cbDay.getItems().clear();
            cbDay.setValue(null);
            return;
        }

        int month = MONTHS.indexOf(monthName) + 1;
        YearMonth ym = YearMonth.of(year, month);

        int minDay = 1;
        if (year == minDate.getYear() && month == minDate.getMonthValue()) {
            minDay = minDate.getDayOfMonth(); // ✅ starts from tomorrow day
        }

        int maxDay = ym.lengthOfMonth();

        cbDay.getItems().clear();
        for (int d = minDay; d <= maxDay; d++) {
            cbDay.getItems().add(d);
        }

        Integer current = cbDay.getValue();
        if (current == null || current < minDay || current > maxDay) {
            cbDay.setValue(minDay);
        }
    }

    private LocalDate getSelectedDate() {
        Integer y = cbYear.getValue();
        Integer d = cbDay.getValue();
        String mName = cbMonth.getValue();
        if (y == null || d == null || mName == null) return null;
        int m = MONTHS.indexOf(mName) + 1;
        return LocalDate.of(y, m, d);
    }

    @FXML
    public void handlePay() {
        String card = tfCardNumber.getText();
        String cvv  = tfCvv.getText();

        // ✅ Guest must login first
        if (ClientSession.getInstance().getUser() == null) {
            showError("Please login to pay.");
            redirectToLogin();
            return;
        }

        LocalDate selected = getSelectedDate();

        if (card == null || card.isEmpty() || cvv == null || cvv.isEmpty() || selected == null) {
            showError("All fields are required.");
            return;
        }

        // ✅ enforce tomorrow minimum (extra safety)
        if (selected.isBefore(minDate)) {
            showError("Expiration date must be from tomorrow.");
            return;
        }

        if (card.length() < 13) {
            showError("Invalid Card Number.");
            return;
        }

        lblError.setText("Processing Payment...");
        lblError.setStyle("-fx-text-fill: blue;");
        lblError.setVisible(true);

        new Thread(() -> {
            try {
                System.out.println("DEBUG: Sending PURCHASE_TOUR_REQUEST...");

                Long currentUserId = ClientSession.getInstance().getUser().getId();
                Object[] reqData = { currentUserId, tour.getTourId() };

                GcmClient.getInstance().sendRequest(new Message(MessageType.PURCHASE_TOUR_REQUEST, reqData));

                System.out.println("DEBUG: Waiting for response...");
                Object response = GcmClient.getInstance().waitForResponse(5000);
                System.out.println("DEBUG: Response received: " + response);

                // ✅ server now returns String status
                String status;
                if (response instanceof String) {
                    status = (String) response;
                } else if (response instanceof Boolean) {
                    status = ((Boolean) response) ? "SUCCESS" : "FAILED"; // backward compatibility
                } else if (response instanceof Message) {
                    // If someday your client returns full Message, support it safely
                    Object data = ((Message) response).getData();
                    if (data instanceof String) status = (String) data;
                    else if (data instanceof Boolean) status = ((Boolean) data) ? "SUCCESS" : "FAILED";
                    else status = "FAILED";
                } else {
                    status = "FAILED";
                }

                final String finalStatus = status;

                Platform.runLater(() -> {
                    if ("SUCCESS".equals(finalStatus)) {
                        showSuccessAlert();
                        if (onSuccessCallback != null) onSuccessCallback.run();
                        closeWindow();
                    } else if ("ALREADY_PURCHASED".equals(finalStatus)) {
                        showError("You already purchased this tour/map.");
                    } else {
                        showError("Payment Failed. Try again.");
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> showError("Connection Error: " + e.getMessage()));
            }
        }).start();
    }


    private void showSuccessAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Payment Successful");
        alert.setHeaderText(null);
        alert.setContentText("Thank you! You can now view the tour details.");
        alert.showAndWait();
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setStyle("-fx-text-fill: red;");
        lblError.setVisible(true);
    }

    @FXML
    public void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) lblTourInfo.getScene().getWindow();
        stage.close();
    }
    private void redirectToLogin() {
        try {
            Stage stage = (Stage) lblTourInfo.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(
                    javafx.fxml.FXMLLoader.load(getClass().getResource("/org/gcm/client/LoginView.fxml"))
            ));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}