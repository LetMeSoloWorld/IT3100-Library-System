// Mức: Khó — Chương: 11 — Phụ thuộc: LibraryService.java, LoanRecord.java, LibraryException.java
package library.ui;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import library.model.LoanRecord;
import library.service.LibraryException;
import library.service.LibraryService;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LoanScreen {
    private static final String FILTER_ALL = "ALL";
    private static final String FILTER_BORROWED = "BORROWED";
    private static final String FILTER_OVERDUE = "OVERDUE";
    private static final String FILTER_RETURNED = "RETURNED";

    private final LibraryService service;
    private String currentFilter = FILTER_ALL;

    public LoanScreen(LibraryService service) {
        this.service = service;
    }

    public Pane createContent() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.getStyleClass().add("content-pane");

        Label heading = new Label("QUẢN LÝ MƯỢN / TRẢ TÀI LIỆU");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label("Lập phiếu mượn, tiếp nhận trả sách và theo dõi các phiếu quá hạn (OVERDUE)");
        subtitle.getStyleClass().add("page-subtitle");

        // 1. Form mượn tài liệu và các nút thao tác
        TextField txtMemberId = new TextField();
        txtMemberId.setPromptText("Mã độc giả (VD: M001)");
        txtMemberId.setPrefWidth(145);

        TextField txtDocumentId = new TextField();
        txtDocumentId.setPromptText("Mã tài liệu (VD: B001)");
        txtDocumentId.setPrefWidth(145);

        Button btnBorrow = new Button("Mượn tài liệu");
        btnBorrow.getStyleClass().add("btn-primary");

        Button btnReturn = new Button("Trả tài liệu");
        btnReturn.getStyleClass().add("btn-success");

        Button btnRefresh = new Button("Làm mới");
        btnRefresh.setGraphic(Icons.refresh(14));

        Button btnFastForward15 = new Button("Tua +15 ngày");
        Button btnExportCsv = new Button("Xuất CSV quá hạn");

        for (Button btn : List.of(btnBorrow, btnReturn, btnRefresh, btnFastForward15, btnExportCsv)) {
            btn.setMinWidth(Region.USE_PREF_SIZE);
        }

        Label lblMember = new Label("Độc giả:");
        lblMember.setMinWidth(Region.USE_PREF_SIZE);
        Label lblDoc = new Label("Tài liệu:");
        lblDoc.setMinWidth(Region.USE_PREF_SIZE);

        HBox formBox = new HBox(10,
                lblMember, txtMemberId,
                lblDoc, txtDocumentId,
                btnBorrow, btnReturn, btnRefresh);
        formBox.setAlignment(Pos.CENTER_LEFT);
        formBox.setPadding(new Insets(12));
        formBox.getStyleClass().add("card");

        // Bộ lọc nhanh trạng thái phiếu mượn + đẩy 2 nút tiện ích sang phải
        Button btnFilterAll = new Button("Tất cả");
        Button btnFilterBorrowed = new Button("Đang mượn");
        Button btnFilterOverdue = new Button("Quá hạn (OVERDUE)");
        Button btnFilterReturned = new Button("Đã trả");
        List<Button> filterButtons = List.of(btnFilterAll, btnFilterBorrowed, btnFilterOverdue, btnFilterReturned);
        for (Button btn : filterButtons) {
            btn.getStyleClass().add("filter-pill");
            btn.setMinWidth(Region.USE_PREF_SIZE);
        }
        btnFilterAll.getStyleClass().add("filter-pill-active");

        Region filterSpacer = new Region();
        HBox.setHgrow(filterSpacer, Priority.ALWAYS);

        HBox filterBox = new HBox(8,
                new Label("Lọc trạng thái:"), btnFilterAll, btnFilterBorrowed, btnFilterOverdue, btnFilterReturned,
                filterSpacer, btnFastForward15, btnExportCsv);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        // 2. Bảng danh sách phiếu mượn
        TableView<LoanRecord> tableView = new TableView<>();
        ObservableList<LoanRecord> loanItems = FXCollections.observableArrayList();
        tableView.setItems(loanItems);
        tableView.setPlaceholder(new Label("Chưa có phiếu mượn nào phù hợp."));
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Tô đỏ toàn bộ dòng nếu phiếu đang mượn bị quá hạn (OVERDUE)
        tableView.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(LoanRecord item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("overdue-row");
                if (!empty && item != null && isActiveOverdue(item)) {
                    getStyleClass().add("overdue-row");
                }
            }
        });

        TableColumn<LoanRecord, Integer> colLoanId = new TableColumn<>("Mã phiếu");
        colLoanId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getLoanId()));
        colLoanId.setPrefWidth(75);

        TableColumn<LoanRecord, String> colMember = new TableColumn<>("Độc giả");
        colMember.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                c.getValue().getBorrower() != null
                        ? c.getValue().getBorrower().getFullName() + " (" + c.getValue().getBorrower().getId() + ")"
                        : "N/A"));
        colMember.setPrefWidth(175);

        TableColumn<LoanRecord, String> colDoc = new TableColumn<>("Tài liệu");
        colDoc.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                c.getValue().getDocument() != null
                        ? c.getValue().getDocument().getId() + " - " + c.getValue().getDocument().getTitle()
                        : "N/A"));
        colDoc.setPrefWidth(210);

        TableColumn<LoanRecord, String> colBorrowDate = new TableColumn<>("Ngày mượn");
        colBorrowDate.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                c.getValue().getBorrowDate() != null ? c.getValue().getBorrowDate().toString() : "N/A"));
        colBorrowDate.setPrefWidth(95);

        TableColumn<LoanRecord, String> colDueDate = new TableColumn<>("Hạn trả");
        colDueDate.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                c.getValue().getDueDate() != null ? c.getValue().getDueDate().toString() : "N/A"));
        colDueDate.setPrefWidth(95);

        TableColumn<LoanRecord, String> colReturnDate = new TableColumn<>("Ngày trả");
        colReturnDate.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                c.getValue().getReturnDate() != null ? c.getValue().getReturnDate().toString() : "-"));
        colReturnDate.setPrefWidth(95);

        TableColumn<LoanRecord, String> colStatus = new TableColumn<>("Trạng thái");
        colStatus.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(resolveDisplayStatus(c.getValue())));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(status);
                    badge.getStyleClass().add("status-badge");
                    if ("OVERDUE".equals(status)) {
                        badge.getStyleClass().add("status-badge-overdue");
                    } else if (LoanRecord.STATUS_RETURNED.equalsIgnoreCase(status)) {
                        badge.getStyleClass().add("status-badge-returned");
                    } else {
                        badge.getStyleClass().add("status-badge-borrowed");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });
        colStatus.setPrefWidth(105);

        TableColumn<LoanRecord, String> colFine = new TableColumn<>("Tiền phạt");
        colFine.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                String.format("%,.0f VNĐ", c.getValue().getFineAmount())));
        colFine.setPrefWidth(110);

        tableView.getColumns().setAll(List.of(
                colLoanId, colMember, colDoc, colBorrowDate, colDueDate, colReturnDate, colStatus, colFine
        ));
        // chỉnh chút kích thước
        colLoanId.setPrefWidth(78);
        colLoanId.setMinWidth(72);

        colMember.setPrefWidth(155);
        colDoc.setPrefWidth(165);

        colBorrowDate.setPrefWidth(98);
        colBorrowDate.setMinWidth(95);

        colDueDate.setPrefWidth(98);
        colDueDate.setMinWidth(95);

        colReturnDate.setPrefWidth(98);
        colReturnDate.setMinWidth(95);

        colStatus.setPrefWidth(112);
        colStatus.setMinWidth(108);

        colFine.setPrefWidth(105);
        colFine.setMinWidth(95);

        // 3. Khu vực hiển thị thống kê quá hạn & tổng tiền phạt
        Label lblTotalCount = new Label("Tổng số phiếu: 0");
        lblTotalCount.getStyleClass().add("status-label");

        Label lblOverdueCount = new Label("Số phiếu quá hạn (OVERDUE): 0");
        lblOverdueCount.getStyleClass().add("kpi-value-danger");
        lblOverdueCount.setStyle("-fx-font-weight: bold;");

        Label lblTotalFines = new Label("Tổng tiền phạt: 0 VNĐ");
        lblTotalFines.setStyle("-fx-font-weight: bold;");

        Region statsSpacer = new Region();
        HBox.setHgrow(statsSpacer, Priority.ALWAYS);

        HBox statsBox = new HBox(18, lblTotalCount, lblOverdueCount, statsSpacer, lblTotalFines);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        statsBox.setPadding(new Insets(10, 14, 10, 14));
        statsBox.getStyleClass().add("card");

        // Hàm nội bộ cập nhật bảng và thống kê
        Runnable reloadData = () -> {
            try {
                if (service != null) {
                    List<LoanRecord> allLoans = service.getAllLoans();
                    List<LoanRecord> filtered = applyFilter(allLoans, currentFilter);
                    loanItems.setAll(filtered);
                    tableView.refresh();

                    int overdueCount = service.getOverdueLoans().size();
                    double totalFines = service.calculateTotalFines();
                    lblTotalCount.setText("Hiển thị " + filtered.size() + " / " + allLoans.size() + " phiếu mượn");
                    lblOverdueCount.setText("Quá hạn (OVERDUE): " + overdueCount + " phiếu");
                    lblTotalFines.setText(String.format("Tổng tiền phạt: %,.0f VNĐ", totalFines));
                }
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi tải dữ liệu", ex.getMessage());
            }
        };

        btnFilterAll.setOnAction(e -> selectFilter(FILTER_ALL, btnFilterAll, filterButtons, reloadData));
        btnFilterBorrowed.setOnAction(e -> selectFilter(FILTER_BORROWED, btnFilterBorrowed, filterButtons, reloadData));
        btnFilterOverdue.setOnAction(e -> selectFilter(FILTER_OVERDUE, btnFilterOverdue, filterButtons, reloadData));
        btnFilterReturned.setOnAction(e -> selectFilter(FILTER_RETURNED, btnFilterReturned, filterButtons, reloadData));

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
                showAlert(Alert.AlertType.ERROR, "Không thể mượn tài liệu", ex.getMessage());
            }
        });

        // Sự kiện nút Trả tài liệu (dựa trên dòng đang chọn ở TableView)
        btnReturn.setOnAction(e -> {
            LoanRecord selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "Chưa chọn phiếu", "Vui lòng chọn một phiếu mượn trên bảng!");
                return;
            }
            try {
                double fine = service.returnDocument(selected.getLoanId());
                reloadData.run();
                String msg = fine > 0
                        ? String.format("Trả tài liệu thành công!\nTiền phạt quá hạn: %,.0f VNĐ", fine)
                        : "Trả tài liệu thành công! Không phát sinh tiền phạt.";
                showAlert(Alert.AlertType.INFORMATION, "Trả tài liệu", msg);
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Không thể trả tài liệu", ex.getMessage());
            }
        });

        btnRefresh.setOnAction(e -> {
            reloadData.run();
            if (root.getScene() != null) {
                Toast.show(root.getScene().getWindow(), "Đã làm mới danh sách phiếu mượn!");
            }
        });

        // Sự kiện Tua nhanh +15 ngày (gọi nghiệp vụ simulateTimeTravel(15) của LibraryService)
        btnFastForward15.setOnAction(e -> {
            try {
                if (service == null) return;
                service.simulateTimeTravel(15);
                reloadData.run();
                showAlert(Alert.AlertType.INFORMATION, "Tua thời gian (+15 ngày)",
                        "Đã tua nhanh thêm 15 ngày!");
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi tua ngày", ex.getMessage());
            }
        });

        // Sự kiện Xuất CSV (chỉ lọc và xuất các phiếu đang quá hạn)
        // Sự kiện Xuất CSV (lấy trực tiếp toàn bộ phiếu đang quá hạn từ Service, không phụ thuộc bộ lọc bảng)
        btnExportCsv.setOnAction(e -> {
            if (service == null) return;

            List<LoanRecord> overdueLoans;
            try {
                overdueLoans = service.getOverdueLoans();
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi tải dữ liệu", ex.getMessage());
                return;
            }

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Lưu danh sách phiếu mượn quá hạn (CSV)");
            fileChooser.setInitialFileName("overdue_loans.csv");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv")
            );

            File file = fileChooser.showSaveDialog(root.getScene() != null ? root.getScene().getWindow() : null);
            if (file == null) return;

            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
                writer.write("\uFEFF");
                writer.write("MaPhieu,MaDocGia,TenDocGia,MaTaiLieu,TenTaiLieu,TrangThai,TienPhat\n");

                int exportedCount = 0;
                for (LoanRecord r : overdueLoans) {
                    if (r == null) continue;

                    String loanId = String.valueOf(r.getLoanId());
                    String memberId = r.getBorrower() != null ? safeCsv(r.getBorrower().getId()) : "";
                    String memberName = r.getBorrower() != null ? safeCsv(r.getBorrower().getFullName()) : "";
                    String docId = r.getDocument() != null ? safeCsv(r.getDocument().getId()) : "";
                    String docTitle = r.getDocument() != null ? safeCsv(r.getDocument().getTitle()) : "";
                    String status = safeCsv(resolveDisplayStatus(r));
                    String fine = String.valueOf(Math.round(r.getFineAmount()));

                    writer.write(loanId + "," + memberId + "," + memberName + ","
                            + docId + "," + docTitle + "," + status + "," + fine + "\n");
                    exportedCount++;
                }

                writer.flush();
                showAlert(Alert.AlertType.INFORMATION, "Xuất CSV thành công",
                        "Đã xuất " + exportedCount + " phiếu quá hạn ra file:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi xuất CSV", "Không thể ghi file: " + ex.getMessage());
            }
        });

        reloadData.run();

        VBox topContainer = new VBox(10, heading, subtitle, formBox, filterBox);
        topContainer.setPadding(new Insets(0, 0, 10, 0));

        VBox bottomContainer = new VBox(statsBox);
        bottomContainer.setPadding(new Insets(10, 0, 0, 0));

        root.setTop(topContainer);
        root.setCenter(tableView);
        root.setBottom(bottomContainer);

        return root;
    }

    private void selectFilter(String filter, Button activeBtn, List<Button> allButtons, Runnable reloadData) {
        currentFilter = filter;
        for (Button btn : allButtons) {
            btn.getStyleClass().remove("filter-pill-active");
        }
        activeBtn.getStyleClass().add("filter-pill-active");
        reloadData.run();
    }

    private List<LoanRecord> applyFilter(List<LoanRecord> allLoans, String filter) {
        if (FILTER_ALL.equals(filter)) {
            return allLoans;
        }
        List<LoanRecord> result = new ArrayList<>();
        for (LoanRecord loan : allLoans) {
            if (FILTER_OVERDUE.equals(filter) && isActiveOverdue(loan)) {
                result.add(loan);
            } else if (FILTER_BORROWED.equals(filter)
                    && LoanRecord.STATUS_BORROWED.equalsIgnoreCase(loan.getStatus())) {
                result.add(loan);
            } else if (FILTER_RETURNED.equals(filter)
                    && LoanRecord.STATUS_RETURNED.equalsIgnoreCase(loan.getStatus())) {
                result.add(loan);
            }
        }
        return result;
    }

    private boolean isActiveOverdue(LoanRecord loan) {
        return loan != null
                && LoanRecord.STATUS_BORROWED.equalsIgnoreCase(loan.getStatus())
                && loan.isOverdue();
    }

    private String resolveDisplayStatus(LoanRecord loan) {
        if (loan == null || loan.getStatus() == null) {
            return "N/A";
        }
        if (isActiveOverdue(loan)) {
            return "OVERDUE";
        }
        return loan.getStatus();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private String safeCsv(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}