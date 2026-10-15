package library.model;

/**
 * Lớp Sách thông thường kế thừa từ Document.
 * Chính sách: Mượn tối đa 14 ngày, phạt quá hạn cố định 3.000đ/ngày.
 * Chương áp dụng: Chương 5.1 (Overloading), Chương 6.3 (Kế thừa), Chương 7.1 (Overriding).
 * Phụ trách: TV1 (Nhóm trưởng)
 */
public class Book extends Document {
    private String isbn;      // Mã ISBN của sách
    private String category;  // Thể loại (CNTT, Toán học, Ngoại ngữ...)

    public static final int BOOK_MAX_BORROW_DAYS = 14;
    public static final double BOOK_DAILY_FINE = 3000.0;

    public Book() {
        super();
    }

    // Constructor đầy đủ 7 tham số (dùng khi đọc từ CSDL lên)
    public Book(String id, String title, String author, String isbn, String category,
                int totalQty, int availableQty) {
        super(id, title, author, totalQty, availableQty);
        this.isbn = isbn;
        this.category = category;
    }

    // Chồng phương thức khởi tạo (Overloading - Chương 5.1): Khi mới nhập sách, availableQty = totalQty
    public Book(String id, String title, String author, String isbn, String category, int totalQty) {
        this(id, title, author, isbn, category, totalQty, totalQty);
    }

    @Override
    public String getTypeLabel() {
        return "BOOK";
    }

    @Override
    public int getMaxBorrowDays() {
        return BOOK_MAX_BORROW_DAYS;
    }

    // Ghi đè công thức tính phạt của Sách: Phạt tuyến tính 3.000đ * số ngày trễ
    @Override
    public double calculateFine(long overdueDays) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        return overdueDays * BOOK_DAILY_FINE;
    }

    @Override
    public String getExtraDetails() {
        return "ISBN: " + isbn + " | Thể loại: " + category;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}