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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import library.model.*;
import library.service.LibraryException;
import library.service.LibraryService;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class LoanScreen {
    private final LibraryService service;

    public LoanScreen(LibraryService service) {
        this.service = service;
    }

    public Pane createContent() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        // 1. Thanh nhập liệu và nút thao tác (đồng bộ phong cách với MemberScreen)
        TextField txtMemberId = new TextField();
        txtMemberId.setPromptText("Nhập mã độc giả (VD: M01)");
        txtMemberId.setPrefWidth(180);

        TextField txtDocumentId = new TextField();
        txtDocumentId.setPromptText("Nhập mã tài liệu (VD: B01)");
        txtDocumentId.setPrefWidth(180);

        Button btnBorrow = new Button("Mượn tài liệu");
        Button btnReturn = new Button("Trả tài liệu");
        Button btnRefresh = new Button("Làm mới");
        Button btnStats = new Button("Thống kê lượt mượn");
        Button btnSeedData = new Button("Bơm dữ liệu mẫu");
        Button btnFastForward15 = new Button("Tua +15 ngày");
        Button btnExportCsv = new Button("Xuất CSV");

        HBox formBox = new HBox(10,
                new Label("Độc giả:"), txtMemberId,
                new Label("Tài liệu:"), txtDocumentId,
                btnBorrow, btnReturn, btnRefresh, btnStats);
        formBox.setAlignment(Pos.CENTER_LEFT);
        formBox.setPadding(new Insets(0, 0, 15, 0));

        // 2. Bảng danh sách phiếu mượn (Tách 5 cột rõ ràng, không dùng toString() gây lặp)
        TableView<LoanRecord> tableView = new TableView<>();
        ObservableList<LoanRecord> loanItems = FXCollections.observableArrayList();
        tableView.setItems(loanItems);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableView.setPlaceholder(new Label("Chưa có phiếu mượn nào."));

        TableColumn<LoanRecord, String> colId = new TableColumn<>("Mã phiếu");
        colId.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue() != null ? "#" + cell.getValue().getLoanId() : ""
        ));

        TableColumn<LoanRecord, String> colMember = new TableColumn<>("Độc giả");
        colMember.setCellValueFactory(cell -> {
            LoanRecord r = cell.getValue();
            if (r == null || r.getBorrower() == null) return new SimpleStringProperty("");
            return new SimpleStringProperty(r.getBorrower().getFullName() + " (" + r.getBorrower().getId() + ")");
        });

        TableColumn<LoanRecord, String> colDocument = new TableColumn<>("Tài liệu mượn");
        colDocument.setCellValueFactory(cell -> {
            LoanRecord r = cell.getValue();
            if (r == null || r.getDocument() == null) return new SimpleStringProperty("");
            return new SimpleStringProperty("[" + r.getDocument().getId() + "] " + r.getDocument().getTitle());
        });

        TableColumn<LoanRecord, String> colStatus = new TableColumn<>("Trạng thái");
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue() != null && cell.getValue().getStatus() != null
                        ? cell.getValue().getStatus() : ""
        ));

        TableColumn<LoanRecord, String> colFine = new TableColumn<>("Tiền phạt");
        colFine.setCellValueFactory(cell -> new SimpleStringProperty(
                formatVnd(cell.getValue() != null ? cell.getValue().getFineAmount() : 0)
        ));

        tableView.getColumns().addAll(colId, colMember, colDocument, colStatus, colFine);

        // 3. Thanh thống kê phía dưới
        Label lblOverdueCount = new Label("Số phiếu quá hạn: 0");
        Label lblTotalFines = new Label("Tổng tiền phạt: 0 VNĐ");
        HBox statsBox = new HBox(25, lblOverdueCount, lblTotalFines);
        statsBox.setPadding(new Insets(12, 0, 0, 0));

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

        // Sự kiện Mượn tài liệu
        btnBorrow.setOnAction(e -> {
            String memberId = txtMemberId.getText().trim();
            String docId = txtDocumentId.getText().trim();
            if (memberId.isEmpty() || docId.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng nhập đầy đủ Mã độc giả và Mã tài liệu!");
                return;
            }
            try {
                service.borrowDocument(memberId, docId);
                txtMemberId.clear();
                txtDocumentId.clear();
                reloadData.run();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Mượn tài liệu thành công!");
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Không thể mượn", ex.getMessage());
            }
        });

        // Sự kiện Trả tài liệu
        btnReturn.setOnAction(e -> {
            LoanRecord selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "Chưa chọn phiếu", "Vui lòng chọn một phiếu mượn trên bảng để trả!");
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

        btnRefresh.setOnAction(e -> {
            txtMemberId.clear();
            txtDocumentId.clear();
            reloadData.run();
        });

        // Sự kiện Thống kê lượt mượn (HashMap)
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
                area.setPrefSize(460, 220);

                Alert dialog = new Alert(Alert.AlertType.INFORMATION);
                dialog.setTitle("Thống kê lượt mượn theo tài liệu");
                dialog.setHeaderText("Tổng số đầu tài liệu đã được mượn: " + stats.size());
                dialog.getDialogPane().setContent(area);
                dialog.showAndWait();
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi thống kê", ex.getMessage());
            }
        });

        // Sự kiện Bơm dữ liệu mẫu
        btnSeedData.setOnAction(e -> {
            if (service == null) return;
            int addedMembers = 0;
            int addedDocs = 0;
            int createdLoans = 0;

            Member[] sampleMembers = {
                    new Member("M01", "20230001", "Nguyen Van An", "0901000001", "an.nv@sis.hust.edu.vn", 3),
                    new Member("M02", "20230002", "Tran Thi Binh", "0901000002", "binh.tt@sis.hust.edu.vn", 3),
                    new Member("M03", "20230003", "Le Minh Cuong", "0901000003", "cuong.lm@sis.hust.edu.vn", 2)
            };
            for (Member m : sampleMembers) {
                try {
                    service.addMember(m);
                    addedMembers++;
                } catch (LibraryException ignored) {
                }
            }

            Document[] sampleDocs = {
                    new Book("B01", "Lập trình Hướng đối tượng Java", "Trịnh Thành Trung", "978-604-1", "CNTT", 5, 4),
                    new Book("B02", "Cấu trúc dữ liệu và Giải thuật", "Đỗ Trung Tuấn", "978-604-2", "CNTT", 3, 3),
                    new Book("B03", "Giải tích 1", "Nguyễn Đình Trí", "978-604-3", "Toán học", 6, 6),
                    new Thesis("T01", "Nghiên cứu hệ thống gợi ý sách", "Nguyễn Minh Hiếu", "TS. Lê Văn A", 2025, 2, 1),
            };
            for (Document d : sampleDocs) {
                try {
                    service.addDocument(d);
                    addedDocs++;
                } catch (LibraryException ignored) {
                }
            }

            String[][] sampleLoans = {
                    {"M01", "B01"},
                    {"M02", "B02"}
            };
            for (String[] pair : sampleLoans) {
                try {
                    service.borrowDocument(pair[0], pair[1]);
                    createdLoans++;
                } catch (LibraryException ignored) {
                }
            }

            reloadData.run();
            showAlert(Alert.AlertType.INFORMATION, "Dữ liệu mẫu",
                    "Đã thêm " + addedMembers + " độc giả, " + addedDocs + " tài liệu, " + createdLoans + " phiếu mượn mẫu.");
        });

        // Sự kiện Tua nhanh +15 ngày
        btnFastForward15.setOnAction(e -> {
            try {
                if (service == null) return;
                int updatedCount = 0;
                for (LoanRecord loan : service.getAllLoans()) {
                    if (loan != null
                            && LoanRecord.STATUS_BORROWED.equalsIgnoreCase(loan.getStatus())
                            && loan.getDueDate() != null) {
                        loan.setDueDate(loan.getDueDate().minusDays(15));
                        updatedCount++;
                    }
                }
                reloadData.run();
                showAlert(Alert.AlertType.INFORMATION, "Tua thời gian (+15 ngày)",
                        "Đã lùi hạn trả thêm 15 ngày cho " + updatedCount + " phiếu đang mượn.");
            } catch (LibraryException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi tua ngày", ex.getMessage());
            }
        });

        // Sự kiện Xuất CSV
        btnExportCsv.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Lưu danh sách phiếu mượn (CSV)");
            fileChooser.setInitialFileName("loans_export.csv");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv")
            );

            File file = fileChooser.showSaveDialog(root.getScene() != null ? root.getScene().getWindow() : null);
            if (file == null) return;

            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
                writer.write("\uFEFF");
                writer.write("MaPhieu,MaDocGia,TenDocGia,MaTaiLieu,TenTaiLieu,TrangThai,TienPhat\n");

                for (LoanRecord r : loanItems) {
                    if (r == null) continue;
                    String loanId = String.valueOf(r.getLoanId());
                    String memberId = r.getBorrower() != null ? safeCsv(r.getBorrower().getId()) : "";
                    String memberName = r.getBorrower() != null ? safeCsv(r.getBorrower().getFullName()) : "";
                    String docId = r.getDocument() != null ? safeCsv(r.getDocument().getId()) : "";
                    String docTitle = r.getDocument() != null ? safeCsv(r.getDocument().getTitle()) : "";
                    String status = safeCsv(r.getStatus());
                    String fine = String.valueOf(r.getFineAmount());

                    writer.write(loanId + "," + memberId + "," + memberName + ","
                            + docId + "," + docTitle + "," + status + "," + fine + "\n");
                }

                writer.flush();
                showAlert(Alert.AlertType.INFORMATION, "Xuất CSV thành công",
                        "Đã lưu file tại:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "Lỗi xuất CSV", "Không thể ghi file: " + ex.getMessage());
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

    private String safeCsv(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}