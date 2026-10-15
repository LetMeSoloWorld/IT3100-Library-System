package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Lớp Phiếu mượn tài liệu — Thể hiện quan hệ KẾT TẬP (Aggregation - Chương 6.2)
 * và ĐA HÌNH (Polymorphism - Chương 8).
 * Phụ trách: TV2 (Bạn Chuyên Tin)
 */
public class LoanRecord {
    public static final String STATUS_BORROWED = "BORROWED";
    public static final String STATUS_RETURNED = "RETURNED";

    private int loanId;             // Mã phiếu mượn
    private Member borrower;        // Kết tập: Đối tượng Độc giả
    private Document document;      // Kết tập + Upcasting (Chương 8.1): Có thể là Book hoặc Thesis
    private LocalDate borrowDate;   // Ngày mượn
    private LocalDate dueDate;      // Hạn trả
    private LocalDate returnDate;   // Ngày trả thực tế (null nếu chưa trả)
    private String status;          // "BORROWED" hoặc "RETURNED"

    public LoanRecord() {
    }

    public LoanRecord(int loanId, Member borrower, Document document,
                      LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate, String status) {
        this.loanId = loanId;
        this.borrower = borrower;
        this.document = document;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    /**
     * Kiểm tra phiếu mượn có bị quá hạn hay không.
     * Nếu chưa trả: so sánh ngày hiện tại với dueDate.
     * Nếu đã trả: so sánh returnDate với dueDate.
     */
    public boolean isOverdue() {
        if (dueDate == null) {
            return false;
        }
        LocalDate endCheck = (returnDate != null) ? returnDate : LocalDate.now();
        return endCheck.isAfter(dueDate);
    }

    /**
     * Tính số ngày quá hạn (Trả về 0 nếu không quá hạn).
     */
    public long getOverdueDays() {
        if (!isOverdue()) {
            return 0;
        }
        LocalDate endCheck = (returnDate != null) ? returnDate : LocalDate.now();
        return ChronoUnit.DAYS.between(dueDate, endCheck);
    }

    /**
     * Tính tiền phạt quá hạn bằng LIÊN KẾT ĐỘNG (Dynamic Binding - Chương 8.2):
     * Tự động gọi calculateFine() của Book (3.000đ/ngày) hoặc Thesis (lũy tiến 10k-20k/ngày).
     */
    public double getFineAmount() {
        if (document == null) {
            return 0.0;
        }
        return document.calculateFine(getOverdueDays());
    }

    // GETTER & SETTER
    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public Member getBorrower() {
        return borrower;
    }

    public void setBorrower(Member borrower) {
        this.borrower = borrower;
    }

    public Document getDocument() {
        return document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        String memberInfo = (borrower != null) ? borrower.getFullName() + " (" + borrower.getId() + ")" : "N/A";
        String docInfo = (document != null) ? document.getTitle() + " [" + document.getId() + "-" + document.getTypeLabel() + "]" : "N/A";
        return String.format("Phiếu #%d | Độc giả: %s | Tài liệu: %s | Mượn: %s | Hạn: %s | Trả: %s | TT: %s | Quá hạn: %d ngày | Phạt: %,.0f đ",
                loanId, memberInfo, docInfo, borrowDate, dueDate,
                (returnDate != null ? returnDate : "Chưa trả"), status, getOverdueDays(), getFineAmount());
    }
}