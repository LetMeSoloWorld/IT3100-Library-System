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
    private static final String STYLESHEET_PATH = "/library/ui/style.css";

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
    private DashboardScreen dashboardScreen;
    private Pane dashboardPane;
    private boolean darkMode = false;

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
        root.getStyleClass().add("app-root");

        VBox sidebar = createSidebar(root, stage);
        root.setLeft(sidebar);

        javafx.geometry.Rectangle2D bounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double initWidth = Math.min(1280, bounds.getWidth() * 0.9);
        double initHeight = Math.min(760, bounds.getHeight() * 0.9);

        Scene scene = new Scene(root, initWidth, initHeight);
        URL cssUrl = DocumentScreen.class.getResource(STYLESHEET_PATH);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Hệ thống Quản lý Thư viện");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setMaximized(true);
        stage.show();
    }

    // ==================== SIDEBAR & DARK MODE ====================

    private VBox createSidebar(BorderPane root, Stage stage) {
        Label brandTitle = new Label("Thư viện HUST");
        brandTitle.getStyleClass().add("sidebar-title");

        Label brandSub = new Label("IT3100 • Quản lý Thư viện");
        brandSub.getStyleClass().add("sidebar-subtitle");

        VBox brandText = new VBox(2, brandTitle, brandSub);
        HBox brandBox = new HBox(10, Icons.library(26), brandText);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.getStyleClass().add("sidebar-brand");

        Label navSection = new Label("CHỨC NĂNG");
        navSection.getStyleClass().add("sidebar-section-label");

        Button btnDashboard = createNavButton("Tổng quan", Icons.dashboard(17));
        Button btnDocuments = createNavButton("Tài liệu", Icons.documents(17));
        Button btnMembers = createNavButton("Độc giả", Icons.members(17));
        Button btnLoans = createNavButton("Mượn / Trả", Icons.loans(17));

        List<Button> navButtons = List.of(btnDashboard, btnDocuments, btnMembers, btnLoans);

        btnDashboard.setOnAction(e -> {
            setActiveNav(btnDashboard, navButtons);
            if (dashboardScreen == null) {
                dashboardScreen = new DashboardScreen(service);
                dashboardPane = dashboardScreen.createContent();
            } else {
                dashboardScreen.refresh();
            }
            root.setCenter(dashboardPane);
        });

        btnDocuments.setOnAction(e -> {
            setActiveNav(btnDocuments, navButtons);
            root.setCenter(createDocumentPane());
            loadDocuments();
        });

        btnMembers.setOnAction(e -> {
            setActiveNav(btnMembers, navButtons);
            root.setCenter(createScreen(
                    () -> new MemberScreen(service).createContent(), "Quản lý độc giả"
            ));
        });

        btnLoans.setOnAction(e -> {
            setActiveNav(btnLoans, navButtons);
            root.setCenter(createScreen(
                    () -> new LoanScreen(service).createContent(), "Mượn / Trả tài liệu"
            ));
        });

        VBox navBox = new VBox(4, navSection, btnDashboard, btnDocuments, btnMembers, btnLoans);
        navBox.setPadding(new Insets(10, 10, 10, 10));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnDarkMode = createNavButton("Chế độ tối", Icons.moon(17));
        btnDarkMode.setOnAction(e -> toggleDarkMode(root, btnDarkMode));

        Button btnExit = createNavButton("Thoát", Icons.exit(17));
        btnExit.getStyleClass().add("nav-btn-danger");
        btnExit.setOnAction(e -> stage.close());

        VBox footerBox = new VBox(4, btnDarkMode, btnExit);
        footerBox.getStyleClass().add("sidebar-footer");

        VBox sidebar = new VBox(brandBox, navBox, spacer, footerBox);
        sidebar.getStyleClass().add("sidebar");

        // Mặc định mở màn hình Tổng quan (Dashboard) khi khởi chạy
        btnDashboard.fire();
        return sidebar;
    }

    private Button createNavButton(String text, javafx.scene.Node icon) {
        Button button = new Button(text);
        button.setGraphic(icon);
        button.getStyleClass().add("nav-btn");
        return button;
    }

    private void setActiveNav(Button activeBtn, List<Button> allButtons) {
        for (Button btn : allButtons) {
            btn.getStyleClass().remove("nav-btn-active");
        }
        activeBtn.getStyleClass().add("nav-btn-active");
    }

    private void toggleDarkMode(BorderPane root, Button toggleButton) {
        darkMode = !darkMode;
        if (darkMode) {
            if (!root.getStyleClass().contains("dark")) {
                root.getStyleClass().add("dark");
            }
            toggleButton.setText("Chế độ sáng");
            toggleButton.setGraphic(Icons.sun(17));
        } else {
            root.getStyleClass().remove("dark");
            toggleButton.setText("Chế độ tối");
            toggleButton.setGraphic(Icons.moon(17));
        }
    }

    // ==================== BỐ CỤC TÀI LIỆU ====================

    public Pane createDocumentPane() {
        // Không tạo lại bố cục và gắn thêm listener nếu đã gọi hàm này.
        if (documentPane != null) {
            return documentPane;
        }

        Label heading = new Label("QUẢN LÝ TÀI LIỆU");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label("Tìm kiếm, thêm mới và cập nhật kho Sách / Luận văn của thư viện");
        subtitle.getStyleClass().add("page-subtitle");

        Label hint = new Label("Chọn một dòng để sửa hoặc xóa. Bấm Làm mới form để thêm tài liệu.");
        hint.setWrapText(true);
        hint.getStyleClass().add("hint-label");

        configureTable();
        GridPane form = createForm();
        HBox actions = createActions();
        statusLabel.getStyleClass().add("status-label");

        VBox content = new VBox(10, heading, subtitle, createSearchBar(), table, hint, form, actions, statusLabel);
        content.setPadding(new Insets(16, 18, 14, 18));
        content.getStyleClass().add("content-pane");
        VBox.setVgrow(table, Priority.ALWAYS);

        documentPane = content;
        loadDocuments();
        return documentPane;
    }

    private HBox createSearchBar() {
        searchField.setPromptText("Tìm theo tên tài liệu hoặc tác giả...");
        Button searchButton = new Button("Tìm kiếm");
        searchButton.setGraphic(Icons.search(14));
        searchButton.getStyleClass().add("btn-primary");

        Button reloadButton = new Button("Tải lại");
        reloadButton.setGraphic(Icons.refresh(14));

        searchButton.setOnAction(event -> loadDocuments());
        searchField.setOnAction(event -> loadDocuments());
        reloadButton.setOnAction(event -> {
            searchField.clear();
            loadDocuments();
            if (table.getScene() != null) {
                Toast.show(table.getScene().getWindow(), "Đã làm mới danh sách tài liệu!");
            }
        });

        HBox searchBar = new HBox(10, searchField, searchButton, reloadButton);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        return searchBar;
    }

    private GridPane createForm() {
        typeBox.getItems().setAll(TYPE_BOOK, TYPE_THESIS);
        typeBox.setValue(TYPE_BOOK);
        typeBox.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(8);
        form.setPadding(new Insets(12));
        form.getStyleClass().add("form-card");
        form.addRow(0, new Label("Mã tài liệu"), idField, new Label("Loại tài liệu"), typeBox);
        form.addRow(1, new Label("Tên tài liệu"), titleField, new Label("Tác giả"), authorField);
        form.addRow(2, new Label("Tổng số lượng"), totalQtyField);
        form.addRow(3, new Label("ISBN"), isbnField, new Label("Thể loại sách"), categoryField);
        form.addRow(4, new Label("GV hướng dẫn"), advisorField, new Label("Năm bảo vệ"), defenseYearField);

        for (TextField field : formFields) {
            field.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(field, Priority.ALWAYS);
        }
        GridPane.setHgrow(typeBox, Priority.ALWAYS);

        isbnField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo(TYPE_BOOK));
        categoryField.disableProperty().bind(isbnField.disableProperty());
        advisorField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo(TYPE_THESIS));
        defenseYearField.disableProperty().bind(advisorField.disableProperty());

        typeBox.valueProperty().addListener((obs, oldType, newType) -> {
            if (TYPE_BOOK.equals(newType)) {
                advisorField.clear();
                defenseYearField.clear();
            } else if (TYPE_THESIS.equals(newType)) {
                isbnField.clear();
                categoryField.clear();
            }
        });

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
        deleteButton.getStyleClass().add("btn-danger");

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
            if (table.getScene() != null) {
                Toast.show(table.getScene().getWindow(), message);
            }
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
                createColumn("Mã tài liệu", Document::getId, 90),
                createColumn("Loại", this::resolveTypeName, 85),
                createColumn("Tên tài liệu", Document::getTitle, 195),
                createColumn("Tác giả", Document::getAuthor, 140),
                createColumn("Tổng số", Document::getTotalQty, 70),
                createColumn("Còn lại", Document::getAvailableQty, 70),
                createColumn("Thông tin riêng", Document::getExtraDetails, 240)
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
            title.getStyleClass().add("page-title");
            Label note = new Label("Màn hình đang được xây dựng (chờ hoàn thiện MemberScreen).");
            note.getStyleClass().add("page-subtitle");
            VBox placeholder = new VBox(12, title, note);
            placeholder.setAlignment(Pos.CENTER);
            placeholder.setPadding(new Insets(20));
            placeholder.getStyleClass().add("content-pane");
            return placeholder;
        }
    }
}
