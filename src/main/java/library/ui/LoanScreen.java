// Mức: Khó — Chương: 11 — Phụ thuộc: LibraryService.java, LoanRecord.java, LibraryException.java
package library.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import library.model.LoanRecord;
import library.service.LibraryException;
import library.service.LibraryService;

import java.util.Map;

public class LoanScreen {
    private final LibraryService service;

    public LoanScreen(LibraryService service) {
        this.service = service;
    }

    public Pane createContent() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        // 1. Form mượn tài liệu và các nút thao tác
        TextField txtMemberId = new TextField();
        txtMemberId.setPromptText("Mã độc giả");
        txtMemberId.setPrefWidth(140);

        TextField txtDocumentId = new TextField();
        txtDocumentId.setPromptText("Mã tài liệu");
        txtDocumentId.setPrefWidth(140);

        Button btnBorrow = new Button("Mượn tài liệu");
        Button btnReturn = new Button("Trả tài liệu");
        Button btnRefresh = new Button("Làm mới");
        Button btnStats = new Button("Thống kê lượt mượn");

        HBox formBox = new HBox(10,
                new Label("Độc giả:"), txtMemberId,
                new Label("Tài liệu:"), txtDocumentId,
                btnBorrow, btnReturn, btnRefresh, btnStats);
        formBox.setAlignment(Pos.CENTER_LEFT);
        formBox.setPadding(new Insets(0, 0, 10, 0));

        // 2. Bảng danh sách phiếu mượn
        TableView<LoanRecord> tableView = new TableView<>();
        ObservableList<LoanRecord> loanItems = FXCollections.observableArrayList();
        tableView.setItems(loanItems);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableView.setPlaceholder(new Label("Chưa có phiếu mượn"));

        TableColumn<LoanRecord, String> colLoanInfo = new TableColumn<>("Phiếu mượn");
        colLoanInfo.setMinWidth(260);
        colLoanInfo.setPrefWidth(560);
        colLoanInfo.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue() != null ? cellData.getValue().toString() : ""
        ));
        colLoanInfo.setCellFactory(col -> new TableCell<>() {
            private final Tooltip tooltip = new Tooltip();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isEmpty()) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    tooltip.setText(item);
                    setTooltip(tooltip);
                }
            }
        });

        TableColumn<LoanRecord, String> colStatus = new TableColumn<>("Trạng thái");
        colStatus.setMinWidth(90);
        colStatus.setPrefWidth(130);
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue() != null && cellData.getValue().getStatus() != null
                        ? cellData.getValue().getStatus() : ""
        ));

        TableColumn<LoanRecord, String> colFine = new TableColumn<>("Tiền phạt");
        colFine.setMinWidth(100);
        colFine.setPrefWidth(140);
        colFine.setCellValueFactory(cellData -> new SimpleStringProperty(
                formatVnd(cellData.getValue() != null ? cellData.getValue().getFineAmount() : 0)
        ));

        tableView.getColumns().addAll(colLoanInfo, colStatus, colFine);

        // 3. Khu vực hiển thị thống kê quá hạn & tổng tiền phạt
        Label lblOverdueCount = new Label("Số phiếu quá hạn: 0");
        Label lblTotalFines = new Label("Tổng tiền phạt: 0 VNĐ");
        HBox statsBox = new HBox(20, lblOverdueCount, lblTotalFines);
        statsBox.setPadding(new Insets(10, 0, 0, 0));

        // Hàm nội bộ cập nhật bảng và thống kê
        Runnable reloadData = () -> {
            try {
                if (service != null) {
                    loanItems.setAll(service.getAllLoans());
                    int overdueCount = service.getOverdueLoans().size();
                    double totalFines = service.calculateTotalFines();
                    lblOverdueCount.setText("Số phiếu quá hạn: " + overdueCount);
                    lblTotalFines.setText("Tổng tiền phạt: " + formatVnd(totalFines));
                }
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi tải dữ liệu", ex.getMessage());
            }
        };

        // Sự kiện nút Mượn tài liệu
        btnBorrow.setOnAction(e -> {
            try {
                String memberId = txtMemberId.getText().trim();
                String docId = txtDocumentId.getText().trim();
                service.borrowDocument(memberId, docId);
                txtMemberId.clear();
                txtDocumentId.clear();
                reloadData.run();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Mượn tài liệu thành công!");
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Không thể mượn", ex.getMessage());
            }
        });

        // Sự kiện nút Trả tài liệu
        btnReturn.setOnAction(e -> {
            LoanRecord selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "Chưa chọn phiếu", "Vui lòng chọn một phiếu mượn trên bảng!");
                return;
            }
            try {
                double fine = service.returnDocument(selected.getLoanId());
                reloadData.run();
                showAlert(Alert.AlertType.INFORMATION, "Thành công",
                        "Trả tài liệu thành công! Tiền phạt phiếu này: " + formatVnd(fine));
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Không thể trả", ex.getMessage());
            }
        });

        btnRefresh.setOnAction(e -> reloadData.run());

        // Sự kiện nút Thống kê lượt mượn (HashMap)
        btnStats.setOnAction(e -> {
            try {
                Map<String, Integer> stats = service.getBorrowCountByDocument();
                StringBuilder sb = new StringBuilder();
                if (stats.isEmpty()) {
                    sb.append("Chưa có dữ liệu lượt mượn nào.");
                } else {
                    stats.entrySet().stream()
                            .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                            .forEach(entry -> sb.append(entry.getKey())
                                    .append(": ")
                                    .append(entry.getValue())
                                    .append(" lượt\n"));
                }
                TextArea area = new TextArea(sb.toString());
                area.setEditable(false);
                area.setWrapText(true);
                area.setPrefSize(450, 220);

                Alert dialog = new Alert(Alert.AlertType.INFORMATION);
                dialog.setTitle("Thống kê lượt mượn theo tài liệu");
                dialog.setHeaderText("Tổng số đầu tài liệu đã được mượn: " + stats.size());
                dialog.getDialogPane().setContent(area);
                dialog.showAndWait();
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi thống kê", ex.getMessage());
            }
        });

        reloadData.run();

        root.setTop(new VBox(formBox));
        root.setCenter(tableView);
        root.setBottom(statsBox);
        return root;
    }

    private String formatVnd(double amount) {
        return String.format("%,.0f VNĐ", amount);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}