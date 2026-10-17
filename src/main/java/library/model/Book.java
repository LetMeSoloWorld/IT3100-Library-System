// Mức: Dễ — Chương: 5, 6, 7 — Phụ thuộc: Document.java
package library.model;

public class Book extends Document {
    private String isbn;
    private String category;

    public static final int BOOK_MAX_BORROW_DAYS = 14;
    public static final double BOOK_DAILY_FINE = 3000.0;

    public Book() {
        // TODO: Gọi constructor mặc định của lớp cha Document.
        super();
    }

    public Book(String id, String title, String author, String isbn, String category,
                int totalQty, int availableQty) {
        // TODO: Gọi super(id, title, author, totalQty, availableQty) và gán isbn, category.
        super(id, title, author, totalQty, availableQty);
        this.isbn = isbn;
        this.category = category;
    }

    public Book(String id, String title, String author, String isbn, String category, int totalQty) {
        // TODO: Chồng phương thức khởi tạo: gọi constructor 7 tham số với availableQty = totalQty.
        this(id,title,author,isbn,category,totalQty,totalQty);
    }

    @Override
    public String getTypeLabel() {
        // TODO: Trả về chuỗi hằng "BOOK".
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int getMaxBorrowDays() {
        // TODO: Trả về số ngày mượn tối đa của sách (BOOK_MAX_BORROW_DAYS = 14).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public double calculateFine(long overdueDays) {
        // TODO: Nếu overdueDays <= 0 thì trả về 0; ngược lại trả về overdueDays * BOOK_DAILY_FINE (3.000đ/ngày).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String getExtraDetails() {
        // TODO: Trả về chuỗi hiển thị ISBN và category của sách.
        throw new UnsupportedOperationException("TODO");
    }

    public String getIsbn() {
        // TODO: Trả về mã ISBN.
        throw new UnsupportedOperationException("TODO");
    }

    public void setIsbn(String isbn) {
        // TODO: Cập nhật mã ISBN.
        throw new UnsupportedOperationException("TODO");
    }

    public String getCategory() {
        // TODO: Trả về thể loại sách (category).
        throw new UnsupportedOperationException("TODO");
    }

    public void setCategory(String category) {
        // TODO: Cập nhật thể loại sách (category).
        throw new UnsupportedOperationException("TODO");
    }
}