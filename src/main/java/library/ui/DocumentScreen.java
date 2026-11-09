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

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public class DocumentScreen extends Application {

    private static LibraryService sharedService;
    private final LibraryService service;

    // Đưa các thành phần giao diện thành thuộc tính của lớp
    // để các hàm xử lý Thêm/Sửa/Xóa có thể sử dụng.
    private final TableView<Document> table = createDocumentTable();

    private final TextField searchField = new TextField();

    private final TextField idField = new TextField();
    private final TextField titleField = new TextField();
    private final TextField authorField = new TextField();
    private final TextField totalQtyField = new TextField("1");

    private final TextField isbnField = new TextField();
    private final TextField categoryField = new TextField();

    private final TextField advisorField = new TextField();
    private final TextField defenseYearField = new TextField();

    private final ComboBox<String> typeBox = new ComboBox<>();

    private final List<TextField> textFields = List.of(
            idField,
            titleField,
            authorField,
            totalQtyField,
            isbnField,
            categoryField,
            advisorField,
            defenseYearField
    );

    public DocumentScreen() {
        service = sharedService != null
                ? sharedService
                : new LibraryService(new InMemoryRepository());
    }

    /**
     * Có thể gọi trước Application.launch()
     * để truyền một service dùng chung.
     */
    public static void setSharedService(LibraryService service) {
        sharedService = Objects.requireNonNull(
                service,
                "LibraryService không được null"
        );
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        Pane documentPane = createDocumentPane();

        root.setTop(createMenuBar(root, documentPane, primaryStage));
        root.setCenter(documentPane);

        Scene scene = new Scene(root, 1100, 720);

        primaryStage.setTitle("Hệ thống quản lý thư viện");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);
        primaryStage.show();
    }

    // ==================== MENU ====================

    private MenuBar createMenuBar(
            BorderPane root,
            Pane documentPane,
            Stage primaryStage
    ) {
        MenuItem exitItem = new MenuItem("Thoát");
        exitItem.setOnAction(event -> primaryStage.close());

        Menu systemMenu = new Menu("Hệ thống");
        systemMenu.getItems().add(exitItem);

        RadioMenuItem documentItem = new RadioMenuItem("Tài liệu");
        RadioMenuItem memberItem = new RadioMenuItem("Độc giả");
        RadioMenuItem loanItem = new RadioMenuItem("Mượn / Trả");

        ToggleGroup navigation = new ToggleGroup();

        for (RadioMenuItem item :
                List.of(documentItem, memberItem, loanItem)) {
            item.setToggleGroup(navigation);
        }

        documentItem.setSelected(true);

        documentItem.setOnAction(event ->
                root.setCenter(documentPane)
        );

        memberItem.setOnAction(event ->
                root.setCenter(createScreen(
                        () -> new MemberScreen(service).createContent(),
                        "Quản lý độc giả"
                ))
        );

        loanItem.setOnAction(event ->
                root.setCenter(createScreen(
                        () -> new LoanScreen(service).createContent(),
                        "Mượn / Trả tài liệu"
                ))
        );

        Menu managementMenu = new Menu("Quản lý");
        managementMenu.getItems().addAll(
                documentItem,
                memberItem,
                loanItem
        );

        return new MenuBar(systemMenu, managementMenu);
    }

    // ==================== MÀN HÌNH TÀI LIỆU ====================

    public Pane createDocumentPane() {
        Label heading = new Label("QUẢN LÝ TÀI LIỆU");
        heading.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        // ---------- Tìm kiếm ----------

        searchField.setPromptText(
                "Tìm theo tên tài liệu hoặc tác giả..."
        );

        Button searchButton = new Button("Tìm kiếm");

        searchButton.setOnAction(event ->
                loadDocuments(searchField.getText())
        );

        // Nhấn Enter trong ô tìm kiếm cũng thực hiện tìm kiếm.
        searchField.setOnAction(event -> searchButton.fire());

        Button reloadButton = new Button("Tải lại");

        reloadButton.setOnAction(event -> {
            searchField.clear();
            loadDocuments("");
        });

        HBox searchBar = new HBox(
                10,
                searchField,
                searchButton,
                reloadButton
        );

        searchBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // ---------- Form thông tin ----------

        typeBox.getItems().setAll("Sách", "Luận văn");
        typeBox.getSelectionModel().selectFirst();
        typeBox.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);

        form.addRow(
                0,
                new Label("Mã tài liệu"), idField,
                new Label("Loại tài liệu"), typeBox
        );

        form.addRow(
                1,
                new Label("Tên tài liệu"), titleField,
                new Label("Tác giả"), authorField
        );

        form.addRow(
                2,
                new Label("Tổng số lượng"), totalQtyField
        );

        form.addRow(
                3,
                new Label("ISBN"), isbnField,
                new Label("Thể loại sách"), categoryField
        );

        form.addRow(
                4,
                new Label("GV hướng dẫn"), advisorField,
                new Label("Năm bảo vệ"), defenseYearField
        );

        for (TextField field : textFields) {
            field.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(field, Priority.ALWAYS);
        }

        // Chọn Luận văn thì khóa các ô riêng của Sách.
        isbnField.disableProperty().bind(
                typeBox.valueProperty().isEqualTo("Luận văn")
        );

        categoryField.disableProperty().bind(
                isbnField.disableProperty()
        );

        // Chọn Sách thì khóa các ô riêng của Luận văn.
        advisorField.disableProperty().bind(
                typeBox.valueProperty().isEqualTo("Sách")
        );

        defenseYearField.disableProperty().bind(
                advisorField.disableProperty()
        );

        // Khi đang chọn tài liệu để sửa:
        // - Không cho đổi mã tài liệu.
        // - Không cho đổi giữa Sách và Luận văn.
        idField.editableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty()
                        .isNull()
        );

        typeBox.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty()
                        .isNotNull()
        );

        // Chọn một dòng trong bảng thì điền thông tin xuống form.
        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldDocument, document) -> {
                    if (document == null) {
                        resetFormFields();
                        return;
                    }

                    showDocumentOnForm(document);
                });

        // ---------- Các nút thao tác ----------

        Button addButton = new Button("Thêm");
        Button editButton = new Button("Sửa");
        Button deleteButton = new Button("Xóa");
        Button clearButton = new Button("Làm mới form");

        // Đang chọn tài liệu thì chỉ sửa/xóa.
        // Muốn thêm tài liệu mới, bấm Làm mới form trước.
        addButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty()
                        .isNotNull()
        );

        // Chưa chọn tài liệu thì không cho sửa/xóa.
        editButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty()
                        .isNull()
        );

        deleteButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty()
                        .isNull()
        );

        addButton.setOnAction(event -> addDocument());
        editButton.setOnAction(event -> editDocument());
        deleteButton.setOnAction(event -> deleteDocument());
        clearButton.setOnAction(event -> clearForm());

        HBox actions = new HBox(
                10,
                addButton,
                editButton,
                deleteButton,
                clearButton
        );

        actions.setAlignment(Pos.CENTER_LEFT);

        // ---------- Ghép bố cục ----------

        Label formHeading = new Label("Thông tin tài liệu");
        formHeading.setStyle(
                "-fx-font-size: 17px; -fx-font-weight: bold;"
        );

        VBox content = new VBox(
                14,
                heading,
                searchBar,
                table,
                formHeading,
                form,
                actions
        );

        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");
        VBox.setVgrow(table, Priority.ALWAYS);

        // Khi mở màn hình, tải toàn bộ tài liệu.
        loadDocuments("");

        return content;
    }

    // ==================== THÊM TÀI LIỆU ====================

    private void addDocument() {
        if (table.getSelectionModel().getSelectedItem() != null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Thêm tài liệu",
                    "Hãy bấm Làm mới form trước khi nhập tài liệu mới."
            );
            return;
        }

        try {
            // null nghĩa là đang tạo tài liệu mới.
            Document document = readDocumentFromForm(null);

            service.addDocument(document);
        } catch (LibraryException exception) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Không thể thêm tài liệu",
                    exception.getMessage()
            );
            return;
        }

        refreshAfterChange("Thêm tài liệu thành công.");
    }

    // ==================== SỬA TÀI LIỆU ====================

    private void editDocument() {
        Document selectedDocument =
                table.getSelectionModel().getSelectedItem();

        if (selectedDocument == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Sửa tài liệu",
                    "Hãy chọn một tài liệu trong bảng để sửa."
            );
            return;
            ;
        }

        try {
            // Tạo đối tượng chứa thông tin mới.
            // Chưa sửa trực tiếp đối tượng đang nằm trong bảng.
            Document updatedDocument =
                    readDocumentFromForm(selectedDocument);

            service.updateDocument(updatedDocument);
        } catch (LibraryException exception) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Không thể sửa tài liệu",
                    exception.getMessage()
            );
            return;
        }

        refreshAfterChange("Cập nhật tài liệu thành công.");
    }

    // ==================== XÓA TÀI LIỆU ====================

    private void deleteDocument() {
        Document selectedDocument =
                table.getSelectionModel().getSelectedItem();

        if (selectedDocument == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Xóa tài liệu",
                    "Hãy chọn một tài liệu trong bảng để xóa."
            );
            return;
        }

        Alert confirmation = createAlert(
                Alert.AlertType.CONFIRMATION,
                "Xác nhận xóa",
                "Bạn có chắc muốn xóa tài liệu:\n"
                        + selectedDocument.getId()
                        + " - "
                        + selectedDocument.getTitle()
                        + "?"
        );

        ButtonType result = confirmation.showAndWait()
                .orElse(ButtonType.CANCEL);

        // Bấm Hủy hoặc đóng hộp thoại thì không xóa.
        if (result != ButtonType.OK) {
            return;
        }

        try {
            // Service kiểm tra và chặn xóa nếu còn người mượn.
            service.deleteDocument(selectedDocument.getId());
        } catch (LibraryException exception) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Không thể xóa tài liệu",
                    exception.getMessage()
            );
            return;
        }

        refreshAfterChange("Xóa tài liệu thành công.");
    }

    // ==================== ĐỌC DỮ LIỆU TỪ FORM ====================

    /**
     * existingDocument == null: thêm tài liệu mới.
     * existingDocument != null: sửa tài liệu đã có.
     */
    private Document readDocumentFromForm(
            Document existingDocument
    ) throws LibraryException {
        // Khi sửa, giữ nguyên mã của tài liệu đã chọn.
        String id = existingDocument == null
                ? idField.getText().trim()
                : existingDocument.getId();

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();

        if (id == null || id.isBlank()) {
            throw new LibraryException(
                    "Mã tài liệu không được để trống."
            );
        }

        if (title.isBlank()) {
            throw new LibraryException(
                    "Tên tài liệu không được để trống."
            );
        }

        int totalQty = readPositiveInteger(
                totalQtyField,
                "Tổng số lượng"
        );

        // Tài liệu mới: toàn bộ số lượng đều đang ở trong kho.
        int availableQty = totalQty;

        if (existingDocument != null) {
            // Ví dụ: tổng cũ 5, còn lại 3 => đang mượn 2.
            int borrowedQty = existingDocument.getTotalQty()
                    - existingDocument.getAvailableQty();

            if (borrowedQty < 0
                    || existingDocument.getAvailableQty() < 0) {
                throw new LibraryException(
                        "Dữ liệu tồn kho hiện tại không hợp lệ."
                );
            }

            // Không thể đặt tổng mới nhỏ hơn số đang được mượn.
            if (totalQty < borrowedQty) {
                throw new LibraryException(
                        "Đang có " + borrowedQty + " bản được mượn. "
                                + "Tổng số lượng không được nhỏ hơn "
                                + borrowedQty + "."
                );
            }

            // Giữ nguyên số bản đang được mượn.
            availableQty = totalQty - borrowedQty;
        }

        String type = typeBox.getValue();

        if ("Sách".equals(type)) {
            return new Book(
                    id,
                    title,
                    author,
                    isbnField.getText().trim(),
                    categoryField.getText().trim(),
                    totalQty,
                    availableQty
            );
        }

        if ("Luận văn".equals(type)) {
            int defenseYear = readPositiveInteger(
                    defenseYearField,
                    "Năm bảo vệ"
            );

            return new Thesis(
                    id,
                    title,
                    author,
                    advisorField.getText().trim(),
                    defenseYear,
                    totalQty,
                    availableQty
            );
        }

        throw new LibraryException(
                "Hãy chọn loại tài liệu là Sách hoặc Luận văn."
        );
    }

    /**
     * Đọc số nguyên dương từ một ô nhập.
     * Ví dụ hợp lệ: 1, 5, 2026.
     * Không hợp lệ: rỗng, abc, 1.5, 0, -2.
     */
    private int readPositiveInteger(
            TextField field,
            String fieldName
    ) throws LibraryException {
        int value;

        try {
            value = Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException exception) {
            throw new LibraryException(
                    fieldName + " phải là số nguyên dương "
                            + "không vượt quá " + Integer.MAX_VALUE + "."
            );
        }

        if (value <= 0) {
            throw new LibraryException(
                    fieldName + " phải lớn hơn 0."
            );
        }

        return value;
    }

    // ==================== HIỂN THỊ VÀ LÀM MỚI FORM ====================

    private void showDocumentOnForm(Document document) {
        idField.setText(document.getId());
        titleField.setText(document.getTitle());
        authorField.setText(document.getAuthor());
        totalQtyField.setText(
                String.valueOf(document.getTotalQty())
        );

        // Xóa thông tin riêng của tài liệu chọn trước đó.
        isbnField.clear();
        categoryField.clear();
        advisorField.clear();
        defenseYearField.clear();

        if (document instanceof Book book) {
            typeBox.setValue("Sách");
            isbnField.setText(book.getIsbn());
            categoryField.setText(book.getCategory());
        } else if (document instanceof Thesis thesis) {
            typeBox.setValue("Luận văn");
            advisorField.setText(thesis.getAdvisor());
            defenseYearField.setText(
                    String.valueOf(thesis.getDefenseYear())
            );
        }
    }

    private void resetFormFields() {
        for (TextField field : textFields) {
            field.clear();
        }

        totalQtyField.setText("1");
        typeBox.getSelectionModel().selectFirst();
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        resetFormFields();
        idField.requestFocus();
    }

    // ==================== TẢI DỮ LIỆU VÀO BẢNG ====================

    private void loadDocuments(String keyword) {
        try {
            List<Document> documents =
                    service.searchDocuments(keyword);

            table.getItems().setAll(documents);
            clearForm();
        } catch (LibraryException exception) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Lỗi tải tài liệu",
                    exception.getMessage()
            );
        }
    }

    /**
     * Gọi sau khi Thêm/Sửa/Xóa đã thành công.
     * Xóa bộ lọc để hiển thị toàn bộ danh sách mới nhất.
     */
    private void refreshAfterChange(String successMessage) {
        searchField.clear();
        clearForm();

        try {
            table.getItems().setAll(service.getAllDocuments());
        } catch (LibraryException exception) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Chưa tải lại được bảng",
                    successMessage
                            + "\nNhưng chưa tải lại được danh sách:\n"
                            + exception.getMessage()
                            + "\nHãy bấm Tải lại."
            );
            return;
        }

        showAlert(
                Alert.AlertType.INFORMATION,
                "Thành công",
                successMessage
        );
    }

    // ==================== TẠO BẢNG ====================

    private TableView<Document> createDocumentTable() {
        TableView<Document> documentTable = new TableView<>();

        documentTable.setPlaceholder(
                new Label("Không có tài liệu để hiển thị.")
        );

        documentTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        documentTable.getColumns().setAll(List.of(
                createColumn(
                        "Mã tài liệu",
                        Document::getId,
                        100
                ),
                createColumn(
                        "Loại",
                        document -> document instanceof Book
                                ? "Sách" : "Luận văn",
                        90
                ),
                createColumn(
                        "Tên tài liệu",
                        Document::getTitle,
                        210
                ),
                createColumn(
                        "Tác giả",
                        Document::getAuthor,
                        150
                ),
                createColumn(
                        "Tổng số",
                        Document::getTotalQty,
                        75
                ),
                createColumn(
                        "Còn lại",
                        Document::getAvailableQty,
                        75
                ),
                createColumn(
                        "Thông tin riêng",
                        Document::getExtraDetails,
                        310
                )
        ));

        return documentTable;
    }

    private <T> TableColumn<Document, T> createColumn(
            String heading,
            Function<Document, T> getter,
            double width
    ) {
        TableColumn<Document, T> column =
                new TableColumn<>(heading);

        column.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(
                        getter.apply(cell.getValue())
                )
        );

        column.setPrefWidth(width);

        return column;
    }

    // ==================== HỘP THOẠI ====================

    private Alert createAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {
        Alert alert = new Alert(type);

        if (table.getScene() != null
                && table.getScene().getWindow() != null) {
            alert.initOwner(table.getScene().getWindow());
        }

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        return alert;
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {
        createAlert(type, title, message).showAndWait();
    }

    // ==================== CÁC MÀN HÌNH KHÁC ====================

    private Pane createScreen(
            Supplier<Pane> screenFactory,
            String heading
    ) {
        try {
            return screenFactory.get();
        } catch (UnsupportedOperationException exception) {
            Label title = new Label(heading);
            title.setStyle(
                    "-fx-font-size: 22px; -fx-font-weight: bold;"
            );

            Label message = new Label(
                    "Màn hình đang được xây dựng."
            );

            VBox placeholder = new VBox(12, title, message);
            placeholder.setAlignment(Pos.CENTER);
            placeholder.setPadding(new Insets(20));

            return placeholder;
        }
    }
}