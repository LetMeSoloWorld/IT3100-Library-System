// Mức: Vừa — Chương: 6, 8 — Phụ thuộc: Member.java, Document.java
package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LoanRecord {
    public static final String STATUS_BORROWED = "BORROWED";
    public static final String STATUS_RETURNED = "RETURNED";

    private int loanId;
    private Member borrower;
    private Document document;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;

    public LoanRecord() {
        // TODO: Khởi tạo mặc định cho phiếu mượn.
        throw new UnsupportedOperationException("TODO");
    }

    public LoanRecord(int loanId, Member borrower, Document document,
                      LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate, String status) {
        // TODO: Gán đầy đủ 7 tham số vào các thuộc tính của LoanRecord (Kết tập Member và Document).
        throw new UnsupportedOperationException("TODO");
    }

    public boolean isOverdue() {
        // TODO: Kiểm tra quá hạn: nếu chưa trả (returnDate == null) thì so sánh LocalDate.now() > dueDate;
        // nếu đã trả thì so sánh returnDate > dueDate.
        if (returnDate == null) return LocalDate.now().isAfter(dueDate);
        else return returnDate.isAfter(dueDate);
    }

    public long getOverdueDays() {
        // TODO: Nếu không quá hạn (!isOverdue()) trả về 0; ngược lại tính số ngày chênh lệch từ dueDate
        // đến ngày trả thực tế (hoặc ngày hiện tại nếu chưa trả).
        if (!isOverdue()) return 0;
        else
        {
            if (returnDate == null) return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
            else return ChronoUnit.DAYS.between(returnDate, dueDate);
        }
    }

    public double getFineAmount() {
        // TODO: Gọi đa hình document.calculateFine(getOverdueDays()) để tính tiền phạt theo loại tài liệu.
        return document.calculateFine(getOverdueDays());
    }

    public int getLoanId() {
        // TODO: Trả về mã phiếu mượn (loanId).
        throw new UnsupportedOperationException("TODO");
    }

    public void setLoanId(int loanId) {
        // TODO: Cập nhật mã phiếu mượn (loanId).
        throw new UnsupportedOperationException("TODO");
    }

    public Member getBorrower() {
        // TODO: Trả về đối tượng độc giả mượn sách (borrower).
        throw new UnsupportedOperationException("TODO");
    }

    public void setBorrower(Member borrower) {
        // TODO: Cập nhật đối tượng độc giả mượn sách (borrower).
        throw new UnsupportedOperationException("TODO");
    }

    public Document getDocument() {
        // TODO: Trả về đối tượng tài liệu được mượn (document).
        throw new UnsupportedOperationException("TODO");
    }

    public void setDocument(Document document) {
        // TODO: Cập nhật đối tượng tài liệu được mượn (document).
        throw new UnsupportedOperationException("TODO");
    }

    public LocalDate getBorrowDate() {
        // TODO: Trả về ngày mượn (borrowDate).
        throw new UnsupportedOperationException("TODO");
    }

    public void setBorrowDate(LocalDate borrowDate) {
        // TODO: Cập nhật ngày mượn (borrowDate).
        throw new UnsupportedOperationException("TODO");
    }

    public LocalDate getDueDate() {
        // TODO: Trả về hạn phải trả (dueDate).
        throw new UnsupportedOperationException("TODO");
    }

    public void setDueDate(LocalDate dueDate) {
        // TODO: Cập nhật hạn phải trả (dueDate).
        throw new UnsupportedOperationException("TODO");
    }

    public LocalDate getReturnDate() {
        // TODO: Trả về ngày trả thực tế (returnDate).
        throw new UnsupportedOperationException("TODO");
    }

    public void setReturnDate(LocalDate returnDate) {
        // TODO: Cập nhật ngày trả thực tế (returnDate).
        throw new UnsupportedOperationException("TODO");
    }

    public String getStatus() {
        // TODO: Trả về trạng thái phiếu mượn ("BORROWED" hoặc "RETURNED").
        throw new UnsupportedOperationException("TODO");
    }

    public void setStatus(String status) {
        // TODO: Cập nhật trạng thái phiếu mượn.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String toString() {
        // TODO: Trả về chuỗi thông tin chi tiết của phiếu mượn kèm số ngày quá hạn và tiền phạt.
        throw new UnsupportedOperationException("TODO");
    }
}