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

    public boolean isOverdue() {
        if (dueDate == null) return false;
        if (returnDate == null) {
            return LocalDate.now().isAfter(dueDate);
        }
        return returnDate.isAfter(dueDate);
    }

    public long getOverdueDays() {
        if (!isOverdue()) {
            return 0;
        }
        // ChronoUnit.DAYS.between(startInclusive, endExclusive): dueDate phai dung truoc de ra so duong
        LocalDate endDate = (returnDate != null) ? returnDate : LocalDate.now();
        return ChronoUnit.DAYS.between(dueDate, endDate);
    }

    public double getFineAmount() {
        if (document == null) return 0.0;
        return document.calculateFine(getOverdueDays());
    }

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
        String memberInfo = (borrower != null) ? borrower.getFullName() + " (" + borrower.getStudentCode() + ")" : "N/A";
        String docTitle = (document != null) ? document.getTitle() : "N/A";
        return String.format("Mã phiếu: %d | Độc giả: %s | Tài liệu: %s | Hạn trả: %s | Trạng thái: %s | Quá hạn: %d ngày | Tiền phạt: %,.0f VNĐ",
                loanId,
                memberInfo,
                docTitle,
                dueDate != null ? dueDate.toString() : "N/A",
                status != null ? status : "N/A",
                getOverdueDays(),
                getFineAmount());
    }
}