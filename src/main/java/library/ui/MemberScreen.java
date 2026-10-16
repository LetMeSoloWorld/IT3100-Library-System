// Mức: Vừa — Chương: 11 — Phụ thuộc: LibraryService.java, Member.java, LibraryException.java
package library.ui;

import javafx.scene.layout.Pane;
import library.service.LibraryService;

public class MemberScreen {
    private LibraryService service;

    public MemberScreen(LibraryService service) {
        // TODO: Lưu tham chiếu tới đối tượng LibraryService để gọi các nghiệp vụ độc giả.
        throw new UnsupportedOperationException("TODO");
    }

    public Pane createContent() {
        // TODO: Tạo và trả về bố cục (VBox/BorderPane) bằng code Java thuần chứa TableView<Member>,
        // ô tìm kiếm và các nút Thêm, Sửa, Xóa độc giả (bắt LibraryException hiển thị lên Alert).
        throw new UnsupportedOperationException("TODO");
    }
}