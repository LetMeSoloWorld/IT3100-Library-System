// Mức: Khó — Chương: 11 — Phụ thuộc: LibraryService.java, LoanRecord.java, LibraryException.java
package library.ui;

import javafx.scene.layout.Pane;
import library.service.LibraryService;

public class LoanScreen {
    private LibraryService service;

    public LoanScreen(LibraryService service) {
        // TODO: Lưu tham chiếu tới đối tượng LibraryService để gọi nghiệp vụ mượn/trả và thống kê.
        throw new UnsupportedOperationException("TODO");
    }

    public Pane createContent() {
        // TODO: Tạo và trả về bố cục bằng code Java thuần gồm form Mượn tài liệu, nút Trả tài liệu,
        // bảng danh sách phiếu mượn TableView<LoanRecord> và khu vực hiển thị thống kê quá hạn / tiền phạt.
        throw new UnsupportedOperationException("TODO");
    }
}