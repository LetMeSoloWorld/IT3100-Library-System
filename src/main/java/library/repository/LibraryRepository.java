package library.repository;

import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.service.LibraryException;

import java.time.LocalDate;
import java.util.List;

/**
 * Giao diện chung (Interface) quy định hợp đồng lưu trữ cho toàn bộ hệ thống.
 * Không sử dụng Generic để phù hợp với kiến thức Chương 7.
 * Chương áp dụng: Chương 7.4 (Giao diện - Interface).
 * Phụ trách: TV1 (Nhóm trưởng)
 */
public interface LibraryRepository {

    // --- 1. Thao tác với Tài liệu (Book / Thesis) ---
    List<Document> findAllDocuments() throws LibraryException;
    Document findDocumentById(String id) throws LibraryException;
    List<Document> searchDocuments(String keyword) throws LibraryException;
    void saveDocument(Document doc) throws LibraryException;
    void updateDocument(Document doc) throws LibraryException;
    void deleteDocument(String id) throws LibraryException;

    // --- 2. Thao tác với Độc giả (Member) ---
    List<Member> findAllMembers() throws LibraryException;
    Member findMemberById(String id) throws LibraryException;
    List<Member> searchMembers(String keyword) throws LibraryException;
    void saveMember(Member member) throws LibraryException;
    void updateMember(Member member) throws LibraryException;
    void deleteMember(String id) throws LibraryException;

    // --- 3. Thao tác với Phiếu mượn (LoanRecord) & Giao dịch nguyên tử ---
    List<LoanRecord> findAllLoans() throws LibraryException;
    LoanRecord findLoanById(int loanId) throws LibraryException;

    /**
     * Thực hiện đồng thời 2 việc: Lưu phiếu mượn mới VÀ cập nhật số lượng tồn kho mới.
     * (Trong SQLite sẽ chạy trong 1 Transaction; trong InMemory sẽ cập nhật cả hai).
     */
    void saveLoanAndDecreaseStock(LoanRecord loan, int newAvailableQty) throws LibraryException;

    /**
     * Thực hiện đồng thời 2 việc: Đánh dấu phiếu mượn đã trả VÀ cộng lại số lượng tồn kho.
     */
    void markReturnedAndIncreaseStock(int loanId, LocalDate returnDate,
                                      String documentId, int newAvailableQty) throws LibraryException;
}