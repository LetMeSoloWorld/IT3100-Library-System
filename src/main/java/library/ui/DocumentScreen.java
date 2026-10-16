// Mức: Vừa — Chương: 11 — Phụ thuộc: LibraryService.java, Document.java, Book.java, Thesis.java, MemberScreen.java, LoanScreen.java, LibraryException.java
package library.ui;

import javafx.application.Application;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import library.service.LibraryService;

public class DocumentScreen extends Application {
    private static LibraryService sharedService;
    private LibraryService service;

    public DocumentScreen() {
        // TODO: Khởi tạo mặc định cho Application JavaFX và nhận đối tượng sharedService.
        throw new UnsupportedOperationException("TODO");
    }

    public static void setSharedService(LibraryService service) {
        // TODO: Gán đối tượng LibraryService dùng chung trước khi gọi Application.launch().
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void start(Stage primaryStage) {
        // TODO: Dựng khung cửa sổ chính (BorderPane) bằng code Java thuần gồm thanh menu chuyển đổi
        // giữa 3 màn hình (DocumentScreen, MemberScreen, LoanScreen) và hiển thị Scene lên Stage.
        throw new UnsupportedOperationException("TODO");
    }

    public Pane createDocumentPane() {
        // TODO: Tạo giao diện quản lý Tài liệu gồm TableView<Document>, ô tìm kiếm,
        // các TextField nhập liệu và nút Thêm/Sửa/Xóa bắt ngoại lệ LibraryException qua hộp thoại Alert.
        throw new UnsupportedOperationException("TODO");
    }
}