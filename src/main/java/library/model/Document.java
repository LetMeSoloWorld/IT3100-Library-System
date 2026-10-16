// Mức: Dễ — Chương: 3, 4, 7 — Phụ thuộc: Không có
package library.model;

public abstract class Document {
    private String id;
    private String title;
    private String author;
    private int totalQty;
    private int availableQty;

    public Document() {
        // TODO: Khởi tạo mặc định cho tài liệu.
        throw new UnsupportedOperationException("TODO");
    }

    public Document(String id, String title, String author, int totalQty, int availableQty) {
        // TODO: Gán các tham số id, title, author, totalQty, availableQty vào thuộc tính của đối tượng.
        throw new UnsupportedOperationException("TODO");
    }

    // TODO: Trả về nhãn loại tài liệu ("BOOK" hoặc "THESIS") ở lớp con.
    public abstract String getTypeLabel();

    // TODO: Trả về số ngày tối đa được phép mượn đối với loại tài liệu này.
    public abstract int getMaxBorrowDays();

    // TODO: Tính và trả về số tiền phạt (VNĐ) dựa trên số ngày quá hạn (overdueDays).
    public abstract double calculateFine(long overdueDays);

    // TODO: Trả về chuỗi thông tin riêng của từng loại tài liệu (ISBN/Thể loại hoặc GVHD/Năm BV).
    public abstract String getExtraDetails();

    public String getSummaryInfo() {
        // TODO: Ghép và trả về chuỗi tóm tắt tài liệu gồm id, getTypeLabel(), title, author,
        // getExtraDetails(), availableQty, totalQty và getMaxBorrowDays().
        throw new UnsupportedOperationException("TODO");
    }

    public String getId() {
        // TODO: Trả về mã tài liệu (id).
        throw new UnsupportedOperationException("TODO");
    }

    public void setId(String id) {
        // TODO: Cập nhật mã tài liệu (id).
        throw new UnsupportedOperationException("TODO");
    }

    public String getTitle() {
        // TODO: Trả về tên tài liệu (title).
        throw new UnsupportedOperationException("TODO");
    }

    public void setTitle(String title) {
        // TODO: Cập nhật tên tài liệu (title).
        throw new UnsupportedOperationException("TODO");
    }

    public String getAuthor() {
        // TODO: Trả về tên tác giả (author).
        throw new UnsupportedOperationException("TODO");
    }

    public void setAuthor(String author) {
        // TODO: Cập nhật tên tác giả (author).
        throw new UnsupportedOperationException("TODO");
    }

    public int getTotalQty() {
        // TODO: Trả về tổng số lượng nhập kho (totalQty).
        throw new UnsupportedOperationException("TODO");
    }

    public void setTotalQty(int totalQty) {
        // TODO: Cập nhật tổng số lượng nhập kho (totalQty).
        throw new UnsupportedOperationException("TODO");
    }

    public int getAvailableQty() {
        // TODO: Trả về số lượng hiện còn trong kho (availableQty).
        throw new UnsupportedOperationException("TODO");
    }

    public void setAvailableQty(int availableQty) {
        // TODO: Cập nhật số lượng hiện còn trong kho (availableQty).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String toString() {
        // TODO: Gọi và trả về kết quả của getSummaryInfo().
        throw new UnsupportedOperationException("TODO");
    }
}