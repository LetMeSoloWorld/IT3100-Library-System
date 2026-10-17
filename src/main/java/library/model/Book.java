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
        return "BOOK";
    }

    @Override
    public int getMaxBorrowDays() {
        // TODO: Trả về số ngày mượn tối đa của sách (BOOK_MAX_BORROW_DAYS = 14).
        return BOOK_MAX_BORROW_DAYS;
    }

    @Override
    public double calculateFine(long overdueDays) {
        // TODO: Nếu overdueDays <= 0 thì trả về 0; ngược lại trả về overdueDays * BOOK_DAILY_FINE (3.000đ/ngày).
        if(overdueDays > 0){
            return overdueDays*BOOK_DAILY_FINE;
        }
        return 0.0;
    }

    @Override
    public String getExtraDetails() {
        // TODO: Trả về chuỗi hiển thị ISBN và category của sách.
        return "ISBN: " + isbn + " | Thể loại: " + category;
    }

    public String getIsbn() {
        // TODO: Trả về mã ISBN.
        return isbn;
    }

    public void setIsbn(String isbn) {
        // TODO: Cập nhật mã ISBN.
        this.isbn = isbn;
    }

    public String getCategory() {
        // TODO: Trả về thể loại sách (category).
        return category;
    }

    public void setCategory(String category) {
        // TODO: Cập nhật thể loại sách (category).
        this.category = category;
    }
}