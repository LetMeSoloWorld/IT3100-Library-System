// Mức: Dễ — Chương: 5, 6, 7, 8 — Phụ thuộc: Document.java
package library.model;

public class Thesis extends Document {
    private String advisor;   // Giảng viên hướng dẫn
    private int defenseYear;  // Năm bảo vệ (VD: 2025, 2026)

    public static final int THESIS_MAX_BORROW_DAYS = 7;
    public static final double FIRST_TIER_FINE = 10000.0;  // 3 ngày đầu
    public static final double SECOND_TIER_FINE = 20000.0; // Từ ngày thứ 4 trở đi

    public Thesis() {
        super();
    }

    public Thesis(String id, String title, String author, String advisor, int defenseYear,
                  int totalQty, int availableQty) {
        super(id, title, author, totalQty, availableQty);
        this.advisor = advisor;
        this.defenseYear = defenseYear;
    }

    public Thesis(String id, String title, String author, String advisor, int defenseYear, int totalQty) {
        this(id, title, author, advisor, defenseYear, totalQty, totalQty);
    }

    @Override
    public String getTypeLabel() {
        return "THESIS";
    }

    @Override
    public int getMaxBorrowDays() {
        return THESIS_MAX_BORROW_DAYS;
    }

    @Override
    public double calculateFine(long overdueDays) {
        if(overdueDays <= 0) return 0.0;
        else if(overdueDays < 4) return overdueDays*FIRST_TIER_FINE;
        else return 3*FIRST_TIER_FINE + (overdueDays - 3) * SECOND_TIER_FINE;
    }

    @Override
    public String getExtraDetails() {
        return "GVHD: " + advisor + " | Năm BV: " + defenseYear;
    }

    public String getAdvisor() {
        return advisor;
    }

    public void setAdvisor(String advisor) {
        this.advisor = advisor;
    }

    public int getDefenseYear() {
        return defenseYear;
    }

    public void setDefenseYear(int defenseYear) {
        this.defenseYear = defenseYear;
    }
}