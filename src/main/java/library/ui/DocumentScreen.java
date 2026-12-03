package library.ui;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import library.model.Book;
import library.model.Document;
import library.model.Thesis;
import library.repository.InMemoryRepository;
import library.service.LibraryException;
import library.service.LibraryService;

import java.time.Year;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public class DocumentScreen extends Application {

    private static final String TYPE_BOOK = "Sách";
    private static final String TYPE_THESIS = "Luận văn";
    private static final int MIN_DEFENSE_YEAR = 1950;

    private static LibraryService sharedService;
    private final LibraryService service;

    private final TableView<Document> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final Label statusLabel = new Label("Sẵn sàng.");

    private final TextField idField = new TextField();
    private final TextField titleField = new TextField();
    private final TextField authorField = new TextField();
    private final TextField totalQtyField = new TextField("1");
    private final TextField isbnField = new TextField();
    private final TextField categoryField = new TextField();
    private final TextField advisorField = new TextField();
    private final TextField defenseYearField = new TextField();
    private final ComboBox<String> typeBox = new ComboBox<>();

    private final List<TextField> formFields = List.of(
            idField, titleField, authorField, totalQtyField,
            isbnField, categoryField, advisorField, defenseYearField
    );

    private Pane documentPane;

    public DocumentScreen() {
        this(sharedService != null
                ? sharedService
                : new LibraryService(new InMemoryRepository()));
    }

    public DocumentScreen(LibraryService service) {
        this.service = Objects.requireNonNull(service, "LibraryService không được null");
    }

    // Gọi trước launch() nếu muốn dùng service đã được tạo ở nơi khác.
    public static void setSharedService(LibraryService service) {
        sharedService = Objects.requireNonNull(service, "LibraryService không được null");
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setCenter(createDocumentPane());
        root.setTop(createMenuBar(root, stage));

        stage.setTitle("Hệ thống quản lý thư viện");
        stage.setScene(new Scene(root, 1100, 640));
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.centerOnScreen();
        stage.show();
    }

    // ==================== MENU ====================

    private MenuBar createMenuBar(BorderPane root, Stage stage) {
        MenuItem exitItem = new MenuItem("Thoát");
        exitItem.setOnAction(event -> stage.close());
        Menu systemMenu = new Menu("Hệ thống");
        systemMenu.getItems().add(exitItem);

        RadioMenuItem documentItem = new RadioMenuItem("Tài liệu");
        RadioMenuItem memberItem = new RadioMenuItem("Độc giả");
        RadioMenuItem loanItem = new RadioMenuItem("Mượn / Trả");
        ToggleGroup navigation = new ToggleGroup();
        for (RadioMenuItem item : List.of(documentItem, memberItem, loanItem)) {
            item.setToggleGroup(navigation);
        }
        documentItem.setSelected(true); //chọn sẵn mục Tài liệu

        documentItem.setOnAction(event -> {
            root.setCenter(documentPane);
            // Lấy lại tồn kho sau khi chuyển từ màn hình mượn / trả.
            loadDocuments();
        });
        memberItem.setOnAction(event -> root.setCenter(createScreen(
                () -> new MemberScreen(service).createContent(), "Quản lý độc giả"
        ))); //tạo giao diện quản lý độc giả rồi hiển thị ở vùng giữa cửa sổ.
        loanItem.setOnAction(event -> root.setCenter(createScreen(
                () -> new LoanScreen(service).createContent(), "Mượn / Trả tài liệu"
        ))); //Dấu () -> nghĩa là "chưa chạy ngay lúc này", mà chỉ gói lệnh new LoanScreen... lại để truyền vào bên trong hàm createScreen.

        Menu managementMenu = new Menu("Quản lý");
        managementMenu.getItems().addAll(documentItem, memberItem, loanItem);
        return new MenuBar(systemMenu, managementMenu);
    }

    // ==================== BỐ CỤC ====================

    public Pane createDocumentPane() {
        // Không tạo lại bố cục và gắn thêm listener nếu đã gọi hàm này.
        if (documentPane != null) {
            return documentPane;
        }

        Label heading = new Label("QUẢN LÝ TÀI LIỆU");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1e40af;");
        Label hint = new Label("Chọn một dòng để sửa hoặc xóa. Bấm Làm mới form để thêm tài liệu.");//label huong dan
        hint.setWrapText(true); //cho phép chữ trong nhãn hint tự xuống dòng khi không đủ chiều rộng.

        configureTable();//Cấu hình bảng table: tạo các cột mã, loại, tên tài liệu, tác giả, số lượng…
        GridPane form = createForm();//Tạo form nhập thông tin tài liệu. GridPane sắp xếp các nhãn và ô nhập theo hàng, cột.
        HBox actions = createActions();//Tạo các nút Thêm, Sửa, Xóa, Làm mới form. HBox xếp chúng theo chiều ngang.
        statusLabel.setStyle("-fx-text-fill: #1e40af;"); //Đặt màu chữ xanh đậm cho nhãn thông báo trạng thái, chẳng hạn “Thêm tài liệu thành công.”

        VBox content = new VBox(8,
                heading, createSearchBar(), table, hint, form, actions, statusLabel);
        content.setPadding(new Insets(14)); //đặt khoảng đệm bên trong, giữa mép của content và các thành phần nó chứa.
        content.setStyle("-fx-background-color: #f8fafc;");
        VBox.setVgrow(table, Priority.ALWAYS); //cho phép table giãn chiều dọc

        documentPane = content;
        loadDocuments();//phu thuoc vao o tim kiem dang chua gi
        return documentPane;
    }

    private HBox createSearchBar() {
        searchField.setPromptText("Tìm theo tên tài liệu hoặc tác giả...");
        Button searchButton = new Button("Tìm kiếm");
        Button reloadButton = new Button("Tải lại");

        searchButton.setOnAction(event -> loadDocuments());
        searchField.setOnAction(event -> loadDocuments());
        reloadButton.setOnAction(event -> {
            searchField.clear();
            loadDocuments();
        });

        HBox searchBar = new HBox(10, searchField, searchButton, reloadButton);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        return searchBar;
    }

    private GridPane createForm() {
        typeBox.getItems().setAll(TYPE_BOOK, TYPE_THESIS);//“Lấy danh sách lựa chọn của hộp rồi đặt lại thành ‘Sách’ và ‘Luận văn’.”
        typeBox.setValue(TYPE_BOOK);
        typeBox.setMaxWidth(Double.MAX_VALUE);//Cho phép hộp chọn mở rộng chiều ngang theo không gian bố cục cấp cho nó

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(8);
        form.setPadding(new Insets(10));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
        form.addRow(0, new Label("Mã tài liệu"), idField, new Label("Loại tài liệu"), typeBox);
        form.addRow(1, new Label("Tên tài liệu"), titleField, new Label("Tác giả"), authorField);
        form.addRow(2, new Label("Tổng số lượng"), totalQtyField);
        form.addRow(3, new Label("ISBN"), isbnField, new Label("Thể loại sách"), categoryField);
        form.addRow(4, new Label("GV hướng dẫn"), advisorField, new Label("Năm bảo vệ"), defenseYearField);

        for (TextField field : formFields) {
            field.setMaxWidth(Double.MAX_VALUE);// cho phép ô nhập mở rộng theo không gian được cấp.
            GridPane.setHgrow(field, Priority.ALWAYS);
        }
        GridPane.setHgrow(typeBox, Priority.ALWAYS);

        isbnField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo(TYPE_BOOK));//isbnField.disableProperty().bind(true) la khoa isbnField
        categoryField.disableProperty().bind(isbnField.disableProperty());
        advisorField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo(TYPE_THESIS));
        defenseYearField.disableProperty().bind(advisorField.disableProperty());

        // Tự động xóa dữ liệu ở các ô của loại tài liệu không được chọn, cái nào ghi đè được lên thì không cần xóa.
        typeBox.valueProperty().addListener((obs, oldType, newType) -> {// Chạy khi giá trị của typeBox thay đổi
            if (TYPE_BOOK.equals(newType)) {
                advisorField.clear();
                defenseYearField.clear();
            } else if (TYPE_THESIS.equals(newType)) {
                isbnField.clear();
                categoryField.clear();
            }
        });

        // Mã và loại tài liệu được khóa lại khi đang chọn dòng để sửa.
        var hasSelection = table.getSelectionModel().selectedItemProperty().isNotNull();
        idField.disableProperty().bind(hasSelection);
        typeBox.disableProperty().bind(hasSelection);
//Khi chọn tài liệu có sẵn để sửa, chương trình chỉ cho sửa thông tin như tên, tác giả, số lượng… Mã và loại tài liệu được giữ cố định
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldDoc, newDoc) -> {
            //Chương trình chạy addListener(...) để đăng ký đoạn xử lý. JavaFX ghi nhớ đoạn code trong { ... }, chưa chạy phần xử lý đó ngay.
            if (newDoc == null) {
                resetFormFields();// Bỏ chọn → làm mới form
            } else {
                showDocumentOnForm(newDoc);// Chọn tài liệu → đưa thông tin lên form
            }
        });//chọn sách A → JavaFX truyền sách A vào newDoc → chạy showDocumentOnForm(newDoc).
        return form;
    }

    private HBox createActions() {
        Button addButton = new Button("Thêm");
        Button editButton = new Button("Sửa");
        Button deleteButton = new Button("Xóa");
        Button clearButton = new Button("Làm mới form");

        var hasSelection = table.getSelectionModel().selectedItemProperty().isNotNull();
        addButton.disableProperty().bind(hasSelection);
        editButton.disableProperty().bind(hasSelection.not());
        deleteButton.disableProperty().bind(hasSelection.not());

        addButton.setOnAction(event -> addDocument());
        editButton.setOnAction(event -> editDocument());
        deleteButton.setOnAction(event -> deleteDocument());
        clearButton.setOnAction(event -> {
            clearForm();
            idField.requestFocus();
        });

        addButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");
        deleteButton.setStyle("-fx-text-fill: #b91c1c;");
        HBox actions = new HBox(10, addButton, editButton, deleteButton, clearButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    // ==================== THÊM / SỬA / XÓA ====================

    private void addDocument() {
        if (table.getSelectionModel().getSelectedItem() != null) {
            return;
        }
        try {
            service.addDocument(readDocumentFromForm(null));
        } catch (LibraryException exception) {
            showAlert(Alert.AlertType.ERROR, "Không thể thêm tài liệu", exception.getMessage());
            return;
        }
        refreshAfterChange("Thêm tài liệu thành công.");
    }

    private void editDocument() {
        Document selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            service.updateDocument(readDocumentFromForm(selected));
        } catch (LibraryException exception) {
            showAlert(Alert.AlertType.ERROR, "Không thể sửa tài liệu", exception.getMessage());
            return;
        }
        refreshAfterChange("Cập nhật tài liệu thành công.");
    }

    private void deleteDocument() {
        Document selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        Alert confirmation = createAlert(Alert.AlertType.CONFIRMATION, "Xác nhận xóa",
                "Xóa tài liệu " + selected.getId() + " - " + selected.getTitle() + "?");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            service.deleteDocument(selected.getId());
        } catch (LibraryException exception) {
            String msg = exception.getMessage() != null && exception.getMessage().contains("FOREIGN KEY")
                    ? "Không thể xóa tài liệu này vì đã có lịch sử phiếu mượn liên kết trong hệ thống."
                    : exception.getMessage();
            showAlert(Alert.AlertType.ERROR, "Không thể xóa tài liệu", msg);
            return;
        }
        refreshAfterChange("Xóa tài liệu thành công.");
    }

    // ==================== ĐỌC VÀ HIỂN THỊ FORM ====================

    // existing == null: thêm mới; ngược lại: sửa tài liệu đang chọn.
    private Document readDocumentFromForm(Document existing) throws LibraryException {
        String id = existing == null
                ? readRequiredText(idField, "Mã tài liệu")
                : existing.getId();
        String title = readRequiredText(titleField, "Tên tài liệu");
        String author = readRequiredText(authorField, "Tác giả");

        int totalQty = readPositiveInteger(totalQtyField, "Tổng số lượng");
        int availableQty = calculateAvailableQty(existing, totalQty);

        String selectedType = typeBox.getValue();
        if (TYPE_BOOK.equals(selectedType)) {
            String isbn = readRequiredText(isbnField, "ISBN");
            String category = readRequiredText(categoryField, "Thể loại sách");
            return new Book(id, title, author, isbn, category, totalQty, availableQty);
        }
        if (TYPE_THESIS.equals(selectedType)) {
            String advisor = readRequiredText(advisorField, "GV hướng dẫn");
            int defenseYear = readDefenseYear();
            return new Thesis(id, title, author, advisor, defenseYear, totalQty, availableQty);
        }
        throw new LibraryException("Hãy chọn loại tài liệu.");
    }

    private int calculateAvailableQty(Document existing, int newTotalQty) throws LibraryException {
        if (existing == null) {
            return newTotalQty;
        }
        int borrowedQty = existing.getTotalQty() - existing.getAvailableQty();
        if (borrowedQty < 0 || existing.getAvailableQty() < 0) {
            throw new LibraryException("Dữ liệu tồn kho hiện tại không hợp lệ.");
        }
        if (newTotalQty < borrowedQty) {
            throw new LibraryException("Đang có " + borrowedQty
                    + " bản được mượn. Tổng số lượng không được nhỏ hơn số này.");
        }
        return newTotalQty - borrowedQty;
    }

    private String readRequiredText(TextField field, String fieldName) throws LibraryException {
        String value = field.getText() == null ? "" : field.getText().trim();
        if (value.isBlank()) {
            throw new LibraryException(fieldName + " không được để trống.");
        }
        return value;
    }

    private int readPositiveInteger(TextField field, String fieldName) throws LibraryException {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value <= 0) {
                throw new LibraryException(fieldName + " phải lớn hơn 0.");
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new LibraryException(fieldName
                    + " phải là số nguyên dương không vượt quá " + Integer.MAX_VALUE + ".");
        }
    }

    private int readDefenseYear() throws LibraryException {
        int year = readPositiveInteger(defenseYearField, "Năm bảo vệ");
        int maxYear = Year.now().getValue() + 1;
        if (year < MIN_DEFENSE_YEAR || year > maxYear) {
            throw new LibraryException(
                    "Năm bảo vệ phải nằm trong khoảng từ " + MIN_DEFENSE_YEAR + " đến " + maxYear + ".");
        }
        return year;
    }

    private void showDocumentOnForm(Document document) {
        resetFormFields();
        idField.setText(document.getId());
        titleField.setText(document.getTitle());
        authorField.setText(document.getAuthor());
        totalQtyField.setText(String.valueOf(document.getTotalQty()));

        if (document instanceof Book book) {
            typeBox.setValue(TYPE_BOOK);
            isbnField.setText(book.getIsbn());
            categoryField.setText(book.getCategory());
        } else if (document instanceof Thesis thesis) {
            typeBox.setValue(TYPE_THESIS);
            advisorField.setText(thesis.getAdvisor());
            defenseYearField.setText(String.valueOf(thesis.getDefenseYear()));
        }
    }

    private void resetFormFields() {
        for (TextField field : formFields) {
            field.clear();
        }
        totalQtyField.setText("1");
        typeBox.setValue(TYPE_BOOK);
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        resetFormFields();
    }

    // ==================== TẢI DỮ LIỆU ====================

    private void loadDocuments() {
        try {
            List<Document> documents = service.searchDocuments(searchField.getText().trim());
            table.getItems().setAll(documents);
            table.refresh();
            clearForm();
            statusLabel.setText("Hiển thị " + documents.size() + " tài liệu.");
        } catch (LibraryException exception) {
            statusLabel.setText("Chưa tải được danh sách. Hãy bấm Tải lại.");
            showAlert(Alert.AlertType.ERROR, "Lỗi tải tài liệu", exception.getMessage());
        }
    }

    private void refreshAfterChange(String message) {
        searchField.clear();
        clearForm();
        try {
            table.getItems().setAll(service.getAllDocuments());
            table.refresh();
            statusLabel.setText(message + " Tổng cộng: " + table.getItems().size() + " tài liệu.");
        } catch (LibraryException exception) {
            statusLabel.setText(message + " Hãy bấm Tải lại để cập nhật bảng.");
            showAlert(Alert.AlertType.WARNING, "Chưa tải lại được bảng",
                    message + "\nNhưng chưa tải lại được danh sách:\n" + exception.getMessage());
        }
    }

    // ==================== BẢNG VÀ HỘP THOẠI ====================

    private void configureTable() {
        table.setPlaceholder(new Label("Không tìm thấy tài liệu."));
        table.setMinHeight(140);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().setAll(List.of(
                createColumn("Mã tài liệu", Document::getId, 100),
                createColumn("Loại", this::resolveTypeName, 90),
                createColumn("Tên tài liệu", Document::getTitle, 210),
                createColumn("Tác giả", Document::getAuthor, 150),
                createColumn("Tổng số", Document::getTotalQty, 75),
                createColumn("Còn lại", Document::getAvailableQty, 75),
                createColumn("Thông tin riêng", Document::getExtraDetails, 310)
        ));
    }

    private String resolveTypeName(Document doc) {
        if (doc instanceof Book) {
            return TYPE_BOOK;
        }
        if (doc instanceof Thesis) {
            return TYPE_THESIS;
        }
        return doc != null ? doc.getClass().getSimpleName() : "";
    }

    private <T> TableColumn<Document, T> createColumn(
            String heading, Function<Document, T> getter, double width) {
        TableColumn<Document, T> column = new TableColumn<>(heading);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    private Alert createAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        if (table.getScene() != null && table.getScene().getWindow() != null) {
            alert.initOwner(table.getScene().getWindow());
        }
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        createAlert(type, title, message).showAndWait();
    }

    private Pane createScreen(Supplier<Pane> screenFactory, String heading) {
        try {
            return screenFactory.get();
        } catch (UnsupportedOperationException exception) {
            if (!"TODO".equals(exception.getMessage())) {
                throw exception;
            }
            Label title = new Label(heading);
            title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
            VBox placeholder = new VBox(12, title, new Label("Màn hình đang được xây dựng."));
            placeholder.setAlignment(Pos.CENTER);
            placeholder.setPadding(new Insets(20));
            return placeholder;
        }
    }
}