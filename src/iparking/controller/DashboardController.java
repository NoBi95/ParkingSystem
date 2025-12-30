package iparking.controller;

import iparking.util.MongoDBConnection;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import static com.mongodb.client.model.Filters.*;

public class DashboardController {

    @FXML private AnchorPane contentPane;
    @FXML private AnchorPane chartContainer;
    @FXML private BarChart<String, Number> statisticsChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    @FXML private Button btnWeekly;
    @FXML private Button btnMonthly;
    @FXML private Button btnYearly;
    @FXML private HBox filterBox;

    private String currentPeriod = "Monthly";

    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            showDashboardMode();          // default view: chart + filters
            setupFilterButtons();
            loadChartData(currentPeriod); // default: monthly
        });
    }

    // ---------------- VIEW MODES ----------------

    private void showDashboardMode() {
        if (chartContainer != null) {
            chartContainer.setVisible(true);
            chartContainer.setManaged(true);
        }
        if (filterBox != null) {
            filterBox.setVisible(true);
            filterBox.setManaged(true);
        }

        if (contentPane != null) {
            contentPane.setVisible(false);
            contentPane.setManaged(false);
            contentPane.setMouseTransparent(true);
            contentPane.getChildren().clear();
        }
    }

    private void showPageMode(Node node) {
        if (chartContainer != null) {
            chartContainer.setVisible(false);
            chartContainer.setManaged(false);
        }
        if (filterBox != null) {
            filterBox.setVisible(false);
            filterBox.setManaged(false);
        }

        contentPane.setVisible(true);
        contentPane.setManaged(true);
        contentPane.setMouseTransparent(false);
        contentPane.getChildren().setAll(node);

        AnchorPane.setTopAnchor(node, 0.0);
        AnchorPane.setBottomAnchor(node, 0.0);
        AnchorPane.setLeftAnchor(node, 0.0);
        AnchorPane.setRightAnchor(node, 0.0);

        FadeTransition fade = new FadeTransition(Duration.millis(220), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    // ---------------- FILTER BUTTONS ----------------

    private void setupFilterButtons() {
        if (btnWeekly != null) {
            btnWeekly.setOnAction(e -> {
                currentPeriod = "Weekly";
                showDashboardMode();
                loadChartData(currentPeriod);
            });
        }

        if (btnMonthly != null) {
            btnMonthly.setOnAction(e -> {
                currentPeriod = "Monthly";
                showDashboardMode();
                loadChartData(currentPeriod);
            });
        }

        if (btnYearly != null) {
            btnYearly.setOnAction(e -> {
                currentPeriod = "Yearly";
                showDashboardMode();
                loadChartData(currentPeriod);
            });
        }
    }

    // ---------------- NAVIGATION ----------------

    private void loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node node = loader.load();
            showPageMode(node);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("⚠️ Failed to load: " + fxmlPath);
        }
    }

    @FXML private void openUser()          { loadPage("/iparking/views/User.fxml"); }
    @FXML private void openAdmin()         { loadPage("/iparking/views/AdminView.fxml"); }
    @FXML private void openVehicleExpiry() { loadPage("/iparking/views/VehicleView.fxml"); }
    @FXML private void openPenalty()       { loadPage("/iparking/views/PenaltyView.fxml"); }
    @FXML private void openOffense()       { loadPage("/iparking/views/OffenseView.fxml"); }
    @FXML private void openEntry()         { loadPage("/iparking/views/UserActionsView.fxml"); }
    @FXML private void openParkingArea()   { loadPage("/iparking/views/ParkingArea.fxml"); }

    // ---------------- CHART DATA ----------------

    private void loadChartData(String period) {
        if (statisticsChart == null || xAxis == null || yAxis == null) return;

        statisticsChart.getData().clear();

        List<String> labels = getPeriods(period);
        xAxis.setCategories(FXCollections.observableArrayList(labels));

        XYChart.Series<String, Number> studentStaffSeries = new XYChart.Series<>();
        studentStaffSeries.setName("Student/Staff Registrations");

        XYChart.Series<String, Number> visitorSeries = new XYChart.Series<>();
        visitorSeries.setName("Visitor visits");

        XYChart.Series<String, Number> offenseSeries = new XYChart.Series<>();
        offenseSeries.setName("Total Offenses");

        XYChart.Series<String, Number> entrySeries = new XYChart.Series<>();
        entrySeries.setName("Total Entries");

        for (String label : labels) {
            Date[] range = getDateRangeForPeriod(label, period);

            int studentStaff = getStudentAndStaffRegistrations(range[0], range[1]);
            int visitors     = getVisitorVisits(range[0], range[1]);
            int offenses     = getTotalOffenses(range[0], range[1]);
            int entries      = getTotalEntries(range[0], range[1]);

            studentStaffSeries.getData().add(new XYChart.Data<>(label, studentStaff));
            visitorSeries.getData().add(new XYChart.Data<>(label, visitors));
            offenseSeries.getData().add(new XYChart.Data<>(label, offenses));
            entrySeries.getData().add(new XYChart.Data<>(label, entries));
        }

        statisticsChart.getData().addAll(studentStaffSeries, visitorSeries, offenseSeries, entrySeries);

        // ✅ ONLY make Week/Month/Year (x-axis tick labels) WHITE
        Platform.runLater(this::makeXAxisTicksWhite);
    }

    // ✅ Reliable fix: tick labels are painted via tickLabelFill (not CSS)
    private void makeXAxisTicksWhite() {
        if (xAxis == null) return;
        xAxis.setTickLabelFill(Color.WHITE);   // Week 1 / Jul 2025 / etc.
    }

    private List<String> getPeriods(String period) {
        List<String> list = new ArrayList<>();
        LocalDate now = LocalDate.now();

        if ("Weekly".equals(period)) {
            for (int i = 3; i >= 0; i--) list.add("Week " + (4 - i));
        } else if ("Monthly".equals(period)) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
            for (int i = 5; i >= 0; i--) list.add(now.minusMonths(i).format(fmt));
        } else { // Yearly
            int year = now.getYear();
            for (int i = 4; i >= 0; i--) list.add(String.valueOf(year - i));
        }
        return list;
    }

    private Date[] getDateRangeForPeriod(String label, String type) {
        LocalDate start;
        LocalDate end = LocalDate.now();

        if ("Weekly".equals(type)) {
            int weekNum = Integer.parseInt(label.replace("Week ", ""));
            start = end.minusWeeks(4 - weekNum).with(java.time.DayOfWeek.MONDAY);
            end = start.plusDays(6);
        } else if ("Monthly".equals(type)) {
            try {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
                YearMonth ym = YearMonth.parse(label, fmt);
                start = ym.atDay(1);
                end = ym.atEndOfMonth();
            } catch (Exception e) {
                start = LocalDate.now().withDayOfMonth(1);
                end = start.withDayOfMonth(start.lengthOfMonth());
            }
        } else { // Yearly
            int year = Integer.parseInt(label);
            start = LocalDate.of(year, 1, 1);
            end = LocalDate.of(year, 12, 31);
        }

        return new Date[]{
                Date.from(start.atStartOfDay(ZoneId.systemDefault()).toInstant()),
                Date.from(end.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant())
        };
    }

    // ---------------- MONGO QUERIES ----------------

    private int getStudentAndStaffRegistrations(Date start, Date end) {
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();
            MongoCollection<Document> users = db.getCollection("users");

            long count = users.countDocuments(and(
                    or(
                            regex("userType", "^Student$", "i"),
                            regex("userType", "^Staff$", "i")
                    ),
                    gte("createdAt", start),
                    lte("createdAt", end),
                    eq("isActive", 1)
            ));
            return (int) count;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int getVisitorVisits(Date start, Date end) {
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();
            MongoCollection<Document> visitors = db.getCollection("visitorVehicles");

            long count = visitors.countDocuments(and(
                    regex("purpose", "^Visits$", "i"),
                    gte("createdAt", start),
                    lte("createdAt", end)
            ));
            return (int) count;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int getTotalOffenses(Date start, Date end) {
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();
            MongoCollection<Document> offenses = db.getCollection("offenses");

            long count = offenses.countDocuments(and(gte("date", start), lte("date", end)));
            return (int) count;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int getTotalEntries(Date start, Date end) {
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();
            MongoCollection<Document> records = db.getCollection("parkingRecords");

            long count = records.countDocuments(and(gte("entryTime", start), lte("entryTime", end)));
            return (int) count;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ---------------- LOGOUT ----------------

    @FXML
    private void logout(javafx.event.ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/iparking/views/welcomepage.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
