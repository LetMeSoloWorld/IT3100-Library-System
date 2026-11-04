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

    public DocumentScreen() {
        service = sharedService != null
                ? sharedService
                : new LibraryService(new InMemoryRepository());
    }

    /**
     * Gọi trước Application.launch() để truyền service dùng chung.
     */
    public static void setSharedService(LibraryService service) {
        sharedService = Objects.requireNonNull(
                service, "LibraryService không được null"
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
                documentItem, memberItem, loanItem
        );

        return new MenuBar(systemMenu, managementMenu);
    }

    public Pane createDocumentPane() {
        Label heading = new Label("QUẢN LÝ TÀI LIỆU");
        heading.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        // ==================== BẢNG TÀI LIỆU ====================

        TableView<Document> table = createDocumentTable();

        // ==================== TÌM KIẾM ====================

        TextField searchField = new TextField();
        searchField.setPromptText(
                "Tìm theo tên tài liệu hoặc tác giả..."
        );

        Button searchButton = new Button("Tìm kiếm");
        searchButton.setStyle(
                "-fx-background-color: #0b72e7;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
        );

        searchButton.setOnAction(event ->
                loadDocuments(table, searchField.getText())
        );

        searchField.setOnAction(event -> searchButton.fire());

        Button reloadButton = new Button("Tải lại");
        reloadButton.setOnAction(event -> {
            searchField.clear();
            loadDocuments(table, "");
        });

        HBox searchBar = new HBox(
                10, searchField, searchButton, reloadButton
        );
        searchBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // ==================== FORM THÔNG TIN ====================

        TextField idField = new TextField();
        TextField titleField = new TextField();
        TextField authorField = new TextField();
        TextField totalQtyField = new TextField("1");

        TextField isbnField = new TextField();
        TextField categoryField = new TextField();

        TextField advisorField = new TextField();
        TextField defenseYearField = new TextField();

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Sách", "Luận văn");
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

        List<TextField> textFields = List.of(
                idField,
                titleField,
                authorField,
                totalQtyField,
                isbnField,
                categoryField,
                advisorField,
                defenseYearField
        );

        for (TextField field : textFields) {
            field.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(field, Priority.ALWAYS);
        }

        // Chỉ mở các trường phù hợp với loại tài liệu.
        isbnField.disableProperty().bind(
                typeBox.valueProperty().isEqualTo("Luận văn")
        );
        categoryField.disableProperty().bind(
                isbnField.disableProperty()
        );

        advisorField.disableProperty().bind(
                typeBox.valueProperty().isEqualTo("Sách")
        );
        defenseYearField.disableProperty().bind(
                advisorField.disableProperty()
        );

        // Chọn tài liệu trong bảng để hiển thị thông tin trên form.
        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldDocument, document) -> {
                    if (document == null) {
                        return;
                    }

                    idField.setText(document.getId());
                    titleField.setText(document.getTitle());
                    authorField.setText(document.getAuthor());
                    totalQtyField.setText(
                            String.valueOf(document.getTotalQty())
                    );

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
                });

        // ==================== CÁC NÚT THAO TÁC ====================

        Button addButton = new Button("Thêm");
        Button editButton = new Button("Sửa");
        Button deleteButton = new Button("Xóa");
        Button clearButton = new Button("Làm mới form");

        // TODO: Nối các nút với service ở bước hoàn thiện CRUD.
        for (Button button :
                List.of(addButton, editButton, deleteButton)) {
            button.setDisable(true);
            button.setTooltip(new Tooltip(
                    "Chức năng đang được hoàn thiện."
            ));
        }

        clearButton.setOnAction(event -> {
            table.getSelectionModel().clearSelection();

            for (TextField field : textFields) {
                field.clear();
            }

            totalQtyField.setText("1");
            typeBox.getSelectionModel().selectFirst();
            idField.requestFocus();
        });

        HBox actions = new HBox(
                10, addButton, editButton, deleteButton, clearButton
        );
        actions.setAlignment(Pos.CENTER_LEFT);

        // ==================== GHÉP BỐ CỤC ====================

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

        loadDocuments(table, "");

        return content;
    }

    private TableView<Document> createDocumentTable() {
        TableView<Document> table = new TableView<>();

        table.setPlaceholder(new Label(
                "Không có tài liệu để hiển thị."
        ));

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.getColumns().setAll(List.of(
                createColumn(
                        "Mã tài liệu", Document::getId, 100
                ),
                createColumn(
                        "Loại",
                        document -> document instanceof Book
                                ? "Sách" : "Luận văn",
                        90
                ),
                createColumn(
                        "Tên tài liệu", Document::getTitle, 210
                ),
                createColumn(
                        "Tác giả", Document::getAuthor, 150
                ),
                createColumn(
                        "Tổng số", Document::getTotalQty, 75
                ),
                createColumn(
                        "Còn lại", Document::getAvailableQty, 75
                ),
                createColumn(
                        "Thông tin riêng", Document::getExtraDetails, 310
                )
        ));

        return table;
    }

    private <T> TableColumn<Document, T> createColumn(
            String heading,
            Function<Document, T> getter,
            double width
    ) {
        TableColumn<Document, T> column = new TableColumn<>(heading);

        column.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(
                        getter.apply(cell.getValue())
                )
        );

        column.setPrefWidth(width);

        return column;
    }

    private void loadDocuments(
            TableView<Document> table,
            String keyword
    ) {
        try {
            List<Document> documents = service.searchDocuments(keyword);
            table.getItems().setAll(documents);
        } catch (LibraryException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);

            if (table.getScene() != null
                    && table.getScene().getWindow() != null) {
                alert.initOwner(table.getScene().getWindow());
            }

            alert.setTitle("Lỗi tải tài liệu");
            alert.setHeaderText(
                    "Không thể tải danh sách tài liệu"
            );
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
        }
    }

    private Pane createScreen(
            Supplier<Pane> screenFactory,
            String heading
    ) {
        try {
            return screenFactory.get();
        } catch (UnsupportedOperationException exception) {
            // Hai màn hình hiện còn TODO trong dự án.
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