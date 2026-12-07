package library.ui;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.service.LibraryException;
import library.service.LibraryService;

import java.util.List;
import java.util.Map;
import java.util.Objects;

    /**
     * Màn hình Tổng quan (Dashboard) hiển thị KPI và biểu đồ JavaFX từ dữ liệu thật của LibraryService.
     */
    public class DashboardScreen {

        private final LibraryService service;

        private final Label lblDocCount = new Label("0");
        private final Label lblDocNote = new Label("0 bản trong kho");
        private final Label lblMemberCount = new Label("0");
        private final Label lblActiveLoans = new Label("0");
        private final Label lblOverdueLoans = new Label("0");
        private final Label lblTotalFines = new Label("0 VNĐ");
        private VBox overdueCard;

        private final CategoryAxis barXAxis = new CategoryAxis();
        private final NumberAxis barYAxis = new NumberAxis();
        private final BarChart<String, Number> borrowBarChart = new BarChart<>(barXAxis, barYAxis);
        private final PieChart loanStatusPieChart = new PieChart();
        private final TableView<LoanRecord> overdueTable = new TableView<>();

        public DashboardScreen(LibraryService service) {
            this.service = Objects.requireNonNull(service, "LibraryService không được null");
        }

        public Pane createContent() {
            Label heading = new Label("TỔNG QUAN THƯ VIỆN");
            heading.getStyleClass().add("page-title");

            Label subtitle = new Label("Thống kê số liệu thực tế và biểu đồ hoạt động mượn / trả");
            subtitle.getStyleClass().add("page-subtitle");

            VBox titleBox = new VBox(2, heading, subtitle);

            Button refreshButton = new Button("Làm mới số liệu");
            refreshButton.setGraphic(Icons.refresh(15));
            refreshButton.getStyleClass().add("btn-primary");
            refreshButton.setOnAction(e -> {
                refresh();
                if (refreshButton.getScene() != null) {
                    Toast.show(refreshButton.getScene().getWindow(), "Đã làm mới số liệu tổng quan!");
                }
            });

            Region headerSpacer = new Region();
            HBox.setHgrow(headerSpacer, Priority.ALWAYS);

            HBox header = new HBox(12, titleBox, headerSpacer, refreshButton);
            header.setAlignment(Pos.CENTER_LEFT);

            HBox kpiRow = createKpiRow();
            HBox chartsRow = createChartsRow();
            VBox overdueSection = createOverdueSection();

            VBox dashboardBody = new VBox(16, header, kpiRow, chartsRow, overdueSection);
            dashboardBody.setPadding(new Insets(18));
            dashboardBody.getStyleClass().add("content-pane");

            ScrollPane scrollPane = new ScrollPane(dashboardBody);
            scrollPane.setFitToWidth(true);
            scrollPane.getStyleClass().add("dashboard-scroll");

            BorderPane container = new BorderPane(scrollPane);
            container.getStyleClass().add("content-pane");

            refresh();
            return container;
        }

        private HBox createKpiRow() {
            VBox docCard = createKpiCard("TÀI LIỆU", lblDocCount, lblDocNote, "kpi-value-primary", false);
            VBox memberCard = createKpiCard("ĐỘC GIẢ", lblMemberCount, new Label("Thành viên đã đăng ký"), null, false);
            VBox activeCard = createKpiCard("ĐANG MƯỢN", lblActiveLoans, new Label("Phiếu chưa hoàn trả"), null, false);
            overdueCard = createKpiCard("QUÁ HẠN", lblOverdueLoans, new Label("Cần nhắc trả / thu phạt"), "kpi-value-danger", true);
            VBox fineCard = createKpiCard("TỔNG TIỀN PHẠT", lblTotalFines, new Label("Lũy kế toàn bộ phiếu (đã thu & tạm tính)"), "kpi-value-danger", false);

            HBox row = new HBox(12, docCard, memberCard, activeCard, overdueCard, fineCard);
            for (VBox card : List.of(docCard, memberCard, activeCard, overdueCard, fineCard)) {
                card.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(card, Priority.ALWAYS);
            }
            return row;
        }

        private VBox createKpiCard(String title, Label valueLabel, Label noteLabel,
                                   String valueStyleClass, boolean dangerCard) {
            Label titleLbl = new Label(title);
            titleLbl.getStyleClass().add("kpi-title");

            valueLabel.getStyleClass().add("kpi-value");
            if (valueStyleClass != null) {
                valueLabel.getStyleClass().add(valueStyleClass);
            }

            noteLabel.getStyleClass().add("kpi-note");

            titleLbl.setWrapText(true);
            noteLabel.setWrapText(true);

            VBox card = new VBox(6, titleLbl, valueLabel, noteLabel);
            card.getStyleClass().add("kpi-card");
            if (dangerCard) {
                card.getStyleClass().add("kpi-card-danger");
            }
            return card;
        }

        private HBox createChartsRow() {
            // 1. BarChart lượt mượn theo tài liệu
            barXAxis.setLabel("Tài liệu");
            barYAxis.setLabel("Số lượt mượn");
            barYAxis.setAutoRanging(false);
            barYAxis.setLowerBound(0);
            barYAxis.setTickUnit(1);
            barYAxis.setMinorTickVisible(false);

            borrowBarChart.setTitle("Lượt mượn theo tài liệu");
            borrowBarChart.setLegendVisible(false);
            borrowBarChart.setAnimated(false);
            borrowBarChart.setMinHeight(260);
            borrowBarChart.setPrefHeight(280);

            VBox barCard = new VBox(borrowBarChart);
            barCard.getStyleClass().add("chart-card");
            HBox.setHgrow(barCard, Priority.ALWAYS);
            barCard.setMaxWidth(Double.MAX_VALUE);

            // 2. PieChart tình trạng phiếu mượn
            // Trong createChartsRow() của DashboardScreen.java
            loanStatusPieChart.setTitle("Tỷ lệ trạng thái phiếu mượn");
            loanStatusPieChart.setAnimated(false);
            loanStatusPieChart.setLabelsVisible(false);

            loanStatusPieChart.setTitle("Tỷ lệ trạng thái phiếu mượn");
            loanStatusPieChart.setAnimated(false);
            loanStatusPieChart.setLabelsVisible(false);
            loanStatusPieChart.setMinHeight(260);
            loanStatusPieChart.setPrefHeight(280);
            loanStatusPieChart.setMinWidth(320);

            VBox pieCard = new VBox(loanStatusPieChart);
            pieCard.getStyleClass().add("chart-card");
            HBox.setHgrow(pieCard, Priority.ALWAYS);
            pieCard.setMaxWidth(Double.MAX_VALUE);

            return new HBox(12, barCard, pieCard);
        }

        private VBox createOverdueSection() {
            Label sectionTitle = new Label("Phiếu mượn quá hạn cần xử lý (OVERDUE)");
            sectionTitle.getStyleClass().add("section-title");

            overdueTable.setPlaceholder(new Label("Hiện không có phiếu mượn nào bị quá hạn."));
            overdueTable.setPrefHeight(175);
            overdueTable.setMinHeight(140);
            overdueTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

            TableColumn<LoanRecord, Integer> colId = new TableColumn<>("Mã phiếu");
            colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getLoanId()));
            colId.setPrefWidth(80);

            TableColumn<LoanRecord, String> colMember = new TableColumn<>("Độc giả");
            colMember.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                    c.getValue().getBorrower() != null
                            ? c.getValue().getBorrower().getFullName() + " (" + c.getValue().getBorrower().getId() + ")"
                            : "N/A"));
            colMember.setPrefWidth(190);

            TableColumn<LoanRecord, String> colDoc = new TableColumn<>("Tài liệu");
            colDoc.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                    c.getValue().getDocument() != null ? c.getValue().getDocument().getTitle() : "N/A"));
            colDoc.setPrefWidth(220);

            TableColumn<LoanRecord, String> colDue = new TableColumn<>("Hạn trả");
            colDue.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                    c.getValue().getDueDate() != null ? c.getValue().getDueDate().toString() : "N/A"));
            colDue.setPrefWidth(105);

            TableColumn<LoanRecord, String> colStatus = new TableColumn<>("Trạng thái");
            colStatus.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>("OVERDUE"));
            colStatus.setCellFactory(col -> new TableCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        Label badge = new Label(item);
                        badge.getStyleClass().addAll("status-badge", "status-badge-overdue");
                        setGraphic(badge);
                        setText(null);
                    }
                }
            });
            colStatus.setPrefWidth(105);

            TableColumn<LoanRecord, String> colFine = new TableColumn<>("Tiền phạt tạm tính");
            colFine.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                    String.format("%,.0f VNĐ (%d ngày)", c.getValue().getFineAmount(), c.getValue().getOverdueDays())));
            colFine.setPrefWidth(155);

            overdueTable.getColumns().setAll(List.of(colId, colMember, colDoc, colDue, colStatus, colFine));

            VBox section = new VBox(8, sectionTitle, overdueTable);
            section.getStyleClass().add("card");
            section.setPadding(new Insets(14));
            return section;
        }

        /**
         * Tải lại toàn bộ KPI, biểu đồ BarChart / PieChart và bảng quá hạn từ LibraryService.
         */
        public void refresh() {
            try {
                List<Document> docs = service.getAllDocuments();
                List<Member> members = service.getAllMembers();
                List<LoanRecord> allLoans = service.getAllLoans();
                List<LoanRecord> overdueLoans = service.getOverdueLoans();
                double totalFines = service.calculateTotalFines();
                Map<String, Integer> borrowCounts = service.getBorrowCountByDocument();

                int totalCopies = 0;
                int availCopies = 0;
                for (Document doc : docs) {
                    totalCopies += doc.getTotalQty();
                    availCopies += doc.getAvailableQty();
                }

                int onTimeBorrowed = 0;
                int overdueCount = 0;
                int returnedCount = 0;
                for (LoanRecord loan : allLoans) {
                    if (LoanRecord.STATUS_RETURNED.equalsIgnoreCase(loan.getStatus())) {
                        returnedCount++;
                    } else if (loan.isOverdue()) {
                        overdueCount++;
                    } else {
                        onTimeBorrowed++;
                    }
                }

                lblDocCount.setText(String.valueOf(docs.size()));
                lblDocNote.setText("Còn " + availCopies + " / " + totalCopies + " bản trong kho");
                lblMemberCount.setText(String.valueOf(members.size()));
                lblActiveLoans.setText(String.valueOf(onTimeBorrowed + overdueCount));
                lblOverdueLoans.setText(String.valueOf(overdueLoans.size()));
                lblTotalFines.setText(String.format("%,.0f VNĐ", totalFines));

                overdueCard.getStyleClass().remove("kpi-card-danger");
                if (!overdueLoans.isEmpty()) {
                    overdueCard.getStyleClass().add("kpi-card-danger");
                }

                updateBarChart(borrowCounts);
                updatePieChart(onTimeBorrowed, overdueCount, returnedCount);
                overdueTable.getItems().setAll(overdueLoans);
            } catch (LibraryException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Không thể tải dữ liệu tổng quan: " + ex.getMessage());
                alert.setHeaderText(null);
                alert.showAndWait();
            }
        }

        private void updateBarChart(Map<String, Integer> borrowCounts) {
            borrowBarChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Lượt mượn");

            int maxVal = 1;
            for (Map.Entry<String, Integer> entry : borrowCounts.entrySet()) {
                String fullLabel = entry.getKey();
                String shortLabel = fullLabel.contains(" - ")
                        ? fullLabel.substring(0, fullLabel.indexOf(" - "))
                        : (fullLabel.length() > 10 ? fullLabel.substring(0, 10) + "…" : fullLabel);
                int count = entry.getValue() != null ? entry.getValue() : 0;
                if (count > maxVal) {
                    maxVal = count;
                }
                XYChart.Data<String, Number> data = new XYChart.Data<>(shortLabel, count);
                data.setExtraValue(fullLabel);
                series.getData().add(data);
            }

            barYAxis.setUpperBound(maxVal + 1);
            borrowBarChart.getData().add(series);

            for (XYChart.Data<String, Number> data : series.getData()) {
                if (data.getNode() != null) {
                    String fullTitle = String.valueOf(data.getExtraValue());
                    Tooltip.install(data.getNode(), new Tooltip(fullTitle + ": " + data.getYValue() + " lượt mượn"));
                }
            }
        }

        private void updatePieChart(int onTimeBorrowed, int overdueCount, int returnedCount) {
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

            PieChart.Data borrowedSlice = new PieChart.Data("Đang mượn (" + onTimeBorrowed + ")", onTimeBorrowed);
            PieChart.Data overdueSlice = new PieChart.Data("OVERDUE (" + overdueCount + ")", overdueCount);
            PieChart.Data returnedSlice = new PieChart.Data("Đã trả (" + returnedCount + ")", returnedCount);

            if (onTimeBorrowed > 0) pieData.add(borrowedSlice);
            if (overdueCount > 0) pieData.add(overdueSlice);
            if (returnedCount > 0) pieData.add(returnedSlice);

            loanStatusPieChart.setData(pieData);

            if (borrowedSlice.getNode() != null) {
                borrowedSlice.getNode().setStyle("-fx-pie-color: #2563eb;");
            }
            if (overdueSlice.getNode() != null) {
                overdueSlice.getNode().setStyle("-fx-pie-color: #dc2626;");
            }
            if (returnedSlice.getNode() != null) {
                returnedSlice.getNode().setStyle("-fx-pie-color: #059669;");
            }

            Platform.runLater(() -> {
                for (Node node : loanStatusPieChart.lookupAll(".chart-legend-item")) {
                    if (node instanceof Label legendLabel && legendLabel.getGraphic() != null) {
                        String text = legendLabel.getText();
                        if (text.startsWith("Đang mượn")) {
                            legendLabel.getGraphic().setStyle("-fx-background-color: #2563eb;");
                        } else if (text.startsWith("OVERDUE")) {
                            legendLabel.getGraphic().setStyle("-fx-background-color: #dc2626;");
                        } else if (text.startsWith("Đã trả")) {
                            legendLabel.getGraphic().setStyle("-fx-background-color: #059669;");
                        }
                    }
                }
            });
        }
    }
    
