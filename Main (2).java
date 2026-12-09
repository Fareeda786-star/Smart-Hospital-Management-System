import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class Main extends Application {

    private static final Path DATA_DIR = Paths.get("hospital_data");

    private final Module patients = new Module("Patients", "patients.csv",
            "Patient ID", "Full Name", "Age", "Gender", "Phone", "Address");
    private final Module doctors = new Module("Doctors", "doctors.csv",
            "Doctor ID", "Full Name", "Specialization", "Department", "Phone");
    private final Module appointments = new Module("Appointments", "appointments.csv",
            "Appointment ID", "Patient Name", "Doctor Name", "Date", "Time", "Status");
    private final Module bills = new Module("Billing", "bills.csv",
            "Bill ID", "Patient Name", "Description", "Amount (INR)", "Payment Status", "Date");

    private Stage stage;
    private TabPane tabPane;
    private Label patientCount, doctorCount, appointmentCount, revenueCount;
    private TextArea reportArea;
    private BarChart<String, Number> overviewChart;
    private PieChart appointmentChart;

    private static class Module {
        final String title;
        final String filename;
        final String[] headers;
        final ObservableList<ObservableList<String>> rows =
                FXCollections.observableArrayList();

        Module(String title, String filename, String... headers) {
            this.title = title;
            this.filename = filename;
            this.headers = headers;
        }
    }

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        loadAllData();
        showLogin();
    }

    // ---------------- LOGIN ----------------

    private void showLogin() {
        Label brandIcon = new Label("✚");
        brandIcon.setStyle("-fx-font-size: 58px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label brandTitle = new Label("SMART HOSPITAL");
        brandTitle.setStyle("-fx-font-size: 29px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label brandSubtitle = new Label("MANAGEMENT SYSTEM");
        brandSubtitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-text-fill: #B9D8F2; -fx-letter-spacing: 2px;");

        Label brandDescription = new Label(
                "A unified workspace for patient care,\n"
                + "clinical teams, appointments and billing.");
        brandDescription.setStyle("-fx-font-size: 15px; -fx-text-fill: #E1EDF7; "
                + "-fx-line-spacing: 7px;");
        brandDescription.setWrapText(true);

        VBox branding = new VBox(18, brandIcon, brandTitle, brandSubtitle, brandDescription);
        branding.setAlignment(Pos.CENTER_LEFT);
        branding.setPadding(new Insets(55));
        branding.setPrefWidth(470);
        branding.setStyle("-fx-background-color: linear-gradient(to bottom right, #102D4F, #176B87);");

        Label welcome = new Label("Welcome back");
        welcome.setStyle("-fx-font-size: 29px; -fx-font-weight: bold; -fx-text-fill: #173B63;");

        Label instruction = new Label("Sign in to continue to your dashboard");
        instruction.setStyle("-fx-font-size: 13px; -fx-text-fill: #718096;");

        Label usernameLabel = new Label("USERNAME");
        usernameLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #526579;");
        TextField username = new TextField();
        username.setPromptText("Enter your username");
        username.setPrefHeight(46);
        username.setStyle("-fx-background-color: #F5F8FC; -fx-border-color: #DCE5EF; "
                + "-fx-border-radius: 7px; -fx-background-radius: 7px; -fx-padding: 10px;");

        Label passwordLabel = new Label("PASSWORD");
        passwordLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #526579;");
        PasswordField password = new PasswordField();
        password.setPromptText("Enter your password");
        password.setPrefHeight(46);
        password.setStyle("-fx-background-color: #F5F8FC; -fx-border-color: #DCE5EF; "
                + "-fx-border-radius: 7px; -fx-background-radius: 7px; -fx-padding: 10px;");

        Label message = new Label();
        message.setStyle("-fx-text-fill: #C0392B; -fx-font-size: 12px;");

        Button login = new Button("SIGN IN  →");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setPrefHeight(48);
        login.setStyle("-fx-background-color: #176B87; -fx-text-fill: white; "
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 7px; "
                + "-fx-cursor: hand;");

        login.setOnAction(e -> {
            if ("admin".equals(username.getText().trim())
                    && "admin123".equals(password.getText())) {
                showDashboard();
            } else {
                message.setText("Invalid username or password. Please try again.");
            }
        });
        password.setOnAction(e -> login.fire());

        Label accessNote = new Label("Administrator access");
        accessNote.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");

        VBox form = new VBox(13, welcome, instruction, new Region(),
                usernameLabel, username, passwordLabel, password, login, message, accessNote);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(55, 62, 55, 62));
        form.setMaxWidth(520);
        VBox.setVgrow(form.getChildren().get(2), Priority.ALWAYS);

        StackPane formPane = new StackPane(form);
        formPane.setStyle("-fx-background-color: white;");
        HBox root = new HBox(branding, formPane);
        HBox.setHgrow(formPane, Priority.ALWAYS);
        root.setStyle("-fx-background-color: white;");

        stage.setTitle("Smart Hospital Management System | Sign In");
        stage.setScene(new Scene(root, 1050, 720));
        stage.setResizable(false);
        stage.show();
    }

    // ---------------- MAIN WINDOW ----------------

    private void showDashboard() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F3F6FA;");

        Label heading = new Label("✚  SMART HOSPITAL");
        heading.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label admin = new Label("Administrator");
        admin.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(15, heading, spacer, admin);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 25, 18, 25));
        header.setStyle("-fx-background-color: linear-gradient(to right, #102D4F, #176B87);");
        root.setTop(header);

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab dashboardTab = new Tab("Dashboard");
        Tab patientTab = new Tab("Patients");
        Tab doctorTab = new Tab("Doctors");
        Tab appointmentTab = new Tab("Appointments");
        Tab billingTab = new Tab("Billing");
        Tab reportTab = new Tab("Reports");

        dashboardTab.setContent(createDashboard());
        patientTab.setContent(createManagementView(patients));
        doctorTab.setContent(createManagementView(doctors));
        appointmentTab.setContent(createManagementView(appointments));
        billingTab.setContent(createManagementView(bills));
        reportTab.setContent(createReports());

        tabPane.getTabs().addAll(dashboardTab, patientTab, doctorTab,
                appointmentTab, billingTab, reportTab);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(22, 12, 22, 12));
        sidebar.setPrefWidth(190);
        sidebar.setStyle("-fx-background-color: white;");

        Label menu = new Label("MAIN MENU");
        menu.setStyle("-fx-font-weight: bold; -fx-text-fill: #78909C;");
        sidebar.getChildren().add(menu);

        addNavigation(sidebar, "Dashboard", dashboardTab);
        addNavigation(sidebar, "Patients", patientTab);
        addNavigation(sidebar, "Doctors", doctorTab);
        addNavigation(sidebar, "Appointments", appointmentTab);
        addNavigation(sidebar, "Billing", billingTab);
        addNavigation(sidebar, "Reports", reportTab);

        Region sideSpacer = new Region();
        VBox.setVgrow(sideSpacer, Priority.ALWAYS);
        sidebar.getChildren().add(sideSpacer);

        Button logout = navigationButton("Logout");
        logout.setOnAction(e -> showLogin());
        sidebar.getChildren().add(logout);

        root.setLeft(sidebar);
        root.setCenter(tabPane);

        stage.setTitle("Smart Hospital - Management Dashboard");
        stage.setScene(new Scene(root, 1200, 760));
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setResizable(true);
        stage.show();
        refreshDashboard();
    }

    private void addNavigation(VBox sidebar, String name, Tab destination) {
        Button button = navigationButton(name);
        button.setOnAction(e -> tabPane.getSelectionModel().select(destination));
        sidebar.getChildren().add(button);
    }

    private Button navigationButton(String name) {
        Button button = new Button(name);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(42);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle("-fx-background-color: #F1F6FA; -fx-text-fill: #244766; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 7px; "
                + "-fx-padding: 10px 12px; -fx-cursor: hand;");
        return button;
    }

    // ---------------- DASHBOARD ----------------

    private VBox createDashboard() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #F3F6FA;");

        Label title = new Label("Dashboard Overview");
        title.setStyle("-fx-font-size: 27px; -fx-font-weight: bold; -fx-text-fill: #173B63;");
        Label subtitle = new Label("A real-time summary of hospital operations");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #718096;");

        patientCount = new Label("0");
        doctorCount = new Label("0");
        appointmentCount = new Label("0");
        revenueCount = new Label("₹0");

        HBox cards = new HBox(14,
                createStatCard("TOTAL PATIENTS", patientCount, "#176B87"),
                createStatCard("MEDICAL STAFF", doctorCount, "#3977B8"),
                createStatCard("APPOINTMENTS", appointmentCount, "#7A63B5"),
                createStatCard("PAID REVENUE", revenueCount, "#25866B"));
        cards.setAlignment(Pos.CENTER);
        for (javafx.scene.Node node : cards.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Hospital modules");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Number of records");
        overviewChart = new BarChart<>(xAxis, yAxis);
        overviewChart.setTitle("Records at a glance");
        overviewChart.setLegendVisible(false);
        overviewChart.setAnimated(false);
        overviewChart.setCategoryGap(38);
        overviewChart.setPrefHeight(300);
        overviewChart.setMinHeight(260);
        overviewChart.setStyle("-fx-background-color: transparent;");

        appointmentChart = new PieChart();
        appointmentChart.setTitle("Appointment status");
        appointmentChart.setLegendSide(Side.BOTTOM);
        appointmentChart.setLabelsVisible(true);
        appointmentChart.setAnimated(false);
        appointmentChart.setPrefHeight(300);
        appointmentChart.setMinHeight(260);

        VBox barCard = chartCard(overviewChart);
        VBox pieCard = chartCard(appointmentChart);
        HBox charts = new HBox(16, barCard, pieCard);
        HBox.setHgrow(barCard, Priority.ALWAYS);
        HBox.setHgrow(pieCard, Priority.ALWAYS);
        barCard.setPrefWidth(570);
        pieCard.setPrefWidth(390);

        Label infoTitle = new Label("Hospital operations");
        infoTitle.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #173B63;");
        Label description = new Label(
                "Manage patient registrations, doctors, appointments and hospital billing "
                + "from one application. Records are stored locally using CSV file handling.");
        description.setWrapText(true);
        description.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");
        Label features = new Label("✓ Local file storage   ✓ Automatic record saving   "
                + "✓ Patient and doctor management   ✓ Appointment and billing records");
        features.setWrapText(true);
        features.setStyle("-fx-font-size: 12px; -fx-text-fill: #25866B;");

        VBox info = new VBox(10, infoTitle, description, features);
        info.setPadding(new Insets(20));
        info.setStyle("-fx-background-color: white; -fx-background-radius: 12px; "
                + "-fx-border-color: #E5EBF2; -fx-border-radius: 12px;");

        content.getChildren().addAll(title, subtitle, cards, charts, info);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #F3F6FA; -fx-background-color: #F3F6FA;");
        VBox wrapper = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private VBox chartCard(javafx.scene.Node chart) {
        VBox card = new VBox(chart);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12px; "
                + "-fx-border-color: #E5EBF2; -fx-border-radius: 12px;");
        VBox.setVgrow(chart, Priority.ALWAYS);
        return card;
    }

    private VBox createStatCard(String heading, Label value, String accent) {
        Label name = new Label(heading);
        name.setStyle("-fx-font-size: 10px; -fx-text-fill: #718096; -fx-font-weight: bold;");
        value.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");

        Region accentLine = new Region();
        accentLine.setPrefHeight(4);
        accentLine.setMaxWidth(42);
        accentLine.setStyle("-fx-background-color: " + accent + "; -fx-background-radius: 3px;");

        VBox card = new VBox(12, name, value, accentLine);
        card.setPadding(new Insets(18));
        card.setMinWidth(150);
        card.setMinHeight(112);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12px; "
                + "-fx-border-color: #E5EBF2; -fx-border-radius: 12px;");
        return card;
    }

    private void refreshDashboard() {
        if (patientCount == null) return;

        patientCount.setText(String.valueOf(patients.rows.size()));
        doctorCount.setText(String.valueOf(doctors.rows.size()));
        appointmentCount.setText(String.valueOf(appointments.rows.size()));

        double revenue = 0;
        for (ObservableList<String> row : bills.rows) {
            if (row.size() > 4 && row.get(4).equalsIgnoreCase("Paid")) {
                try {
                    revenue += Double.parseDouble(row.get(3));
                } catch (NumberFormatException ignored) { }
            }
        }
        revenueCount.setText(String.format(Locale.US, "₹%.2f", revenue));

        if (overviewChart != null) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.getData().add(new XYChart.Data<>("Patients", patients.rows.size()));
            series.getData().add(new XYChart.Data<>("Doctors", doctors.rows.size()));
            series.getData().add(new XYChart.Data<>("Appointments", appointments.rows.size()));
            series.getData().add(new XYChart.Data<>("Bills", bills.rows.size()));
            overviewChart.getData().setAll(series);
        }

        if (appointmentChart != null) {
            Map<String, Integer> statuses = new LinkedHashMap<>();
            for (ObservableList<String> row : appointments.rows) {
                if (row.size() > 5) {
                    String status = row.get(5).trim();
                    if (status.isEmpty()) status = "Unspecified";
                    statuses.put(status, statuses.getOrDefault(status, 0) + 1);
                }
            }
            ObservableList<PieChart.Data> slices = FXCollections.observableArrayList();
            for (Map.Entry<String, Integer> entry : statuses.entrySet()) {
                slices.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
            }
            if (slices.isEmpty()) {
                slices.add(new PieChart.Data("No appointments", 1));
            }
            appointmentChart.setData(slices);
        }
        updateReport();
    }

    // ---------------- CRUD TABLES ----------------

    private VBox createManagementView(Module module) {
        VBox layout = new VBox(16);
        layout.setPadding(new Insets(24));

        Label title = new Label(module.title + " Management");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #173B63;");

        TextField search = new TextField();
        search.setPromptText("Search " + module.title + "...");
        search.setPrefWidth(300);

        TableView<ObservableList<String>> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        for (int i = 0; i < module.headers.length; i++) {
            final int index = i;
            TableColumn<ObservableList<String>, String> column =
                    new TableColumn<>(module.headers[i]);
            column.setCellValueFactory(data ->
                    new ReadOnlyStringWrapper(data.getValue().get(index)));
            table.getColumns().add(column);
        }

        FilteredList<ObservableList<String>> filtered =
                new FilteredList<>(module.rows, row -> true);
        table.setItems(filtered);

        search.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = newValue.toLowerCase().trim();
            filtered.setPredicate(row -> {
                if (query.isEmpty()) return true;
                for (String value : row) {
                    if (value.toLowerCase().contains(query)) return true;
                }
                return false;
            });
        });

        Button add = actionButton("＋ Add New");
        Button edit = actionButton("Edit Selected");
        Button delete = actionButton("Delete Selected");
        Button refresh = actionButton("Refresh");

        add.setOnAction(e -> {
            List<String> values = showRecordForm(module, null);
            if (values != null) {
                module.rows.add(FXCollections.observableArrayList(values));
                saveModule(module);
                refreshDashboard();
                table.refresh();
            }
        });

        edit.setOnAction(e -> {
            ObservableList<String> selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showMessage("Select a record to edit.");
                return;
            }
            List<String> values = showRecordForm(module, new ArrayList<>(selected));
            if (values != null) {
                selected.setAll(values);
                saveModule(module);
                refreshDashboard();
                table.refresh();
            }
        });

        delete.setOnAction(e -> {
            ObservableList<String> selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showMessage("Select a record to delete.");
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Are you sure you want to delete this record?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText("Confirm Deletion");
            if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                module.rows.remove(selected);
                saveModule(module);
                refreshDashboard();
                table.refresh();
            }
        });

        refresh.setOnAction(e -> {
            loadModule(module);
            table.refresh();
            refreshDashboard();
        });

        HBox searchRow = new HBox(12, search);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        HBox actions = new HBox(10, add, edit, delete, refresh);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(table, Priority.ALWAYS);

        layout.getChildren().addAll(title, searchRow, actions, table);
        return layout;
    }

    private Button actionButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(38);
        button.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 6px;");
        return button;
    }

    // ---------------- ADD / EDIT FORM ----------------

    private List<String> showRecordForm(Module module, List<String> existing) {
        Dialog<List<String>> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add " + module.title : "Edit " + module.title);
        dialog.setHeaderText(existing == null
                ? "Enter the record details" : "Update the selected record");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        List<TextField> fields = new ArrayList<>();

        for (int i = 0; i < module.headers.length; i++) {
            TextField field = new TextField();
            field.setPrefWidth(280);

            if (existing != null) field.setText(existing.get(i));

            if (i == 0) {
                field.setEditable(false);
                field.setStyle("-fx-background-color: #EEEEEE;");
                if (existing == null) field.setText(generateId(module));
            }

            if (module == appointments && i == 3 && existing == null)
                field.setText(LocalDate.now().toString());
            if (module == appointments && i == 5 && existing == null)
                field.setText("Scheduled");
            if (module == bills && i == 4 && existing == null)
                field.setText("Pending");
            if (module == bills && i == 5 && existing == null)
                field.setText(LocalDate.now().toString());

            grid.add(new Label(module.headers[i]), 0, i);
            grid.add(field, 1, i);
            fields.add(field);
        }

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(button -> {
            if (button != saveButton) return null;
            List<String> result = new ArrayList<>();
            for (TextField field : fields) result.add(field.getText().trim());
            return result;
        });

        Optional<List<String>> result = dialog.showAndWait();
        if (result.isEmpty()) return null;

        List<String> values = result.get();
        for (String value : values) {
            if (value.isEmpty()) {
                showMessage("Please fill in all fields.");
                return null;
            }
        }

        if (module == patients) {
            try {
                int age = Integer.parseInt(values.get(2));
                if (age < 0 || age > 120) {
                    showMessage("Enter a valid patient age.");
                    return null;
                }
            } catch (NumberFormatException ex) {
                showMessage("Patient age must be a number.");
                return null;
            }
        }

        if (module == bills) {
            try {
                double amount = Double.parseDouble(values.get(3));
                if (amount < 0) {
                    showMessage("Amount cannot be negative.");
                    return null;
                }
            } catch (NumberFormatException ex) {
                showMessage("Enter a valid billing amount.");
                return null;
            }
        }

        return values;
    }

    private String generateId(Module module) {
        String prefix = module == patients ? "PAT"
                : module == doctors ? "DOC"
                : module == appointments ? "APT" : "BILL";
        int number = module.rows.size() + 1;
        String id;
        do {
            id = prefix + String.format("%03d", number++);
        } while (containsId(module, id));
        return id;
    }

    private boolean containsId(Module module, String id) {
        for (ObservableList<String> row : module.rows) {
            if (!row.isEmpty() && row.get(0).equals(id)) return true;
        }
        return false;
    }

    // ---------------- REPORTS ----------------

    private VBox createReports() {
        VBox layout = new VBox(18);
        layout.setPadding(new Insets(25));

        Label title = new Label("Hospital Reports & Analytics");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #173B63;");

        reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setWrapText(true);
        reportArea.setStyle("-fx-font-size: 15px;");

        Button generate = actionButton("Generate Report");
        generate.setOnAction(e -> updateReport());

        layout.getChildren().addAll(title, generate, reportArea);
        VBox.setVgrow(reportArea, Priority.ALWAYS);
        updateReport();
        return layout;
    }

    private void updateReport() {
        if (reportArea == null) return;

        double revenue = 0;
        int paidBills = 0;
        int pendingBills = 0;

        for (ObservableList<String> row : bills.rows) {
            if (row.size() < 5) continue;
            if (row.get(4).equalsIgnoreCase("Paid")) {
                paidBills++;
                try {
                    revenue += Double.parseDouble(row.get(3));
                } catch (NumberFormatException ignored) { }
            } else {
                pendingBills++;
            }
        }

        reportArea.setText(
                "SMART HOSPITAL MANAGEMENT SYSTEM\n"
                + "========================================\n\n"
                + "REPORT GENERATED: " + LocalDate.now() + "\n\n"
                + "PATIENT SUMMARY\nTotal Registered Patients: " + patients.rows.size() + "\n\n"
                + "DOCTOR SUMMARY\nTotal Registered Doctors: " + doctors.rows.size() + "\n\n"
                + "APPOINTMENT SUMMARY\nTotal Appointments: " + appointments.rows.size() + "\n\n"
                + "BILLING SUMMARY\nTotal Bills: " + bills.rows.size() + "\n"
                + "Paid Bills: " + paidBills + "\n"
                + "Pending Bills: " + pendingBills + "\n"
                + "Total Paid Revenue: ₹" + String.format(Locale.US, "%.2f", revenue)
                + "\n\n========================================\nEnd of Report"
        );
    }

    // ---------------- CSV FILE HANDLING ----------------

    private void loadAllData() {
        try {
            Files.createDirectories(DATA_DIR);
        } catch (IOException ex) {
            showError("Could not create the hospital_data folder.", ex);
            return;
        }
        loadModule(patients);
        loadModule(doctors);
        loadModule(appointments);
        loadModule(bills);
    }

    private void loadModule(Module module) {
        Path file = DATA_DIR.resolve(module.filename);
        module.rows.clear();
        if (!Files.exists(file)) return;

        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                List<String> values = parseCsv(lines.get(i));
                if (values.size() == module.headers.length) {
                    module.rows.add(FXCollections.observableArrayList(values));
                }
            }
        } catch (IOException ex) {
            showError("Could not load " + module.filename, ex);
        }
    }

    private void saveModule(Module module) {
        Path file = DATA_DIR.resolve(module.filename);
        try (var writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write(csvLine(Arrays.asList(module.headers)));
            writer.newLine();
            for (ObservableList<String> row : module.rows) {
                writer.write(csvLine(row));
                writer.newLine();
            }
        } catch (IOException ex) {
            showError("Could not save " + module.filename, ex);
        }
    }

    private String csvLine(List<String> values) {
        List<String> escaped = new ArrayList<>();
        for (String value : values) {
            escaped.add("\"" + value.replace("\"", "\"\"") + "\"");
        }
        return String.join(",", escaped);
    }

    private List<String> parseCsv(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (ch == ',' && !insideQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values;
    }

    // ---------------- ALERTS ----------------

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Hospital Management System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message, Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("File Error");
        alert.setHeaderText(message);
        alert.setContentText(ex.getMessage());
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
