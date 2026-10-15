package library.model;

/**
 * Lớp cha trừu tượng đại diện cho mọi loại Tài liệu trong thư viện.
 * Chương áp dụng: Chương 3 (Đóng gói), Chương 4 (Khởi tạo), Chương 7.2 (Abstract Class).
 * Phụ trách: TV1 (Nhóm trưởng)
 */
public abstract class Document {
    // Che giấu dữ liệu (Encapsulation - Chương 3.3)
    private String id;            // Mã tài liệu (VD: "B01", "T01")
    private String title;         // Tên tài liệu
    private String author;        // Tác giả / Sinh viên thực hiện
    private int totalQty;         // Tổng số lượng nhập kho
    private int availableQty;     // Số lượng hiện còn trong kho

    public Document() {
    }

    public Document(String id, String title, String author, int totalQty, int availableQty) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.totalQty = totalQty;
        this.availableQty = availableQty;
    }

    // =========================================================================
    // CÁC PHƯƠNG THỨC TRỪU TƯỢNG (Chương 7.2 & Chương 8 Đa hình)
    // Bắt buộc các lớp con (Book, Thesis) phải ghi đè (@Override)
    // =========================================================================

    /**
     * Nhãn phân loại tài liệu ("BOOK" hoặc "THESIS").
     */
    public abstract String getTypeLabel();

    /**
     * Số ngày tối đa được phép mượn đối với loại tài liệu này.
     */
    public abstract int getMaxBorrowDays();

    /**
     * Tính số tiền phạt (VNĐ) dựa trên số ngày quá hạn (overdueDays).
     * Mỗi loại tài liệu sẽ có công thức tính phạt khác nhau.
     */
    public abstract double calculateFine(long overdueDays);

    /**
     * Thông tin bổ sung đặc trưng của từng loại tài liệu để hiển thị.
     */
    public abstract String getExtraDetails();

    // Phương thức chung cho mọi tài liệu
    public String getSummaryInfo() {
        return String.format("[%s - %s] %s | Tác giả: %s | %s | Kho: %d/%d (Hạn mượn: %d ngày)",
                id, getTypeLabel(), title, author, getExtraDetails(),
                availableQty, totalQty, getMaxBorrowDays());
    }

    // GETTER & SETTER (Chương 3.3)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
    }

    public int getAvailableQty() {
        return availableQty;
    }

    public void setAvailableQty(int availableQty) {
        this.availableQty = availableQty;
    }

    @Override
    public String toString() {
        return getSummaryInfo();
    }
}