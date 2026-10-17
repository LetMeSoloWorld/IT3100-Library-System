// Mức: Dễ — Chương: 3, 4, 7 — Phụ thuộc: Không có
package library.model;

public abstract class Document {
    private String id;
    private String title;
    private String author;
    private int totalQty;
    private int availableQty;

    public Document() {
    }

    public Document(String id, String title, String author, int totalQty, int availableQty) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.totalQty = totalQty;
        this.availableQty = availableQty;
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
        return String.format("[%s - %s] %s | Tác giả: %s | %s | Kho: %d/%d (Hạn mượn: %d ngày)",
                id, getTypeLabel(), title, author, getExtraDetails(),
                availableQty, totalQty, getMaxBorrowDays());
    }

    public String getId() {
        // TODO: Trả về mã tài liệu (id).
        return this.id;
    }

    public void setId(String id) {
        // TODO: Cập nhật mã tài liệu (id).
        this.id = id;
    }

    public String getTitle() {
        // TODO: Trả về tên tài liệu (title).
        return this.title;
    }

    public void setTitle(String title) {
        // TODO: Cập nhật tên tài liệu (title).
        throw new UnsupportedOperationException("TODO");
    }

    public String getAuthor() {
        // TODO: Trả về tên tác giả (author).
        return this.author;
    }

    public void setAuthor(String author) {
        // TODO: Cập nhật tên tác giả (author).
        this.author = author;
    }

    public int getTotalQty() {
        // TODO: Trả về tổng số lượng nhập kho (totalQty).
        return this.totalQty;
    }

    public void setTotalQty(int totalQty) {
        // TODO: Cập nhật tổng số lượng nhập kho (totalQty).
        throw new UnsupportedOperationException("TODO");
    }

    public int getAvailableQty() {
        // TODO: Trả về số lượng hiện còn trong kho (availableQty).
        return this.availableQty;
    }

    public void setAvailableQty(int availableQty) {
        // TODO: Cập nhật số lượng hiện còn trong kho (availableQty).
        this.availableQty = availableQty;
    }

    @Override
    public String toString() {
        // TODO: Gọi và trả về kết quả của getSummaryInfo().
        return getSummaryInfo();
    }
}