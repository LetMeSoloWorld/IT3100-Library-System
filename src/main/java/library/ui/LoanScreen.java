// Mức: Khó — Chương: 11 — Phụ thuộc: LibraryService.java, LoanRecord.java, LibraryException.java
package library.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import library.service.LibraryException;
import library.model.LoanRecord;
import library.service.LibraryService;

public class LoanScreen {
    private LibraryService service;

    public LoanScreen(LibraryService service) {
        // TODO: Lưu tham chiếu tới đối tượng LibraryService để gọi nghiệp vụ mượn/trả và thống kê.
        this.service = service;
    }

    public Pane createContent() {
        // TODO: Tạo và trả về bố cục bằng code Java thuần gồm form Mượn tài liệu, nút Trả tài liệu,
        // bảng danh sách phiếu mượn TableView<LoanRecord> và khu vực hiển thị thống kê quá hạn / tiền phạt.
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        // 1. Form mượn tài liệu và nút trả tài liệu
        TextField txtMemberId = new TextField();
        txtMemberId.setPromptText("Mã độc giả");

        TextField txtDocumentId = new TextField();
        txtDocumentId.setPromptText("Mã tài liệu");

        Button btnBorrow = new Button("Mượn tài liệu");
        Button btnReturn = new Button("Trả tài liệu");
        Button btnRefresh = new Button("Làm mới");

        HBox formBox = new HBox(10,
                new Label("Độc giả:"), txtMemberId,
                new Label("Tài liệu:"), txtDocumentId,
                btnBorrow, btnReturn, btnRefresh);
        formBox.setPadding(new Insets(0, 0, 10, 0));

        // 2. Bảng danh sách phiếu mượn
        TableView<LoanRecord> tableView = new TableView<>();
        ObservableList<LoanRecord> loanItems = FXCollections.observableArrayList();
        tableView.setItems(loanItems);

        TableColumn<LoanRecord, String> colLoanInfo = new TableColumn<>("Phiếu mượn");
        colLoanInfo.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue() != null ? cellData.getValue().toString() : ""
        ));

        TableColumn<LoanRecord, String> colStatus = new TableColumn<>("Trạng thái");
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue() != null && cellData.getValue().getStatus() != null
                        ? cellData.getValue().getStatus() : ""
        ));

        TableColumn<LoanRecord, Double> colFine = new TableColumn<>("Tiền phạt");
        colFine.setCellValueFactory(cellData -> new SimpleObjectProperty<>(
                cellData.getValue() != null ? cellData.getValue().getFineAmount() : 0.0
        ));

        tableView.getColumns().addAll(colLoanInfo, colStatus, colFine);

        // 3. Khu vực hiển thị thống kê quá hạn & tổng tiền phạt
        Label lblOverdueCount = new Label("Số phiếu quá hạn: 0");
        Label lblTotalFines = new Label("Tổng tiền phạt: 0.0");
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
                    lblTotalFines.setText("Tổng tiền phạt: " + totalFines);
                }
            } catch (LibraryException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                alert.showAndWait();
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
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Mượn tài liệu thành công!");
                alert.showAndWait();
            } catch (LibraryException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                alert.showAndWait();
            }
        });

        // Sự kiện nút Trả tài liệu (dựa trên dòng đang chọn ở TableView)
        btnReturn.setOnAction(e -> {
            LoanRecord selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Vui lòng chọn một phiếu mượn trên bảng!");
                alert.showAndWait();
                return;
            }
            try {
                double fine = service.returnDocument(selected.getLoanId());
                reloadData.run();
                Alert alert = new Alert(Alert.AlertType.INFORMATION,
                        "Trả tài liệu thành công! Tiền phạt phiếu này: " + fine);
                alert.showAndWait();
            } catch (LibraryException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                alert.showAndWait();
            }
        });

        btnRefresh.setOnAction(e -> reloadData.run());

        // Tải dữ liệu ban đầu khi mở màn hình
        reloadData.run();

        VBox topContainer = new VBox(formBox);
        root.setTop(topContainer);
        root.setCenter(tableView);
        root.setBottom(statsBox);

        return root;
    }
}