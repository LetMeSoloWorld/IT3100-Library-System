// Mức: Dễ — Chương: 7 — Phụ thuộc: Document.java, Member.java, LoanRecord.java, LibraryException.java
package library.repository;

import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.service.LibraryException;

import java.time.LocalDate;
import java.util.List;

public interface LibraryRepository {

    // --- 1. Thao tác với Tài liệu (Book / Thesis) ---

    // Trả về danh sách toàn bộ tài liệu hiện có trong kho lưu trữ.
    List<Document> findAllDocuments() throws LibraryException;

    // Tìm và trả về đối tượng tài liệu theo mã id (trả về null nếu không thấy).
    Document findDocumentById(String id) throws LibraryException;

    // Tìm kiếm và trả về danh sách tài liệu có tiêu đề hoặc tác giả chứa từ khóa keyword.
    List<Document> searchDocuments(String keyword) throws LibraryException;

    // Lưu một đối tượng tài liệu mới (Book hoặc Thesis) vào kho lưu trữ.
    void saveDocument(Document doc) throws LibraryException;

    // Cập nhật thông tin của một tài liệu đã tồn tại theo mã id.
    void updateDocument(Document doc) throws LibraryException;

    // Xóa tài liệu khỏi kho lưu trữ theo mã id.
    void deleteDocument(String id) throws LibraryException;

    // --- 2. Thao tác với Độc giả (Member) ---

    // Trả về danh sách toàn bộ độc giả trong hệ thống.
    List<Member> findAllMembers() throws LibraryException;

    // Tìm và trả về đối tượng độc giả theo mã id (trả về null nếu không thấy).
    Member findMemberById(String id) throws LibraryException;

    // Tìm kiếm và trả về danh sách độc giả theo họ tên hoặc mã số sinh viên.
    List<Member> searchMembers(String keyword) throws LibraryException;

    // Lưu một độc giả mới vào hệ thống.
    void saveMember(Member member) throws LibraryException;

    // Cập nhật thông tin của độc giả theo mã id.
    void updateMember(Member member) throws LibraryException;

    // Xóa độc giả khỏi hệ thống theo mã id.
    void deleteMember(String id) throws LibraryException;

    // --- 3. Thao tác với Phiếu mượn (LoanRecord) & Giao dịch nguyên tử ---

    // Trả về danh sách toàn bộ phiếu mượn (đã ghép đầy đủ đối tượng Member và Document).
    List<LoanRecord> findAllLoans() throws LibraryException;

    // Tìm và trả về phiếu mượn theo mã loanId (trả về null nếu không thấy).
    LoanRecord findLoanById(int loanId) throws LibraryException;

    // Thực hiện nguyên tử 2 thao tác: lưu phiếu mượn mới và cập nhật số lượng tồn kho mới (newAvailableQty).
    void saveLoanAndDecreaseStock(LoanRecord loan, int newAvailableQty) throws LibraryException;

    // Thực hiện nguyên tử 2 thao tác: cập nhật trạng thái trả sách (kèm returnDate) và cộng lại tồn kho.
    void markReturnedAndIncreaseStock(int loanId, LocalDate returnDate,
                                      String documentId, int newAvailableQty) throws LibraryException;
    // Chữ ký hàm mới để chỉnh thời gian
    void updateLoanDates(int loanId, LocalDate newBorrowDate, LocalDate newDueDate) throws LibraryException;
}