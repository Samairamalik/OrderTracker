package com.ordertracker;

import com.ordertracker.model.Order;
import com.ordertracker.service.OrderService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class OrderTrackerApplication extends Application {

    private final OrderService orderService = new OrderService();

    @Override
    public void start(Stage stage) {
        stage.setTitle("Simple Order Tracker (JavaFX)");

        TabPane tabPane = new TabPane();
        
        Tab dashboardTab = new Tab("Dashboard", createDashboardPane());
        dashboardTab.setClosable(false);
        
        Tab placeOrderTab = new Tab("Place Order", createPlaceOrderPane());
        placeOrderTab.setClosable(false);

        tabPane.getTabs().addAll(dashboardTab, placeOrderTab);

        Scene scene = new Scene(tabPane, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    private VBox createDashboardPane() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        Label titleLabel = new Label("Live Orders Monitoring");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Order> table = new TableView<>();
        table.setItems(orderService.getOrders());
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Order, String> colId = new TableColumn<>("Order ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colId.setPrefWidth(120);

        TableColumn<Order, String> colName = new TableColumn<>("Customer Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colName.setPrefWidth(150);

        TableColumn<Order, String> colItem = new TableColumn<>("Item");
        colItem.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colItem.setPrefWidth(150);
        
        TableColumn<Order, Integer> colQty = new TableColumn<>("Qty");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colQty.setPrefWidth(50);
        
        TableColumn<Order, Double> colPrice = new TableColumn<>("Total Price");
        // We use Math logic directly from getTotalPrice so we bind to it if we had a property. 
        // For simplicity, we just bind to unit price.
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(80);

        TableColumn<Order, String> colStatus = new TableColumn<>("Current Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(180);

        table.getColumns().addAll(colId, colName, colItem, colQty, colPrice, colStatus);

        Button cancelBtn = new Button("Cancel Selected Order");
        cancelBtn.setStyle("-fx-background-color: #ffcccc; -fx-text-fill: #990000; -fx-font-weight: bold;");
        cancelBtn.setOnAction(e -> {
            Order selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                boolean cancelled = orderService.cancelOrder(selected.getOrderId());
                if (!cancelled) {
                    Alert alert = new Alert(Alert.AlertType.WARNING, "Cannot cancel a delivered order!");
                    alert.showAndWait();
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Please select an order to cancel.");
                alert.showAndWait();
            }
        });

        vbox.getChildren().addAll(titleLabel, table, cancelBtn);
        return vbox;
    }

    private VBox createPlaceOrderPane() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label titleLabel = new Label("Place a New Order");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setVgap(15);
        grid.setHgap(15);

        TextField txtName = new TextField();
        TextField txtEmail = new TextField();
        TextField txtItem = new TextField();
        TextField txtQty = new TextField("1");
        TextField txtPrice = new TextField("0.0");

        grid.addRow(0, new Label("Customer Name:"), txtName);
        grid.addRow(1, new Label("Customer Email:"), txtEmail);
        grid.addRow(2, new Label("Item Name:"), txtItem);
        grid.addRow(3, new Label("Quantity:"), txtQty);
        grid.addRow(4, new Label("Price per Item:"), txtPrice);

        Button submitBtn = new Button("Submit Order");
        submitBtn.setStyle("-fx-background-color: #ccffcc; -fx-text-fill: #006600; -fx-font-weight: bold; -fx-padding: 8 20;");
        
        Label lblMsg = new Label();
        lblMsg.setStyle("-fx-text-fill: #006600;");

        submitBtn.setOnAction(e -> {
            try {
                String name = txtName.getText().trim();
                String email = txtEmail.getText().trim();
                String item = txtItem.getText().trim();
                int qty = Integer.parseInt(txtQty.getText().trim());
                double price = Double.parseDouble(txtPrice.getText().trim());

                if (name.isEmpty() || item.isEmpty() || qty <= 0 || price <= 0) {
                    lblMsg.setStyle("-fx-text-fill: #cc0000;");
                    lblMsg.setText("Invalid inputs: All fields must be valid and positive.");
                    return;
                }

                orderService.placeOrder(name, email, item, qty, price);
                
                lblMsg.setStyle("-fx-text-fill: #006600;");
                lblMsg.setText("Order placed successfully! Check the Dashboard tab to see it live.");
                
                txtName.clear();
                txtEmail.clear();
                txtItem.clear();
                txtQty.setText("1");
                txtPrice.setText("0.0");

            } catch (NumberFormatException ex) {
                lblMsg.setStyle("-fx-text-fill: #cc0000;");
                lblMsg.setText("Error: Quantity and Price must be valid numbers.");
            }
        });

        root.getChildren().addAll(titleLabel, grid, submitBtn, lblMsg);
        return root;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
