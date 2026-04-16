package com.ordertracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.ordertracker.model.Order;
import com.ordertracker.model.OrderStatus;
import com.ordertracker.model.Pair;
import com.ordertracker.service.OrderService;

import javafx.application.Application;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class OrderTrackerApplication extends Application {

    private final OrderService orderService = new OrderService();
    private final Label totalOrdersLabel = new Label("0");
    private final Label revenueLabel = new Label("$0.00");
    private final Label averageLabel = new Label("$0.00");
    private final Label workerStateLabel = new Label("N/A");
    private final Label persistenceMsgLabel = new Label();

    private TableView<Order> orderTable;
    private FilteredList<Order> filteredOrders;
    private OrderStatus activeFilterStatus;

    private final Path dataDir = Path.of("data");
    private final Path csvFile = dataDir.resolve("orders.csv");
    private final Path binaryFile = dataDir.resolve("orders.bin");

    @Override
    public void start(Stage stage) {
        stage.setTitle("OrderFlow Studio - OOSD Showcase");

        orderService.startAuditConsumer();
        ensureDataDir();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        Label headerTitle = new Label("OrderFlow Studio");
        headerTitle.getStyleClass().add("header-title");
        Label headerSubtitle = new Label("Threads, Collections, Generics, I/O, and JavaFX in one mini system");
        headerSubtitle.getStyleClass().add("header-subtitle");
        VBox topHeader = new VBox(4, headerTitle, headerSubtitle);
        topHeader.setPadding(new Insets(14, 20, 10, 20));

        TabPane tabPane = new TabPane();
        tabPane.getStyleClass().add("main-tabs");
        
        Tab dashboardTab = new Tab("Operations", createDashboardPane());
        dashboardTab.setClosable(false);
        
        Tab placeOrderTab = new Tab("New Order", createPlaceOrderPane());
        placeOrderTab.setClosable(false);

        Tab analyticsTab = new Tab("Data Manager", createAnalyticsPane());
        analyticsTab.setClosable(false);

        tabPane.getTabs().addAll(dashboardTab, placeOrderTab, analyticsTab);

        root.setTop(topHeader);
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1080, 720);
        scene.getStylesheets().add(getClass().getResource("/theme.css").toExternalForm());
        stage.setMinWidth(940);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();

        refreshKpis();
    }

    private VBox createDashboardPane() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(20));

        HBox kpiBar = new HBox(12,
                metricCard("Orders", totalOrdersLabel),
                metricCard("Revenue", revenueLabel),
                metricCard("Avg Value", averageLabel),
                metricCard("Worker State", workerStateLabel)
        );

        orderTable = new TableView<>();
        filteredOrders = new FilteredList<>(orderService.getOrders(), order -> true);
        orderTable.setItems(filteredOrders);
        orderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(orderTable, Priority.ALWAYS);

        TableColumn<Order, String> colId = new TableColumn<>("Order ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colId.setMinWidth(130);

        TableColumn<Order, String> colName = new TableColumn<>("Customer Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colName.setMinWidth(140);

        TableColumn<Order, String> colItem = new TableColumn<>("Item");
        colItem.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colItem.setMinWidth(120);

        TableColumn<Order, Integer> colQty = new TableColumn<>("Qty");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colQty.setMinWidth(70);

        TableColumn<Order, String> colPrice = new TableColumn<>("Total");
        colPrice.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("$%.2f", cell.getValue().getTotalPrice())));
        colPrice.setMinWidth(90);

        TableColumn<Order, String> colTime = new TableColumn<>("Placed At");
        colTime.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        colTime.setMinWidth(160);

        TableColumn<Order, String> colStatus = new TableColumn<>("Current Status");
        colStatus.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getStatus().getDisplayName()));
        colStatus.setMinWidth(170);
        colStatus.setCellFactory(column -> new TextFieldTableCell<>() {
            @Override
            public void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    Order row = getTableView().getItems().get(getIndex());
                    OrderStatus status = row.getStatus();
                    setStyle("-fx-text-fill: " + status.getHexColor() + "; -fx-font-weight: 700;");
                }
            }
        });

        orderTable.getColumns().addAll(colId, colName, colItem, colQty, colPrice, colTime, colStatus);

        ComboBox<OrderStatus> statusFilter = new ComboBox<>();
        statusFilter.getItems().add(null);
        statusFilter.getItems().addAll(OrderStatus.values());
        statusFilter.setConverter(new StringConverter<>() {
            @Override
            public String toString(OrderStatus value) {
                return value == null ? "All Statuses" : value.getDisplayName();
            }

            @Override
            public OrderStatus fromString(String string) {
                return null;
            }
        });
        statusFilter.setValue(null);
        statusFilter.setPromptText("Filter status");
        statusFilter.setOnAction(e -> applyFilter(statusFilter.getValue()));

        Button clearFilterBtn = new Button("Clear Filter");
        clearFilterBtn.getStyleClass().add("secondary-btn");
        clearFilterBtn.setOnAction(e -> {
            statusFilter.setValue(null);
            applyFilter(null);
        });

        Button cancelBtn = new Button("Cancel Selected");
        cancelBtn.getStyleClass().add("danger-btn");
        cancelBtn.setOnAction(e -> cancelSelectedOrder());

        Button refreshBtn = new Button("Recalculate KPIs");
        refreshBtn.getStyleClass().add("primary-btn");
        refreshBtn.setTooltip(new Tooltip("Recomputes Orders, Revenue, and Avg Value cards from current data."));
        refreshBtn.setOnAction(e -> refreshKpis());

        HBox actions = new HBox(10, statusFilter, clearFilterBtn, cancelBtn, refreshBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        orderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldOrder, newOrder) -> {
            if (newOrder == null) {
                workerStateLabel.setText("N/A");
            } else {
                Thread.State state = orderService.getWorkerState(newOrder.getOrderId());
                workerStateLabel.setText(state == null ? "Finished" : state.name());
            }
        });

        orderService.getOrders().addListener((ListChangeListener<Order>) change -> refreshKpis());

        root.getChildren().addAll(kpiBar, actions, orderTable);
        return root;
    }

    private VBox createPlaceOrderPane() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(20));

        Label titleLabel = new Label("Create a New Order");
        titleLabel.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setVgap(12);
        grid.setHgap(15);

        TextField txtName = new TextField();
        txtName.setPromptText("e.g. Sam Malik");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("sam@example.com");
        TextField txtItem = new TextField();
        txtItem.setPromptText("Wireless Mouse");
        TextField txtQty = new TextField("1");
        TextField txtPrice = new TextField("49.99");
        TextField txtLoyaltyPoints = new TextField("0");
        TextField txtDiscount = new TextField("0.0");

        ComboBox<OrderService.ProcessingMode> modeCombo = new ComboBox<>();
        modeCombo.getItems().addAll(OrderService.ProcessingMode.THREAD_CLASS, OrderService.ProcessingMode.RUNNABLE);
        modeCombo.setValue(OrderService.ProcessingMode.THREAD_CLASS);

        grid.addRow(0, new Label("Customer Name:"), txtName);
        grid.addRow(1, new Label("Customer Email:"), txtEmail);
        grid.addRow(2, new Label("Item Name:"), txtItem);
        grid.addRow(3, new Label("Quantity:"), txtQty);
        grid.addRow(4, new Label("Price per Item:"), txtPrice);
        grid.addRow(5, new Label("Loyalty Points (Integer):"), txtLoyaltyPoints);
        grid.addRow(6, new Label("Discount % (Double):"), txtDiscount);
        grid.addRow(7, new Label("Thread Mode:"), modeCombo);

        Button submitBtn = new Button("Submit Order");
        submitBtn.getStyleClass().add("primary-btn");

        Label lblMsg = new Label();
        lblMsg.getStyleClass().add("ok-text");

        submitBtn.setOnAction(e -> {
            try {
                String name = txtName.getText().trim();
                String email = txtEmail.getText().trim();
                String item = txtItem.getText().trim();
                int qty = Integer.parseInt(txtQty.getText().trim());
                double price = Double.parseDouble(txtPrice.getText().trim());
                Integer points = Integer.valueOf(txtLoyaltyPoints.getText().trim());
                Double discount = Double.valueOf(txtDiscount.getText().trim());

                if (name.isEmpty() || item.isEmpty() || qty <= 0 || price <= 0) {
                    lblMsg.getStyleClass().remove("ok-text");
                    lblMsg.getStyleClass().add("error-text");
                    lblMsg.setText("Invalid inputs: All fields must be valid and positive.");
                    return;
                }

                orderService.placeOrder(name, email, item, qty, price, points, discount, modeCombo.getValue());

                lblMsg.getStyleClass().remove("error-text");
                lblMsg.getStyleClass().add("ok-text");
                lblMsg.setText("Order queued successfully. Monitor status progression in Operations.");

                txtName.clear();
                txtEmail.clear();
                txtItem.clear();
                txtQty.setText("1");
                txtPrice.setText("49.99");
                txtLoyaltyPoints.setText("0");
                txtDiscount.setText("0.0");
                refreshKpis();

            } catch (NumberFormatException ex) {
                lblMsg.getStyleClass().remove("ok-text");
                lblMsg.getStyleClass().add("error-text");
                lblMsg.setText("Error: quantity, price, points, and discount must be valid numbers.");
            }
        });

        root.getChildren().addAll(titleLabel, grid, submitBtn, lblMsg);
        return root;
    }

    private VBox createAnalyticsPane() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(20));

        Label title = new Label("Data Manager");
        title.getStyleClass().add("section-title");

        Label help = new Label("Save, restore, and search order data files.");

        HBox fileActions = new HBox(10);
        Button saveCsvBtn = new Button("Export CSV");
        Button loadCsvBtn = new Button("Import CSV");
        Button backupBtn = new Button("Create Backup");
        Button restoreBtn = new Button("Restore Backup");
        saveCsvBtn.getStyleClass().add("secondary-btn");
        loadCsvBtn.getStyleClass().add("secondary-btn");
        backupBtn.getStyleClass().add("secondary-btn");
        restoreBtn.getStyleClass().add("secondary-btn");
        saveCsvBtn.setTooltip(new Tooltip("Save current orders to data/orders.csv"));
        loadCsvBtn.setTooltip(new Tooltip("Load orders from data/orders.csv"));
        backupBtn.setTooltip(new Tooltip("Create binary backup at data/orders.bin"));
        restoreBtn.setTooltip(new Tooltip("Restore orders from data/orders.bin"));
        fileActions.getChildren().addAll(saveCsvBtn, loadCsvBtn, backupBtn, restoreBtn);

        TextField searchId = new TextField();
        searchId.setPromptText("Enter order ID to find in CSV");
        Button searchBtn = new Button("Find Order");
        searchBtn.getStyleClass().add("primary-btn");
        HBox randomAccessBox = new HBox(10, searchId, searchBtn);
        HBox.setHgrow(searchId, Priority.ALWAYS);

        ListView<String> auditList = new ListView<>();
        auditList.setItems(orderService.getAuditMessages());
        VBox.setVgrow(auditList, Priority.ALWAYS);

        persistenceMsgLabel.getStyleClass().add("ok-text");

        saveCsvBtn.setOnAction(e -> withIoFeedback(() -> orderService.saveAsTextFile(csvFile), "CSV snapshot saved."));
        loadCsvBtn.setOnAction(e -> withIoFeedback(() -> {
            int count = orderService.loadFromTextFile(csvFile);
            persistenceMsgLabel.setText("Loaded " + count + " records from CSV.");
            refreshKpis();
        }, null));
        backupBtn.setOnAction(e -> withIoFeedback(() -> orderService.backupToBinary(binaryFile), "Binary backup saved."));
        restoreBtn.setOnAction(e -> withIoFeedback(() -> {
            int count = orderService.restoreFromBinary(binaryFile);
            persistenceMsgLabel.setText("Restored " + count + " orders from binary.");
            refreshKpis();
        }, null));

        searchBtn.setOnAction(e -> withIoFeedback(() -> {
            String line = orderService.findOrderLineById(csvFile, searchId.getText().trim());
            persistenceMsgLabel.setText(line == null ? "No CSV row found for that ID." : line);
        }, null));

        root.getChildren().addAll(title, help, fileActions, randomAccessBox, persistenceMsgLabel,
                new Label("Recent Activity:"), auditList);
        return root;
    }

    private VBox metricCard(String title, Label valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("metric-title");
        valueLabel.getStyleClass().add("metric-value");
        VBox card = new VBox(4, titleLabel, valueLabel);
        card.getStyleClass().add("metric-card");
        card.setPadding(new Insets(12));
        card.setMinWidth(180);
        return card;
    }

    private void cancelSelectedOrder() {
        Order selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Please select an order to cancel.");
            return;
        }
        if (selected.getStatus() == OrderStatus.CANCELLED) {
            showInfo("This order is already cancelled.");
            return;
        }
        boolean cancelled = orderService.cancelOrder(selected.getOrderId());
        if (!cancelled) {
            showInfo("Cannot cancel an order that is already delivered.");
        }
        applyFilter(activeFilterStatus);
        refreshKpis();
    }

    private void applyFilter(OrderStatus status) {
        activeFilterStatus = status;
        if (filteredOrders == null) {
            return;
        }
        filteredOrders.setPredicate(order -> status == null || order.getStatus() == status);
        orderTable.refresh();
    }

    private void refreshKpis() {
        Pair<Integer, Double> kpis = orderService.getKpiSummary();
        totalOrdersLabel.setText(String.valueOf(kpis.getFirst()));
        revenueLabel.setText(String.format("$%.2f", kpis.getSecond()));
        averageLabel.setText(String.format("$%.2f", orderService.getAverageOrderValue()));
    }

    private void withIoFeedback(IoAction action, String successMsg) {
        try {
            action.run();
            if (successMsg != null) {
                persistenceMsgLabel.setText(successMsg);
            }
        } catch (IOException ex) {
            persistenceMsgLabel.setText("I/O error: " + ex.getMessage());
        } catch (ClassNotFoundException ex) {
            persistenceMsgLabel.setText("Read error: " + ex.getMessage());
        }
    }

    private void ensureDataDir() {
        try {
            Files.createDirectories(dataDir);
        } catch (IOException ignored) {
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.showAndWait();
    }

    @FunctionalInterface
    private interface IoAction {
        void run() throws IOException, ClassNotFoundException;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
