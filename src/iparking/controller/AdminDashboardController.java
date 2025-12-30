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
import java.util.*;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import static com.mongodb.client.model.Filters.*;

public class AdminDashboardController {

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
            // Start in dashboard mode
            showDashboardMode();

            setupFilterButtons();
            loadChartData(currentPeriod);
        });
    }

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

    private void loadPage(String fxmlPath) {
        try {
            Node node = FXMLLoader.load(getClass().getResource(fxmlPath));
            showPageMode(node);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("⚠️ Failed to load: " + fxmlPath);
        }
    }

    @FXML private void openUser()          { loadPage("/iparking/views/User.fxml"); }
    @FXML private void openOffense()       { loadPage("/iparking/views/OffenseView.fxml"); }
    @FXML private void openVehicleExpiry() { loadPage("/iparking/views/VehicleView.fxml"); }

    // ---------------- CHART DATA ----------------

    private void loadChartData(String period) {
        if (statisticsChart == null || xAxis == null || yAxis == null) return;

        statisticsChart.getData().clear();

        List<String> labels = getPeriods(period);
        xAxis.setCategories(FXCollections.observableArrayList(labels));

        XYChart.Series<String, Number> studentSeries = new XYChart.Series<>();
        studentSeries.setName("Student Registrations");

        XYChart.Series<String, Number> staffSeries = new XYChart.Series<>();
        staffSeries.setName("Staff / Visitor Registrations");

        XYChart.Series<String, Number> offenseSeries = new XYChart.Series<>();
        offenseSeries.setName("Total Offenses");

        XYChart.Series<String, Number> entrySeries = new XYChart.Series<>();
        entrySeries.setName("Total Entries");

        for (String label : labels) {
            Date[] range = getDateRangeForPeriod(label, period);

            int students = getStudentRegistrations(range[0], range[1]);
            int staffVisitors = getStaffAndVisitorRegistrations(range[0], range[1]);
            int offenses = getTotalOffenses(range[0], range[1]);
            int entries = getTotalEntries(range[0], range[1]);

            studentSeries.getData().add(new XYChart.Data<>(label, students));
            staffSeries.getData().add(new XYChart.Data<>(label, staffVisitors));
            offenseSeries.getData().add(new XYChart.Data<>(label, offenses));
            entrySeries.getData().add(new XYChart.Data<>(label, entries));
        }

        statisticsChart.getData().addAll(studentSeries, staffSeries, offenseSeries, entrySeries);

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
        } else {
            int y = now.getYear();
            for (int i = 4; i >= 0; i--) list.add(String.valueOf(y - i));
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
        } else {
            int year = Integer.parseInt(label);
            start = LocalDate.of(year, 1, 1);
            end = LocalDate.of(year, 12, 31);
        }

        return new Date[] {
                Date.from(start.atStartOfDay(ZoneId.systemDefault()).toInstant()),
                Date.from(end.atTime(23,59,59).atZone(ZoneId.systemDefault()).toInstant())
        };
    }

    // ---------------- MONGO QUERIES ----------------

    private int getStudentRegistrations(Date start, Date end) {
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();
            MongoCollection<Document> users = db.getCollection("users");
            return (int) users.countDocuments(and(
                    regex("userType", "^Student$", "i"),
                    gte("createdAt", start),
                    lte("createdAt", end),
                    eq("isActive", 1)
            ));
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }

    private int getStaffAndVisitorRegistrations(Date start, Date end) {
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();

            MongoCollection<Document> users = db.getCollection("users");
            long staffCount = users.countDocuments(and(
                    regex("userType", "^Staff$", "i"),
                    gte("createdAt", start),
                    lte("createdAt", end),
                    eq("isActive", 1)
            ));

            MongoCollection<Document> visitorVehicles = db.getCollection("visitorVehicles");
            long visitorCount = visitorVehicles.countDocuments(and(
                    regex("purpose", "^Visits$", "i"),
                    gte("createdAt", start),
                    lte("createdAt", end)
            ));

            return (int) (staffCount + visitorCount);
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }

    private int getTotalOffenses(Date start, Date end) {
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();
            MongoCollection<Document> offenses = db.getCollection("offenses");
            return (int) offenses.countDocuments(and(gte("date", start), lte("date", end)));
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }

    private int getTotalEntries(Date start, Date end) {
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();
            MongoCollection<Document> records = db.getCollection("parkingRecords");
            return (int) records.countDocuments(and(gte("entryTime", start), lte("entryTime", end)));
        } catch (Exception e) { e.printStackTrace(); return 0; }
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
