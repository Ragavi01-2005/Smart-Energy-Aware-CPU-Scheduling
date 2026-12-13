
package com.osproject;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class App extends Application {

    private final SystemMonitor monitor = new SystemMonitor();
    private final EnergyAwareScheduler scheduler = new EnergyAwareScheduler();

    private ScheduledExecutorService monitoringExecutor;

    private Stage primaryStage;

    private Label cpuValue;
    private Label ramValue;
    private Label batteryValue;
    private Label monitoringStatus;

    private TableView<ProcessInfo> processTable;
    private TableView<ProcessResult> schedulingTable;

    private Label schedulingModeLabel;
    private Label averageWaitingLabel;
    private Label averageTurnaroundLabel;
    private Label resultMessageLabel;

    private RadioButton realTimeRadio;
    private RadioButton manualRadio;
    private TextField manualBatteryField;

    private Button ganttButton;

    private double currentBatteryLevel = -1;
    private boolean schedulingCompleted = false;

    private final List<SchedulingProcess> sampleProcesses = List.of(
            new SchedulingProcess(1, "P1", 0, 5, "High"),
            new SchedulingProcess(2, "P2", 1, 3, "Low"),
            new SchedulingProcess(3, "P3", 2, 2, "Medium"),
            new SchedulingProcess(4, "P4", 3, 4, "Low")
    );

    private static final String BACKGROUND = "#F3F5F8";
    private static final String WHITE = "#FFFFFF";
    private static final String BLUE = "#2563EB";
    private static final String DARK = "#172033";
    private static final String MUTED = "#64748B";
    private static final String BORDER = "#E2E8F0";
    private static final String GREEN = "#16A34A";

    @Override
    public void start(Stage stage) {

        primaryStage = stage;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");

        VBox mainContent = new VBox(22);
        mainContent.setPadding(new Insets(28));
        mainContent.setStyle("-fx-background-color: " + BACKGROUND + ";");

        mainContent.getChildren().addAll(
                createHeader(),
                createMonitoringSection(),
                createProcessSection(),
                createSchedulingSection()
        );

        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: " + BACKGROUND + ";" +
                "-fx-background-color: " + BACKGROUND + ";" +
                "-fx-border-color: transparent;"
        );

        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1250, 900);

        stage.setTitle("Smart Energy-Aware CPU Scheduling System");
        stage.setMinWidth(950);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();

        startMonitoring();

    }

    private VBox createHeader() {

        Label title = new Label("Smart Energy-Aware CPU Scheduling System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        title.setTextFill(Color.web(DARK));

        Label subtitle = new Label(
                "Real-Time System Monitoring and Intelligent CPU Scheduling"
        );
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.web(MUTED));

        monitoringStatus = new Label("● LIVE MONITORING");
        monitoringStatus.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        monitoringStatus.setTextFill(Color.web(GREEN));
        monitoringStatus.setStyle(
                "-fx-background-color: #DCFCE7;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 9 14;"
        );

        VBox titleBox = new VBox(7, title, subtitle);

        HBox header = new HBox(15, titleBox, new Region(), monitoringStatus);
        HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox container = new VBox(header);
        container.setPadding(new Insets(0, 0, 8, 0));

        return container;
    }

    private VBox createMonitoringSection() {

        Label sectionTitle = createSectionTitle("System Overview");

        HBox metricCards = new HBox(18);

        VBox cpuCard = createMetricCard(
                "CPU USAGE",
                "0%",
                "#EFF6FF",
                BLUE
        );

        VBox ramCard = createMetricCard(
                "MEMORY USAGE",
                "0%",
                "#F0FDF4",
                GREEN
        );

        VBox batteryCard = createMetricCard(
                "BATTERY LEVEL",
                "Loading...",
                "#FFF7ED",
                "#EA580C"
        );

        cpuValue = (Label) cpuCard.getChildren().get(1);
        ramValue = (Label) ramCard.getChildren().get(1);
        batteryValue = (Label) batteryCard.getChildren().get(1);

        HBox.setHgrow(cpuCard, Priority.ALWAYS);
        HBox.setHgrow(ramCard, Priority.ALWAYS);
        HBox.setHgrow(batteryCard, Priority.ALWAYS);

        metricCards.getChildren().addAll(
                cpuCard,
                ramCard,
                batteryCard
        );

        return new VBox(15, sectionTitle, metricCards);
    }

    private VBox createMetricCard(
            String heading,
            String initialValue,
            String iconBackground,
            String accentColor) {

        Label headingLabel = new Label(heading);
        headingLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        headingLabel.setTextFill(Color.web(MUTED));

        Label valueLabel = new Label(initialValue);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(accentColor));

        VBox card = new VBox(14, headingLabel, valueLabel);
        card.setPadding(new Insets(23));
        card.setMinHeight(120);
        card.setStyle(cardStyle());

        return card;
    }

    private VBox createProcessSection() {

        Label sectionTitle = createSectionTitle("Running Processes");

        Label description = new Label(
                "Live list of processes currently running on your computer"
        );
        description.setTextFill(Color.web(MUTED));
        description.setFont(Font.font("Arial", 12));

        processTable = new TableView<>();
        processTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        processTable.setPrefHeight(270);
        processTable.setPlaceholder(
                new Label("Waiting for process information...")
        );

        TableColumn<ProcessInfo, String> nameColumn =
                new TableColumn<>("Process Name");
        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name")
        );

        TableColumn<ProcessInfo, Integer> pidColumn =
                new TableColumn<>("Process ID");
        pidColumn.setCellValueFactory(
                new PropertyValueFactory<>("pid")
        );

        TableColumn<ProcessInfo, Double> cpuColumn =
                new TableColumn<>("CPU Usage (%)");
        cpuColumn.setCellValueFactory(
                new PropertyValueFactory<>("cpuUsage")
        );

        processTable.getColumns().addAll(
                nameColumn,
                pidColumn,
                cpuColumn
        );

        VBox card = new VBox(15, sectionTitle, description, processTable);
        card.setPadding(new Insets(23));
        card.setStyle(cardStyle());

        return card;
    }

    private VBox createSchedulingSection() {

        Label sectionTitle = createSectionTitle("Energy-Aware CPU Scheduling");

        Label description = new Label(
                "Schedule processes based on battery level and process criticality."
        );
        description.setFont(Font.font("Arial", 12));
        description.setTextFill(Color.web(MUTED));

        Label batteryHeading = new Label("Battery Input Mode");
        batteryHeading.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        batteryHeading.setTextFill(Color.web(DARK));

        realTimeRadio = new RadioButton("Real-Time Battery");
        manualRadio = new RadioButton("Manual Battery Input");

        realTimeRadio.setSelected(true);

        ToggleGroup batteryGroup = new ToggleGroup();
        realTimeRadio.setToggleGroup(batteryGroup);
        manualRadio.setToggleGroup(batteryGroup);

        realTimeRadio.setFont(Font.font("Arial", 13));
        manualRadio.setFont(Font.font("Arial", 13));

        manualBatteryField = new TextField("15");
        manualBatteryField.setPromptText("Enter battery percentage");
        manualBatteryField.setMaxWidth(180);
        manualBatteryField.setDisable(true);
        manualBatteryField.setStyle(inputStyle());

        realTimeRadio.selectedProperty().addListener(
                (observable, oldValue, selected) -> {
                    manualBatteryField.setDisable(selected);
                }
        );

        manualRadio.selectedProperty().addListener(
                (observable, oldValue, selected) -> {
                    manualBatteryField.setDisable(!selected);
                }
        );

        HBox radioBox = new HBox(25, realTimeRadio, manualRadio);
        radioBox.setAlignment(Pos.CENTER_LEFT);

        HBox manualBox = new HBox(
                12,
                new Label("Manual Battery Percentage:"),
                manualBatteryField
        );
        manualBox.setAlignment(Pos.CENTER_LEFT);

        schedulingModeLabel = new Label(
                "Current Mode: Waiting for scheduling"
        );
        schedulingModeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        schedulingModeLabel.setTextFill(Color.web(BLUE));

        Button runButton = new Button("Run Energy-Aware Scheduling");
        runButton.setStyle(primaryButtonStyle());
        runButton.setOnAction(event -> runEnergyAwareScheduling());

        ganttButton = new Button("Show Gantt Chart");
        ganttButton.setStyle(secondaryButtonStyle());
        ganttButton.setOnAction(event -> showGanttChart());

        HBox buttonBox = new HBox(12, runButton, ganttButton);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        resultMessageLabel = new Label(
                "Run the scheduler to view the results."
        );
        resultMessageLabel.setFont(Font.font("Arial", 12));
        resultMessageLabel.setTextFill(Color.web(MUTED));

        schedulingTable = new TableView<>();
        schedulingTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        schedulingTable.setPrefHeight(260);
        schedulingTable.setPlaceholder(
                new Label("Scheduling results will appear here.")
        );

        TableColumn<ProcessResult, Integer> pidColumn =
                new TableColumn<>("PID");
        pidColumn.setCellValueFactory(
                new PropertyValueFactory<>("pid")
        );

        TableColumn<ProcessResult, String> nameColumn =
                new TableColumn<>("Process");
        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name")
        );

        TableColumn<ProcessResult, Integer> arrivalColumn =
                new TableColumn<>("Arrival");
        arrivalColumn.setCellValueFactory(
                new PropertyValueFactory<>("arrivalTime")
        );

        TableColumn<ProcessResult, Integer> burstColumn =
                new TableColumn<>("Burst");
        burstColumn.setCellValueFactory(
                new PropertyValueFactory<>("burstTime")
        );

        TableColumn<ProcessResult, Integer> completionColumn =
                new TableColumn<>("Completion");
        completionColumn.setCellValueFactory(
                new PropertyValueFactory<>("completionTime")
        );

        TableColumn<ProcessResult, Integer> waitingColumn =
                new TableColumn<>("Waiting");
        waitingColumn.setCellValueFactory(
                new PropertyValueFactory<>("waitingTime")
        );

        TableColumn<ProcessResult, Integer> turnaroundColumn =
                new TableColumn<>("Turnaround");
        turnaroundColumn.setCellValueFactory(
                new PropertyValueFactory<>("turnaroundTime")
        );

        schedulingTable.getColumns().addAll(
                pidColumn,
                nameColumn,
                arrivalColumn,
                burstColumn,
                completionColumn,
                waitingColumn,
                turnaroundColumn
        );

        averageWaitingLabel = createSummaryLabel(
                "Average Waiting Time: --"
        );

        averageTurnaroundLabel = createSummaryLabel(
                "Average Turnaround Time: --"
        );

        HBox summaryBox = new HBox(
                30,
                averageWaitingLabel,
                averageTurnaroundLabel
        );
        summaryBox.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(
                16,
                sectionTitle,
                description,
                batteryHeading,
                radioBox,
                manualBox,
                schedulingModeLabel,
                buttonBox,
                resultMessageLabel,
                schedulingTable,
                summaryBox
        );

        card.setPadding(new Insets(23));
        card.setStyle(cardStyle());

        return card;
    }

    private Label createSectionTitle(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 19));
        label.setTextFill(Color.web(DARK));

        return label;
    }

    private Label createSummaryLabel(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        label.setTextFill(Color.web(BLUE));

        return label;
    }

    private String cardStyle() {

        return "-fx-background-color: " + WHITE + ";" +
               "-fx-background-radius: 14;" +
               "-fx-border-color: " + BORDER + ";" +
               "-fx-border-radius: 14;" +
               "-fx-border-width: 1;" +
               "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.05), 12, 0, 0, 3);";
    }

    private String inputStyle() {

        return "-fx-background-color: #FFFFFF;" +
               "-fx-border-color: " + BORDER + ";" +
               "-fx-border-radius: 7;" +
               "-fx-background-radius: 7;" +
               "-fx-padding: 9;";
    }

    private String primaryButtonStyle() {

        return "-fx-background-color: " + BLUE + ";" +
               "-fx-text-fill: white;" +
               "-fx-font-weight: bold;" +
               "-fx-padding: 12 20;" +
               "-fx-background-radius: 7;" +
               "-fx-cursor: hand;";
    }

    private String secondaryButtonStyle() {

        return "-fx-background-color: #EFF6FF;" +
               "-fx-text-fill: " + BLUE + ";" +
               "-fx-font-weight: bold;" +
               "-fx-padding: 12 20;" +
               "-fx-background-radius: 7;" +
               "-fx-border-color: #BFDBFE;" +
               "-fx-border-radius: 7;" +
               "-fx-cursor: hand;";
    }

    private void startMonitoring() {

        monitoringExecutor = Executors.newSingleThreadScheduledExecutor();

        monitoringExecutor.scheduleAtFixedRate(() -> {

            try {

                double cpu = monitor.getCpuUsage();
                double ram = monitor.getRamUsage();
                double battery = monitor.getBatteryPercentage();

                List<ProcessInfo> processes = monitor.getTopProcesses();

                Platform.runLater(() -> {

                    cpuValue.setText(
                            String.format(Locale.US, "%.1f%%", cpu)
                    );

                    ramValue.setText(
                            String.format(Locale.US, "%.1f%%", ram)
                    );

                    if (battery >= 0) {
                        batteryValue.setText(
                                String.format(Locale.US, "%.0f%%", battery)
                        );
                    } else {
                        batteryValue.setText("Not available");
                    }

                    processTable.setItems(
                            FXCollections.observableArrayList(processes)
                    );

                    monitoringStatus.setText("● LIVE MONITORING");
                });

            } catch (Exception exception) {

                Platform.runLater(() -> {
                    monitoringStatus.setText("● MONITORING ERROR");
                    monitoringStatus.setTextFill(Color.web("#DC2626"));
                });

                exception.printStackTrace();
            }

        }, 0, 3, TimeUnit.SECONDS);
    }

    private void runEnergyAwareScheduling() {

        try {

            if (realTimeRadio.isSelected()) {

                currentBatteryLevel = monitor.getBatteryPercentage();

                if (currentBatteryLevel < 0) {

                    showAlert(
                            "Battery Unavailable",
                            "Real-time battery information is not available. Please select Manual Battery Input."
                    );

                    return;
                }

            } else {

                String input = manualBatteryField.getText().trim();

                if (input.isEmpty()) {
                    showAlert(
                            "Invalid Input",
                            "Please enter a battery percentage."
                    );
                    return;
                }

                currentBatteryLevel = Double.parseDouble(input);

                if (currentBatteryLevel < 0 || currentBatteryLevel > 100) {
                    showAlert(
                            "Invalid Battery Level",
                            "Battery percentage must be between 0 and 100."
                    );
                    return;
                }
            }

            List<ProcessResult> results =
                    scheduler.calculateResults(
                            sampleProcesses,
                            currentBatteryLevel
                    );

            schedulingTable.setItems(
                    FXCollections.observableArrayList(results)
            );

            double totalWaiting = 0;
            double totalTurnaround = 0;

            for (ProcessResult result : results) {
                totalWaiting += result.getWaitingTime();
                totalTurnaround += result.getTurnaroundTime();
            }

            double averageWaiting = totalWaiting / results.size();
            double averageTurnaround = totalTurnaround / results.size();

            averageWaitingLabel.setText(
                    String.format(
                            Locale.US,
                            "Average Waiting Time: %.2f",
                            averageWaiting
                    )
            );

            averageTurnaroundLabel.setText(
                    String.format(
                            Locale.US,
                            "Average Turnaround Time: %.2f",
                            averageTurnaround
                    )
            );

            if (currentBatteryLevel <= 20) {

                schedulingModeLabel.setText(
                        "LOW BATTERY MODE: High criticality processes are prioritized"
                );

            } else {

                schedulingModeLabel.setText(
                        "NORMAL MODE: Processes are scheduled by arrival time"
                );
            }

            resultMessageLabel.setText(
                    String.format(
                            Locale.US,
                            "Scheduling completed successfully. Battery level: %.1f%%",
                            currentBatteryLevel
                    )
            );

            schedulingCompleted = true;
            ganttButton.setDisable(false);

        } catch (NumberFormatException exception) {

            showAlert(
                    "Invalid Input",
                    "Please enter a valid number for battery percentage."
            );

        } catch (Exception exception) {

            showAlert(
                    "Scheduling Error",
                    exception.getMessage()
            );

            exception.printStackTrace();
        }
    }

    private void showGanttChart() {

        if (!schedulingCompleted) {

            showAlert(
                    "No Scheduling Results",
                    "Please run Energy-Aware Scheduling first."
            );

            return;
        }

        GanttChart chart = new GanttChart();

        chart.show(
                primaryStage,
                sampleProcesses,
                "Energy-Aware",
                0,
                currentBatteryLevel
        );
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {

        if (monitoringExecutor != null) {
            monitoringExecutor.shutdownNow();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
