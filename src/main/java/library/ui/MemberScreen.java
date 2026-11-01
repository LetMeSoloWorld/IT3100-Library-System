package library.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import library.model.Member;
import library.service.LibraryException;
import library.service.LibraryService;

public class MemberScreen {
    private final LibraryService service;
    private final ObservableList<Member> rows = FXCollections.observableArrayList();
    private final TableView<Member> table = new TableView<>(rows);

    private final TextField searchField = field("Tên hoặc MSSV", "member-search");
    private final TextField idField = field("Mã độc giả", "member-id");
    private final TextField studentCodeField = field("MSSV", "member-student-code");
    private final TextField nameField = field("Họ và tên", "member-name");
    private final TextField phoneField = field("Số điện thoại", "member-phone");
    private final TextField emailField = field("Email", "member-email");
    private final TextField maxBooksField = field("Hạn mức mượn", "member-max-books");
    private final Label status = new Label();

    public MemberScreen(LibraryService service) {
        this.service = service;
    }

    public Pane createContent() {
        TableColumn<Member, String> idColumn = new TableColumn<>("Mã độc giả");
        idColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getId()));
        TableColumn<Member, String> studentColumn = new TableColumn<>("MSSV");
        studentColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getStudentCode()));
        TableColumn<Member, String> nameColumn = new TableColumn<>("Họ tên");
        nameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getFullName()));
        TableColumn<Member, String> phoneColumn = new TableColumn<>("Số điện thoại");
        phoneColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getPhone()));
        TableColumn<Member, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getEmail()));
        TableColumn<Member, String> maxColumn = new TableColumn<>("Hạn mức");
        maxColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                Integer.toString(cell.getValue().getMaxBooks())));

        table.getColumns().setAll(java.util.List.of(
                idColumn, studentColumn, nameColumn, phoneColumn, emailColumn, maxColumn));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Không có độc giả phù hợp."));
        table.setId("member-table");
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldMember, newMember) -> fillForm(newMember));

        Button search = new Button("Tìm kiếm");
        search.setId("member-search-button");
        search.setOnAction(event -> reloadMembers());
        searchField.setOnAction(event -> reloadMembers());
        Button showAll = new Button("Hiện tất cả");
        showAll.setId("member-show-all");
        showAll.setOnAction(event -> {
            searchField.clear();
            reloadMembers();
        });
        HBox searchBar = new HBox(10, searchField, search, showAll);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.addRow(0, new Label("Mã độc giả *"), idField, new Label("MSSV"), studentCodeField);
        form.addRow(1, new Label("Họ tên *"), nameField, new Label("Số điện thoại"), phoneField);
        form.addRow(2, new Label("Email"), emailField, new Label("Hạn mức *"), maxBooksField);

        Button add = new Button("Thêm");
        add.setId("member-add");
        add.setOnAction(event -> addMember());
        Button update = new Button("Sửa");
        update.setId("member-update");
        update.setOnAction(event -> updateMember());
        Button delete = new Button("Xóa");
        delete.setId("member-delete");
        delete.setOnAction(event -> deleteMember());
        Button clear = new Button("Nhập mới");
        clear.setId("member-new");
        clear.setOnAction(event -> clearForm());

        // Chọn một dòng để sửa/xóa; bấm Nhập mới trước khi thêm người khác.
        add.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNotNull());
        update.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        VBox editor = new VBox(12, form, new HBox(10, add, update, delete, clear), status);
        editor.setPadding(new Insets(15, 0, 0, 0));
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setTop(new VBox(12, new Label("QUẢN LÝ ĐỘC GIẢ"), searchBar));
        root.setCenter(table);
        root.setBottom(editor);
        BorderPane.setMargin(table, new Insets(15, 0, 0, 0));

        clearForm();
        reloadMembers();
        return root;
    }

    public void reloadMembers() {
        try {
            String keyword = searchField.getText().trim();
            rows.setAll(keyword.isEmpty()
                    ? service.getAllMembers() : service.searchMembers(keyword));
            clearForm();
            status.setText("Đang hiển thị " + rows.size() + " độc giả.");
        } catch (LibraryException exception) {
            showError(exception.getMessage());
        }
    }

    private void addMember() {
        try {
            service.addMember(readForm());
            // Hiện lại toàn bộ để thấy cả người mới thêm khi trước đó đang lọc.
            searchField.clear();
            reloadMembers();
        } catch (LibraryException | IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateMember() {
        if (table.getSelectionModel().getSelectedItem() == null) {
            showError("Hãy chọn độc giả cần sửa.");
            return;
        }
        try {
            // Tạo Member mới; chỉ thay dữ liệu trong repository sau khi service chấp nhận.
            service.updateMember(readForm());
            reloadMembers();
        } catch (LibraryException | IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteMember() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Hãy chọn độc giả cần xóa.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Xóa độc giả " + selected.getId() + " — " + selected.getFullName() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            // Service kiểm tra người này có đang mượn sách không trước khi xóa.
            service.deleteMember(selected.getId());
            reloadMembers();
        } catch (LibraryException exception) {
            showError(exception.getMessage());
        }
    }

    private Member readForm() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        if (id.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Mã độc giả và họ tên không được để trống.");
        }
        int maxBooks;
        try {
            maxBooks = Integer.parseInt(maxBooksField.getText().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Hạn mức mượn phải là số nguyên dương.");
        }
        if (maxBooks <= 0) {
            throw new IllegalArgumentException("Hạn mức mượn phải lớn hơn 0.");
        }
        return new Member(id, studentCodeField.getText().trim(), name,
                phoneField.getText().trim(), emailField.getText().trim(), maxBooks);
    }

    private void fillForm(Member member) {
        idField.setEditable(member == null);
        idField.setText(member == null ? "" : member.getId());
        studentCodeField.setText(member == null ? "" : member.getStudentCode());
        nameField.setText(member == null ? "" : member.getFullName());
        phoneField.setText(member == null ? "" : member.getPhone());
        emailField.setText(member == null ? "" : member.getEmail());
        maxBooksField.setText(Integer.toString(
                member == null ? Member.DEFAULT_MAX_BOOKS : member.getMaxBooks()));
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        fillForm(null);
    }

    private static TextField field(String prompt, String id) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setId(id);
        return field;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Không thể thực hiện");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}