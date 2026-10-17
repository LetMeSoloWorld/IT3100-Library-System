// Mức: Dễ — Chương: 5, 6, 7, 8 — Phụ thuộc: Document.java
package library.model;

public class Thesis extends Document {
    private String advisor;   // Giảng viên hướng dẫn
    private int defenseYear;  // Năm bảo vệ (VD: 2025, 2026)

    public static final int THESIS_MAX_BORROW_DAYS = 7;
    public static final double FIRST_TIER_FINE = 10000.0;  // 3 ngày đầu
    public static final double SECOND_TIER_FINE = 20000.0; // Từ ngày thứ 4 trở đi

    public Thesis() {
        // TODO: Gọi constructor mặc định của lớp cha Document.
        super();
    }

    public Thesis(String id, String title, String author, String advisor, int defenseYear,
                  int totalQty, int availableQty) {
        // TODO: Gọi super(id, title, author, totalQty, availableQty) và gán advisor, defenseYear.
        super(id, title, author, totalQty, availableQty);
        this.advisor = advisor;
        this.defenseYear = defenseYear;
    }

    public Thesis(String id, String title, String author, String advisor, int defenseYear, int totalQty) {
        // TODO: Chồng phương thức khởi tạo: gọi constructor 7 tham số với availableQty = totalQty.
        this(id, title, author, advisor, defenseYear, totalQty, totalQty);
    }

    @Override
    public String getTypeLabel() {
        // TODO: Trả về chuỗi hằng "THESIS".
        return "THESIS";
    }

    @Override
    public int getMaxBorrowDays() {
        // TODO: Trả về số ngày mượn tối đa của luận văn (THESIS_MAX_BORROW_DAYS = 7).
        return THESIS_MAX_BORROW_DAYS;
    }

    @Override
    public double calculateFine(long overdueDays) {
        // TODO: Tính phạt lũy tiến: nếu overdueDays <= 0 trả về 0; từ 1-3 ngày phạt 10.000đ/ngày;
        // từ ngày thứ 4 trở đi phạt 20.000đ/ngày cho số ngày vượt quá 3.
        if(overdueDays <= 0) return 0.0;
        else if(overdueDays < 4) return overdueDays*FIRST_TIER_FINE;
        else return 3*FIRST_TIER_FINE + (overdueDays - 3) * SECOND_TIER_FINE;
    }

    @Override
    public String getExtraDetails() {
        // TODO: Trả về chuỗi hiển thị giảng viên hướng dẫn (advisor) và năm bảo vệ (defenseYear).
        return "GVHD: " + advisor + " | Năm BV: " + defenseYear;
    }

    public String getAdvisor() {
        // TODO: Trả về tên giảng viên hướng dẫn (advisor).
        return advisor;
    }

    public void setAdvisor(String advisor) {
        // TODO: Cập nhật tên giảng viên hướng dẫn (advisor).
        this.advisor = advisor;
    }

    public int getDefenseYear() {
        // TODO: Trả về năm bảo vệ (defenseYear).
        return defenseYear;
    }

    public void setDefenseYear(int defenseYear) {
        // TODO: Cập nhật năm bảo vệ (defenseYear).
        this.defenseYear = defenseYear;
    }
}