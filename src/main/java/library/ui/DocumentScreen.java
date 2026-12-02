package library.ui;

import javafx.application.Application;
import javafx.application.Platform;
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

import java.net.URL;
import java.time.Year;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public class DocumentScreen extends Application {

    private static final String TYPE_BOOK = "Sách";
    private static final String TYPE_THESIS = "Luận văn";
    private static final int MIN_DEFENSE_YEAR = 1950;
    private static final String SHARED_STYLESHEET = "/library/ui/style.css";

    private static LibraryService sharedService;
    private final LibraryService service;

    private final TableView<Document> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final Label statusLabel = new Label("Sẵn sàng.");
    private final Label headerBreadcrumb = new Label("Thư viện IT3100  /  Tài liệu");
    private final Label headerTitle = new Label("Quản lý tài liệu");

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
        root.getStyleClass().add("app-shell");

        BorderPane workspace = new BorderPane();
        workspace.setTop(createTopHeader());

        root.setLeft(createNavigationSidebar(workspace, stage));
        root.setCenter(workspace);

        Scene scene = new Scene(root, 1200, 700);
        URL cssUrl = DocumentScreen.class.getResource(SHARED_STYLESHEET);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Hệ thống quản lý thư viện - IT3100");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.centerOnScreen();
        stage.show();
    }

    // ==================== KHUNG ĐIỀU HƯỚNG ====================

    private VBox createTopHeader() {
        headerBreadcrumb.getStyleClass().add("top-header-breadcrumb");
        headerTitle.getStyleClass().add("top-header-title");

        VBox header = new VBox(2, headerBreadcrumb, headerTitle);
        header.getStyleClass().add("top-header-bar");
        return header;
    }

    private VBox createNavigationSidebar(BorderPane workspace, Stage stage) {
        Label brandTitle = new Label("IT3100 LIBRARY");
        brandTitle.getStyleClass().add("nav-brand-title");
        Label brandSubtitle = new Label("Quản lý thư viện");
        brandSubtitle.getStyleClass().add("nav-brand-subtitle");

        VBox brandBox = new VBox(2, brandTitle, brandSubtitle);
        brandBox.getStyleClass().add("nav-brand");

        Label navSection = new Label("CHỨC NĂNG CHÍNH");
        navSection.getStyleClass().add("nav-section-label");

        ToggleButton documentButton = createNavButton("Tài liệu");
        ToggleButton memberButton = createNavButton("Độc giả");
        ToggleButton loanButton = createNavButton("Mượn / Trả");

        ToggleGroup navigation = new ToggleGroup();
        for (ToggleButton button : List.of(documentButton, memberButton, loanButton)) {
            button.setToggleGroup(navigation);
        }

        // Giữ nguyên mục đang chọn nếu người dùng bấm lại vào tab hiện tại.
        navigation.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null && oldToggle != null) {
                oldToggle.setSelected(true);
            }
        });

        documentButton.setOnAction(event -> {
            updateHeader("Tài liệu", "Quản lý tài liệu");
            workspace.setCenter(createDocumentPane());
            // Lấy lại tồn kho sau khi chuyển từ màn hình mượn / trả.
            loadDocuments();
        });
        memberButton.setOnAction(event -> {
            updateHeader("Độc giả", "Quản lý độc giả");
            workspace.setCenter(createScreen(
                    () -> new MemberScreen(service).createContent(), "Quản lý độc giả"
            ));
        });
        loanButton.setOnAction(event -> {
            updateHeader("Mượn / Trả", "Mượn / Trả & Thống kê");
            workspace.setCenter(createScreen(
                    () -> new LoanScreen(service).createContent(), "Mượn / Trả tài liệu"
            ));
        });

        // Mặc định mở màn hình Tài liệu ngay khi khởi động.
        documentButton.setSelected(true);
        updateHeader("Tài liệu", "Quản lý tài liệu");
        workspace.setCenter(createDocumentPane());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button exitButton = new Button("Thoát ứng dụng");
        exitButton.getStyleClass().add("nav-exit-button");
        exitButton.setMaxWidth(Double.MAX_VALUE);
        exitButton.setOnAction(event -> {
            stage.close();
            Platform.exit();
        });

        VBox footer = new VBox(exitButton);
        footer.getStyleClass().add("nav-footer");

        VBox sidebar = new VBox(8, brandBox, navSection, documentButton, memberButton, loanButton, spacer, footer);
        sidebar.getStyleClass().add("nav-sidebar");
        return sidebar;
    }

    private ToggleButton createNavButton(String label) {
        ToggleButton button = new ToggleButton(label);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void updateHeader(String breadcrumbLeaf, String title) {
        headerBreadcrumb.setText("Thư viện IT3100  /  " + breadcrumbLeaf);
        headerTitle.setText(title);
    }

    // ==================== BỐ CỤC ====================

    public Pane createDocumentPane() {
        // Không tạo lại bố cục và gắn thêm listener nếu đã gọi hàm này.
        if (documentPane != null) {
            return documentPane;
        }

        Label heading = new Label("QUẢN LÝ TÀI LIỆU");
        heading.getStyleClass().add("page-title");
        Label hint = new Label("Chọn một dòng để sửa hoặc xóa. Bấm Làm mới form để thêm tài liệu.");
        hint.getStyleClass().add("page-hint");
        hint.setWrapText(true);

        configureTable();
        GridPane form = createForm();
        HBox actions = createActions();

        statusLabel.getStyleClass().add("status-label");
        statusLabel.setMaxWidth(Double.MAX_VALUE);

        VBox content = new VBox(12,
                heading, createSearchBar(), table, hint, form, actions, statusLabel);
        content.getStyleClass().add("screen-root");
        VBox.setVgrow(table, Priority.ALWAYS);

        documentPane = content;
        loadDocuments();
        return documentPane;
    }

    private HBox createSearchBar() {
        searchField.setPromptText("Tìm theo tên tài liệu hoặc tác giả...");
        Button searchButton = new Button("Tìm kiếm");
        Button reloadButton = new Button("Tải lại");
        searchButton.getStyleClass().add("btn-primary");
        reloadButton.getStyleClass().add("btn-neutral");

        searchButton.setOnAction(event -> loadDocuments());
        searchField.setOnAction(event -> loadDocuments());
        reloadButton.setOnAction(event -> {
            searchField.clear();
            loadDocuments();
        });

        HBox searchBar = new HBox(10, searchField, searchButton, reloadButton);
        searchBar.getStyleClass().add("search-bar");
        searchBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        return searchBar;
    }

    private GridPane createForm() {
        typeBox.getItems().setAll(TYPE_BOOK, TYPE_THESIS);
        typeBox.setValue(TYPE_BOOK);
        typeBox.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.getStyleClass().add("form-card");
        form.addRow(0, createFormLabel("Mã tài liệu"), idField, createFormLabel("Loại tài liệu"), typeBox);
        form.addRow(1, createFormLabel("Tên tài liệu"), titleField, createFormLabel("Tác giả"), authorField);
        form.addRow(2, createFormLabel("Tổng số lượng"), totalQtyField);
        form.addRow(3, createFormLabel("ISBN"), isbnField, createFormLabel("Thể loại sách"), categoryField);
        form.addRow(4, createFormLabel("GV hướng dẫn"), advisorField, createFormLabel("Năm bảo vệ"), defenseYearField);

        for (TextField field : formFields) {
            field.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(field, Priority.ALWAYS);
        }
        GridPane.setHgrow(typeBox, Priority.ALWAYS);

        isbnField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo(TYPE_BOOK));
        categoryField.disableProperty().bind(isbnField.disableProperty());
        advisorField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo(TYPE_THESIS));
        defenseYearField.disableProperty().bind(advisorField.disableProperty());

        // Tự động xóa dữ liệu ở các ô của loại tài liệu không được chọn, cái nào ghi đè được lên thì không cần xóa.
        typeBox.valueProperty().addListener((obs, oldType, newType) -> {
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

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldDoc, newDoc) -> {
            if (newDoc == null) {
                resetFormFields();
            } else {
                showDocumentOnForm(newDoc);
            }
        });
        return form;
    }

    private Label createFormLabel(String text) {
        Label label = new Label(text);
        label.setMinWidth(Region.USE_PREF_SIZE);
        return label;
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
        clearButton.setOnAction(event -> clearForm());

        addButton.getStyleClass().add("btn-primary");
        editButton.getStyleClass().add("btn-secondary");
        deleteButton.getStyleClass().add("btn-danger");
        clearButton.getStyleClass().add("btn-neutral");

        HBox actions = new HBox(10, addButton, editButton, deleteButton, clearButton);
        actions.getStyleClass().add("actions-bar");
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
            showAlert(Alert.AlertType.ERROR, "Không thể xóa tài liệu", exception.getMessage());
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
        idField.requestFocus();
    }

    // ==================== TẢI DỮ LIỆU ====================

    private void loadDocuments() {
        try {
            List<Document> documents = service.searchDocuments(searchField.getText().trim());
            table.getItems().setAll(documents);
            table.refresh();
            clearForm();
            setStatus("Hiển thị " + documents.size() + " tài liệu.", false);
        } catch (LibraryException exception) {
            setStatus("Chưa tải được danh sách. Hãy bấm Tải lại.", true);
            showAlert(Alert.AlertType.ERROR, "Lỗi tải tài liệu", exception.getMessage());
        }
    }

    private void refreshAfterChange(String message) {
        searchField.clear();
        clearForm();
        try {
            table.getItems().setAll(service.getAllDocuments());
            table.refresh();
            setStatus(message + " Tổng cộng: " + table.getItems().size() + " tài liệu.", false);
        } catch (LibraryException exception) {
            setStatus(message + " Hãy bấm Tải lại để cập nhật bảng.", true);
            showAlert(Alert.AlertType.WARNING, "Chưa tải lại được bảng",
                    message + "\nNhưng chưa tải lại được danh sách:\n" + exception.getMessage());
        }
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        if (isError) {
            if (!statusLabel.getStyleClass().contains("status-label-error")) {
                statusLabel.getStyleClass().add("status-label-error");
            }
        } else {
            statusLabel.getStyleClass().remove("status-label-error");
        }
    }

    // ==================== BẢNG VÀ HỘP THOẠI ====================

    private void configureTable() {
        table.setPlaceholder(new Label("Không tìm thấy tài liệu."));
        table.setMinHeight(150);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().setAll(List.of(
                createColumn("Mã tài liệu", Document::getId, 100, true),
                createColumn("Loại", this::resolveTypeName, 95, true),
                createColumn("Tên tài liệu", Document::getTitle, 210, false),
                createColumn("Tác giả", Document::getAuthor, 150, false),
                createColumn("Tổng số", Document::getTotalQty, 85, true),
                createColumn("Còn lại", Document::getAvailableQty, 85, true),
                createColumn("Thông tin riêng", Document::getExtraDetails, 310, false)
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
            String heading, Function<Document, T> getter, double width, boolean centerAligned) {
        TableColumn<Document, T> column = new TableColumn<>(heading);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue())));
        column.setPrefWidth(width);
        if (centerAligned) {
            column.getStyleClass().add("col-center");
        }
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
            title.getStyleClass().add("page-title");
            Label subtitle = new Label("Màn hình đang được xây dựng.");
            subtitle.getStyleClass().add("page-hint");

            VBox placeholder = new VBox(12, title, subtitle);
            placeholder.getStyleClass().add("screen-root");
            placeholder.setAlignment(Pos.CENTER);
            placeholder.setPadding(new Insets(24));
            return placeholder;
        }
    }
}
