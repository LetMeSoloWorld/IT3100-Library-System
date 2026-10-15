package library.model;

/**
 * Lớp Luận văn / Đồ án tốt nghiệp kế thừa từ Document (Điểm nhấn Đa hình).
 * Chính sách: Số lượng ít nên chỉ cho mượn tối đa 7 ngày.
 * Phạt lũy tiến: 3 ngày trễ đầu tiên phạt 10.000đ/ngày; từ ngày thứ 4 trở đi phạt 20.000đ/ngày.
 * Chương áp dụng: Chương 6.3 (Kế thừa), Chương 7.1 (Overriding), Chương 8 (Đa hình).
 * Phụ trách: TV1 (Nhóm trưởng)
 */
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

    // Ghi đè công thức tính phạt lũy tiến dành riêng cho Luận văn
    @Override
    public double calculateFine(long overdueDays) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        if (overdueDays <= 3) {
            return overdueDays * FIRST_TIER_FINE;
        } else {
            return (3 * FIRST_TIER_FINE) + ((overdueDays - 3) * SECOND_TIER_FINE);
        }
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