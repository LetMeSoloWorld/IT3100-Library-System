// Mức: Dễ — Chương: 5, 6, 7, 8 — Phụ thuộc: Document.java
package library.model;

public class Thesis extends Document {
    private String advisor;
    private int defenseYear;

    public static final int THESIS_MAX_BORROW_DAYS = 7;
    public static final double FIRST_TIER_FINE = 10000.0;
    public static final double SECOND_TIER_FINE = 20000.0;

    public Thesis() {
        // TODO: Gọi constructor mặc định của lớp cha Document.
        throw new UnsupportedOperationException("TODO");
    }

    public Thesis(String id, String title, String author, String advisor, int defenseYear,
                  int totalQty, int availableQty) {
        // TODO: Gọi super(id, title, author, totalQty, availableQty) và gán advisor, defenseYear.
        throw new UnsupportedOperationException("TODO");
    }

    public Thesis(String id, String title, String author, String advisor, int defenseYear, int totalQty) {
        // TODO: Chồng phương thức khởi tạo: gọi constructor 7 tham số với availableQty = totalQty.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String getTypeLabel() {
        // TODO: Trả về chuỗi hằng "THESIS".
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int getMaxBorrowDays() {
        // TODO: Trả về số ngày mượn tối đa của luận văn (THESIS_MAX_BORROW_DAYS = 7).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public double calculateFine(long overdueDays) {
        // TODO: Tính phạt lũy tiến: nếu overdueDays <= 0 trả về 0; từ 1-3 ngày phạt 10.000đ/ngày;
        // từ ngày thứ 4 trở đi phạt 20.000đ/ngày cho số ngày vượt quá 3.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String getExtraDetails() {
        // TODO: Trả về chuỗi hiển thị giảng viên hướng dẫn (advisor) và năm bảo vệ (defenseYear).
        throw new UnsupportedOperationException("TODO");
    }

    public String getAdvisor() {
        // TODO: Trả về tên giảng viên hướng dẫn (advisor).
        throw new UnsupportedOperationException("TODO");
    }

    public void setAdvisor(String advisor) {
        // TODO: Cập nhật tên giảng viên hướng dẫn (advisor).
        throw new UnsupportedOperationException("TODO");
    }

    public int getDefenseYear() {
        // TODO: Trả về năm bảo vệ (defenseYear).
        throw new UnsupportedOperationException("TODO");
    }

    public void setDefenseYear(int defenseYear) {
        // TODO: Cập nhật năm bảo vệ (defenseYear).
        throw new UnsupportedOperationException("TODO");
    }
}