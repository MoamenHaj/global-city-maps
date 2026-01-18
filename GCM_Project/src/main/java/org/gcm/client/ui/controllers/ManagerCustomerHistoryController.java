package org.gcm.client.ui.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.gcm.client.net.GcmClient;
import org.gcm.common.Message;
import org.gcm.common.dto.CustomerLookupDto;
import org.gcm.common.dto.PurchaseReportDto;
import org.gcm.common.enums.MessageType;

import java.util.List;
import java.util.Optional;

public class ManagerCustomerHistoryController {

    @FXML private TableView<CustomerLookupDto> tblCustomers;
    @FXML private TableColumn<CustomerLookupDto, String> colUsername;
    @FXML private TableColumn<CustomerLookupDto, String> colEmail;
    @FXML private TableColumn<CustomerLookupDto, String> colPhone;

    @FXML private Label lblStatus;

    @FXML private TableView<PurchaseReportDto> tblPurchases;
    @FXML private TableColumn<PurchaseReportDto, String> colTour;
    @FXML private TableColumn<PurchaseReportDto, String> colCity;
    @FXML private TableColumn<PurchaseReportDto, Double> colPrice;
    @FXML private TableColumn<PurchaseReportDto, String> colDate;

    private CustomerLookupDto selectedCustomer;

    @FXML
    public void initialize() {
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        colTour.setCellValueFactory(new PropertyValueFactory<>("tourName"));
        colCity.setCellValueFactory(new PropertyValueFactory<>("cityName"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));

        if (lblStatus != null) lblStatus.setText("");
        tblCustomers.getItems().clear();
        tblPurchases.getItems().clear();
    }


    @FXML
    private void handleSelectCustomer() {
        if (lblStatus != null) lblStatus.setText("");

        new Thread(() -> {
            try {

                GcmClient.getInstance().sendRequest(
                        new Message(MessageType.GET_ALL_CUSTOMERS_REQUEST, null)
                );

                Object resp = GcmClient.getInstance().waitForResponse(5000);

                @SuppressWarnings("unchecked")
                List<CustomerLookupDto> customers = (List<CustomerLookupDto>) resp;

                Platform.runLater(() -> showCustomerPicker(customers));

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (lblStatus != null) lblStatus.setText("Failed to load customers list.");
                });
            }
        }).start();
    }

    private void showCustomerPicker(List<CustomerLookupDto> customers) {
        if (customers == null || customers.isEmpty()) {
            if (lblStatus != null) lblStatus.setText("No customers found.");
            return;
        }

        ChoiceDialog<CustomerLookupDto> dialog =
                new ChoiceDialog<>(customers.get(0), customers);

        dialog.setTitle("Select Customer");
        dialog.setHeaderText("Choose a customer");
        dialog.setContentText("Customer:");


        @SuppressWarnings("unchecked")
        ComboBox<CustomerLookupDto> combo =
                (ComboBox<CustomerLookupDto>) dialog.getDialogPane().lookup(".combo-box");

        if (combo != null) {
            StringConverter<CustomerLookupDto> conv = new StringConverter<CustomerLookupDto>() {
                @Override
                public String toString(CustomerLookupDto c) {
                    if (c == null) return "";
                    return c.getUsername() ;
                }

                @Override
                public CustomerLookupDto fromString(String s) {
                    return null;
                }
            };

            combo.setConverter(conv);

            combo.setCellFactory(listView -> new ListCell<CustomerLookupDto>() {
                @Override
                protected void updateItem(CustomerLookupDto item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : conv.toString(item));
                }
            });

            combo.setButtonCell(new ListCell<CustomerLookupDto>() {
                @Override
                protected void updateItem(CustomerLookupDto item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : conv.toString(item));
                }
            });
        }

        Optional<CustomerLookupDto> result = dialog.showAndWait();
        if (result.isEmpty()) return;

        selectedCustomer = result.get();

        // מציגים רק את הלקוח שנבחר
        tblCustomers.getItems().setAll(selectedCustomer);

        // וכל פעם מחליפים את ההיסטוריה למה שנבחר עכשיו (לקוח 1/2/3...)
        loadPurchasesForSelectedCustomer();
    }

    private void loadPurchasesForSelectedCustomer() {
        if (selectedCustomer == null) return;

        Long customerId = selectedCustomer.getUserId();
        tblPurchases.getItems().clear();

        new Thread(() -> {
            try {
                GcmClient.getInstance().sendRequest(
                        new Message(MessageType.GET_PURCHASE_REPORT, customerId)
                );

                Object resp = GcmClient.getInstance().waitForResponse(5000);

                @SuppressWarnings("unchecked")
                List<PurchaseReportDto> list = (List<PurchaseReportDto>) resp;

                Platform.runLater(() -> {
                    tblPurchases.getItems().setAll(list);
                    if (lblStatus != null) {
                        lblStatus.setText("Showing purchases for " + selectedCustomer.getUsername()
                                + " (" + list.size() + ")");
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (lblStatus != null) lblStatus.setText("Failed to load purchases.");
                });
            }
        }).start();
    }

    @FXML
    private void handleBack() {
        try {

            var url = getClass().getResource("/org/gcm/client/CatalogView.fxml");
            if (url == null) throw new RuntimeException("Catalog FXML not found!");
            Stage stage = (Stage) tblPurchases.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(url)));
        } catch (Exception e) {
            e.printStackTrace();
            if (lblStatus != null) lblStatus.setText("Back failed: " + e.getMessage());
        }
    }
}
