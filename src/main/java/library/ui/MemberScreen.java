// Mức: Vừa — Chương: 11 — Phụ thuộc: LibraryService.java, Member.java, LibraryException.java
package library.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import library.model.Member;
import library.service.LibraryException;
import library.service.LibraryService;

import java.util.List;
import java.util.Optional;

public class MemberScreen {
    private LibraryService service;

    public MemberScreen(LibraryService service) {
        // TODO: Lưu tham chiếu tới đối tượng LibraryService để gọi các nghiệp vụ độc giả.
        this.service = service;
    }

    public Pane createContent() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.getStyleClass().add("content-pane");

        // Tiêu đề và mô tả phụ (giống DashboardScreen & LoanScreen)
        Label heading = new Label("QUẢN LÝ ĐỘC GIẢ");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label("Quản lý thông tin thành viên, theo dõi điểm tín nhiệm và hạn mức mượn thực tế");
        subtitle.getStyleClass().add("page-subtitle");

        // 1. Tạo danh sách quan sát được (ObservableList) làm nguồn dữ liệu cho TableView
        ObservableList<Member> memberList = FXCollections.observableArrayList();
        TableView<Member> table = new TableView<>(memberList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // 2. Khởi tạo các cột dữ liệu cơ bản của Member
        TableColumn<Member, String> colId = new TableColumn<>("Mã thẻ");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Member, String> colStudentCode = new TableColumn<>("MSSV");
        colStudentCode.setCellValueFactory(new PropertyValueFactory<>("studentCode"));

        TableColumn<Member, String> colFullName = new TableColumn<>("Họ và tên");
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<Member, String> colPhone = new TableColumn<>("Số điện thoại");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Member, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Member, Integer> colMaxBooks = new TableColumn<>("Hạn mức gốc");
        colMaxBooks.setCellValueFactory(new PropertyValueFactory<>("maxBooks"));

        // 3. Cột Điểm tín nhiệm (tính động qua service.calculateReputationScore)
        TableColumn<Member, Integer> colScore = new TableColumn<>("Điểm tín nhiệm");
        colScore.setCellValueFactory(cellData -> {
            try {
                int score = service.calculateReputationScore(cellData.getValue().getId());
                return new SimpleObjectProperty<>(score);
            } catch (LibraryException e) {
                return new SimpleObjectProperty<>(100);
            }
        });

        // 4. Cột Hạng tín nhiệm (tính qua service.getReputationRank và tô màu phân biệt)
        TableColumn<Member, String> colRank = new TableColumn<>("Hạng tín nhiệm");
        colRank.setCellValueFactory(cellData -> {
            try {
                int score = service.calculateReputationScore(cellData.getValue().getId());
                return new SimpleStringProperty(service.getReputationRank(score));
            } catch (LibraryException e) {
                return new SimpleStringProperty("Bình thường");
            }
        });
        colRank.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String rank, boolean empty) {
                super.updateItem(rank, empty);
                if (empty || rank == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(rank);
                    if ("Uy tín".equals(rank)) {
                        setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
                    } else if ("Cảnh cáo".equals(rank)) {
                        setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #1565c0;");
                    }
                }
            }
        });

        table.getColumns().addAll(
                colId, colStudentCode, colFullName, colPhone, colEmail,
                colMaxBooks, colScore, colRank
        );

        // 5. Nhãn hiển thị chi tiết điểm tín nhiệm & hạn mức thực tế (dùng class CSS để tự đổi màu Dark Mode)
        Label lblReputationDetail = new Label("Chọn một độc giả để xem chi tiết điểm tín nhiệm và hạn mức mượn thực tế.");
        lblReputationDetail.getStyleClass().add("status-label");
        lblReputationDetail.setPadding(new Insets(10, 0, 0, 0));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel == null) {
                lblReputationDetail.setText("Chọn một độc giả để xem chi tiết điểm tín nhiệm và hạn mức mượn thực tế.");
                return;
            }
            try {
                int score = service.calculateReputationScore(newSel.getId());
                String rank = service.getReputationRank(score);
                int effectiveMax = service.getEffectiveMaxBooks(newSel);
                String note = score < 80 ? " (Khóa mượn Luận văn)" : "";
                lblReputationDetail.setText(String.format(
                        "Độc giả: %s | Điểm tín nhiệm: %d (%s) | Hạn mức thực tế: %d cuốn%s",
                        newSel.getFullName(), score, rank, effectiveMax, note
                ));
            } catch (LibraryException e) {
                lblReputationDetail.setText("Không thể tải thông tin tín nhiệm: " + e.getMessage());
            }
        });

        // 6. Thanh công cụ phía trên (đồng bộ icon & màu CSS)
        TextField txtSearch = new TextField();
        txtSearch.setPromptText("Nhập mã thẻ, MSSV hoặc tên độc giả...");
        txtSearch.setPrefWidth(200);

        Button btnSearch = new Button("Tìm kiếm");
        btnSearch.setGraphic(Icons.search(14));
        btnSearch.getStyleClass().add("btn-primary");

        Button btnRefresh = new Button("Làm mới");
        btnRefresh.setGraphic(Icons.refresh(14));

        Button btnAdd = new Button("Thêm độc giả");
        btnAdd.getStyleClass().add("btn-success");

        Button btnEdit = new Button("Sửa độc giả");

        Button btnDelete = new Button("Xóa độc giả");
        btnDelete.getStyleClass().add("btn-danger");

        HBox.setHgrow(txtSearch, Priority.ALWAYS);

        for (Button btn : List.of(btnSearch, btnRefresh, btnAdd, btnEdit, btnDelete)) {
            btn.setMinWidth(Region.USE_PREF_SIZE);
        }

        HBox topBar = new HBox(10, txtSearch, btnSearch, btnRefresh, btnAdd, btnEdit, btnDelete);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Bọc Tiêu đề + Mô tả phụ + Thanh nút vào chung 1 VBox để gắn vào vùng Top của BorderPane
        VBox topContainer = new VBox(8, heading, subtitle, topBar);
        topContainer.setPadding(new Insets(0, 0, 12, 0));

        // 7. Hàm tải lại dữ liệu từ Service vào bảng
        Runnable loadData = () -> {
            try {
                memberList.setAll(service.getAllMembers());
                table.refresh();
            } catch (LibraryException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi tải dữ liệu", e.getMessage());
            }
        };

        loadData.run();

        // 8. Xử lý sự kiện Tìm kiếm & Làm mới
        btnSearch.setOnAction(event -> {
            try {
                String keyword = txtSearch.getText();
                memberList.setAll(service.searchMembers(keyword));
            } catch (LibraryException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi tìm kiếm", e.getMessage());
            }
        });

        btnRefresh.setOnAction(event -> {
            txtSearch.clear();
            loadData.run();
            if (table.getScene() != null) {
                Toast.show(table.getScene().getWindow(), "Đã làm mới danh sách độc giả!");
            }
        });

        // 9. Xử lý sự kiện Thêm độc giả
        btnAdd.setOnAction(event -> {
            Member inputMember = showMemberDialog(null);
            if (inputMember != null) {
                try {
                    service.addMember(inputMember);
                    loadData.run();
                    if (table.getScene() != null) {
                        Toast.show(table.getScene().getWindow(), "Thêm độc giả thành công!");
                    }
                } catch (LibraryException e) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi thêm độc giả", e.getMessage());
                }
            }
        });

        // 10. Xử lý sự kiện Sửa độc giả
        btnEdit.setOnAction(event -> {
            Member selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "Chưa chọn độc giả", "Vui lòng chọn một độc giả trên bảng để sửa!");
                return;
            }
            Member updatedMember = showMemberDialog(selected);
            if (updatedMember != null) {
                try {
                    service.updateMember(updatedMember);
                    loadData.run();
                    if (table.getScene() != null) {
                        Toast.show(table.getScene().getWindow(), "Cập nhật độc giả thành công!");
                    }
                } catch (LibraryException e) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi cập nhật", e.getMessage());
                }
            }
        });

        // 11. Xử lý sự kiện Xóa độc giả
        btnDelete.setOnAction(event -> {
            Member selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "Chưa chọn độc giả", "Vui lòng chọn một độc giả trên bảng để xóa!");
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Xác nhận xóa");
            confirm.setHeaderText(null);
            confirm.setContentText("Bạn có chắc muốn xóa độc giả '" + selected.getFullName() + "' (" + selected.getId() + ")?");
            Optional<ButtonType> result = confirm.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    service.deleteMember(selected.getId());
                    loadData.run();
                    if (table.getScene() != null) {
                        Toast.show(table.getScene().getWindow(), "Xóa độc giả thành công!");
                    }
                } catch (LibraryException e) {
                    String msg = e.getMessage() != null && e.getMessage().contains("FOREIGN KEY")
                            ? "Không thể xóa độc giả này vì đã có lịch sử phiếu mượn liên kết trong hệ thống."
                            : e.getMessage();
                    showAlert(Alert.AlertType.ERROR, "Không thể xóa", msg);
                }
            }
        });

        // 12. Gắn các thành phần vào BorderPane (thay topBar bằng topContainer)
        root.setTop(topContainer);
        root.setCenter(table);
        root.setBottom(lblReputationDetail);

        return root;
    }

    // Hàm hỗ trợ mở hộp thoại nhập liệu (dùng chung cho Thêm mới và Cập nhật)
    private Member showMemberDialog(Member existingMember) {
        Dialog<Member> dialog = new Dialog<>();
        dialog.setTitle(existingMember == null ? "Thêm độc giả mới" : "Cập nhật độc giả");
        dialog.setHeaderText(null);

        ButtonType saveButtonType = new ButtonType("Lưu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField txtId = new TextField();
        TextField txtStudentCode = new TextField();
        TextField txtFullName = new TextField();
        TextField txtPhone = new TextField();
        TextField txtEmail = new TextField();
        TextField txtMaxBooks = new TextField(String.valueOf(Member.DEFAULT_MAX_BOOKS));

        if (existingMember != null) {
            txtId.setText(existingMember.getId() != null ? existingMember.getId() : "");
            txtId.setDisable(true);
            txtStudentCode.setText(existingMember.getStudentCode() != null ? existingMember.getStudentCode() : "");
            txtFullName.setText(existingMember.getFullName() != null ? existingMember.getFullName() : "");
            txtPhone.setText(existingMember.getPhone() != null ? existingMember.getPhone() : "");
            txtEmail.setText(existingMember.getEmail() != null ? existingMember.getEmail() : "");
            txtMaxBooks.setText(String.valueOf(existingMember.getMaxBooks()));
        } // nếu một độc giả trong SQLite có cột tùy chọn (studentCode, phone, email) bị NULL, gọi txtPhone.setText(null) rồi bấm Lưu ngay mà không gõ lại
        // có thể làm txtPhone.getText().trim() ném NullPointerException.

        grid.addRow(0, new Label("Mã thẻ (*):"), txtId);
        grid.addRow(1, new Label("MSSV:"), txtStudentCode);
        grid.addRow(2, new Label("Họ và tên (*):"), txtFullName);
        grid.addRow(3, new Label("Số điện thoại:"), txtPhone);
        grid.addRow(4, new Label("Email:"), txtEmail);
        grid.addRow(5, new Label("Hạn mức mượn:"), txtMaxBooks);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String fullName = txtFullName.getText().trim();
                if (fullName.isEmpty()) {
                    showAlert(Alert.AlertType.ERROR, "Dữ liệu không hợp lệ", "Họ và tên độc giả không được để trống!");
                    return null;
                }
                int maxBooks = Member.DEFAULT_MAX_BOOKS;
                try {
                    String maxText = txtMaxBooks.getText().trim();
                    if (!maxText.isEmpty()) {
                        maxBooks = Integer.parseInt(maxText);
                    }
                    if (maxBooks <= 0) {
                        showAlert(Alert.AlertType.ERROR, "Dữ liệu không hợp lệ", "Hạn mức mượn phải lớn hơn 0!");
                        return null;
                    }
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Dữ liệu không hợp lệ", "Hạn mức mượn phải là số nguyên!");
                    return null;
                }
                return new Member(
                        txtId.getText().trim(),
                        txtStudentCode.getText().trim(),
                        fullName,
                        txtPhone.getText().trim(),
                        txtEmail.getText().trim(),
                        maxBooks
                );
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    // Hàm hỗ trợ hiển thị thông báo Alert khi có lỗi hoặc cảnh báo
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}