package library.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import library.service.LibraryService;

/** Khung cửa sổ; các màn hình dùng chung một LibraryService. */
public class DocumentScreen extends Application {
    private static LibraryService sharedService;
    private final LibraryService service;

    public DocumentScreen() {
        // JavaFX tự gọi constructor này sau Application.launch().
        this.service = sharedService;
    }

    public static void setSharedService(LibraryService service) {
        sharedService = service;
    }

    @Override
    public void start(Stage primaryStage) {
        if (service == null) {
            throw new IllegalStateException("Hãy truyền LibraryService trước Application.launch().");
        }

        BorderPane root = new BorderPane();
        MemberScreen memberScreen = new MemberScreen(service);
        Pane memberPane = memberScreen.createContent();

        MenuItem documents = new MenuItem("Tài liệu");
        documents.setOnAction(event -> root.setCenter(createDocumentPane()));

        MenuItem members = new MenuItem("Độc giả");
        members.setOnAction(event -> {
            memberScreen.reloadMembers();
            root.setCenter(memberPane);
        });

        MenuItem loans = new MenuItem("Mượn / Trả");
        loans.setOnAction(event -> root.setCenter(placeholder("Mượn / Trả tài liệu")));

        Menu management = new Menu("Quản lý");
        management.getItems().addAll(documents, members, loans);

        MenuItem exit = new MenuItem("Thoát");
        exit.setOnAction(event -> primaryStage.close());
        Menu system = new Menu("Hệ thống");
        system.getItems().add(exit);

        root.setTop(new MenuBar(management, system));
        root.setCenter(createDocumentPane());

        primaryStage.setTitle("Hệ thống Quản lý Thư viện");
        primaryStage.setScene(new Scene(root, 1100, 650));
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(550);
        primaryStage.show();
    }

    public Pane createDocumentPane() {
        // Bài này chỉ dựng khung. CRUD tài liệu được ghép vào đây ở bước sau.
        return placeholder("Quản lý Tài liệu");
    }

    private Pane placeholder(String title) {
        VBox pane = new VBox(12, new Label(title));
        pane.setPadding(new Insets(20));
        return pane;
    }
}