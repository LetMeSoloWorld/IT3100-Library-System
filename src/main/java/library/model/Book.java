// Mức: Dễ — Chương: 5, 6, 7 — Phụ thuộc: Document.java
package library.model;

public class Book extends Document {
    private String isbn;
    private String category;

    public static final int BOOK_MAX_BORROW_DAYS = 14;
    public static final double BOOK_DAILY_FINE = 3000.0;

    public Book() {
        super();
    }

    public Book(String id, String title, String author, String isbn, String category,
                int totalQty, int availableQty) {
        super(id, title, author, totalQty, availableQty);
        this.isbn = isbn;
        this.category = category;
    }

    public Book(String id, String title, String author, String isbn, String category, int totalQty) {
        this(id,title,author,isbn,category,totalQty,totalQty);
    }

    @Override
    public String getTypeLabel() {
        return "BOOK";
    }

    @Override
    public int getMaxBorrowDays() {
        return BOOK_MAX_BORROW_DAYS;
    }

    @Override
    public double calculateFine(long overdueDays) {
        if(overdueDays > 0){
            return overdueDays*BOOK_DAILY_FINE;
        }
        return 0.0;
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