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

    public abstract String getTypeLabel();

    public abstract int getMaxBorrowDays();

    public abstract double calculateFine(long overdueDays);

    public abstract String getExtraDetails();

    public String getSummaryInfo() {
        return String.format("[%s - %s] %s | Tác giả: %s | %s | Kho: %d/%d (Hạn mượn: %d ngày)",
                id, getTypeLabel(), title, author, getExtraDetails(),
                availableQty, totalQty, getMaxBorrowDays());
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return this.author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getTotalQty() {
        return this.totalQty;
    }

    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
    }

    public int getAvailableQty() {
        return this.availableQty;
    }

    public void setAvailableQty(int availableQty) {
        this.availableQty = availableQty;
    }

    @Override
    public String toString() {
        return getSummaryInfo();
    }
}