// Mức: Khó — Chương: ngoài đề cương (SQLite/JDBC), Chương 7, 8, 10 — Phụ thuộc: SQLiteConnection.java, LibraryRepository.java, Document.java, Book.java, Thesis.java, Member.java, LoanRecord.java, LibraryException.java
package library.repository;

import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.service.LibraryException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class SQLiteRepository implements LibraryRepository {

    public SQLiteRepository() {
        // TODO: Khởi tạo đối tượng SQLiteRepository.
        throw new UnsupportedOperationException("TODO");
    }

    // ==================== VÙNG 1: BẢNG DOCUMENTS (TV1) ====================

    private Document mapRowToDocument(ResultSet rs) throws SQLException {
        // TODO: Đọc các cột từ ResultSet; nếu doc_type là "THESIS" thì tạo đối tượng Thesis,
        // ngược lại tạo đối tượng Book và trả về dưới kiểu lớp cha Document (Upcasting).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Document> findAllDocuments() throws LibraryException {
        // TODO: Chạy câu lệnh SELECT * FROM documents qua PreparedStatement và trả về danh sách Document.
        // Lưu ý: Không đóng Connection trong try-with-resources, chỉ đóng PreparedStatement và ResultSet.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Document findDocumentById(String id) throws LibraryException {
        // TODO: Chạy SELECT ... FROM documents WHERE id = ? qua PreparedStatement và trả về Document tìm được.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Document> searchDocuments(String keyword) throws LibraryException {
        // TODO: Chạy SELECT ... FROM documents WHERE title LIKE ? OR author LIKE ? với tham số "%keyword%".
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void saveDocument(Document doc) throws LibraryException {
        // TODO: Chạy INSERT INTO documents VALUES (?, ?, ?, ?, ?, ?, ?, ?) qua PreparedStatement.
        // Dùng instanceof để lấy thêm thông tin riêng của Book (isbn, category) hoặc Thesis (advisor, defenseYear).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void updateDocument(Document doc) throws LibraryException {
        // TODO: Chạy UPDATE documents SET ... WHERE id = ? qua PreparedStatement để cập nhật thông tin tài liệu.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void deleteDocument(String id) throws LibraryException {
        // TODO: Chạy DELETE FROM documents WHERE id = ? qua PreparedStatement.
        throw new UnsupportedOperationException("TODO");
    }

    // ==================== VÙNG 2: BẢNG MEMBERS (TV3) ====================

    private Member mapRowToMember(ResultSet rs) throws SQLException {
        // TODO: Đọc các cột từ ResultSet của bảng members và khởi tạo đối tượng Member.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Member> findAllMembers() throws LibraryException {
        // TODO: Chạy SELECT * FROM members qua PreparedStatement và trả về danh sách Member.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Member findMemberById(String id) throws LibraryException {
        // TODO: Chạy SELECT ... FROM members WHERE id = ? qua PreparedStatement và trả về Member.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Member> searchMembers(String keyword) throws LibraryException {
        // TODO: Chạy SELECT ... FROM members WHERE full_name LIKE ? OR student_code LIKE ? với "%keyword%".
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void saveMember(Member member) throws LibraryException {
        // TODO: Chạy INSERT INTO members VALUES (?, ?, ?, ?, ?, ?) qua PreparedStatement.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void updateMember(Member member) throws LibraryException {
        // TODO: Chạy UPDATE members SET ... WHERE id = ? qua PreparedStatement.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void deleteMember(String id) throws LibraryException {
        // TODO: Chạy DELETE FROM members WHERE id = ? qua PreparedStatement.
        throw new UnsupportedOperationException("TODO");
    }

    // ==================== VÙNG 3: BẢNG LOANS & TRANSACTION (TV2) ====================

    @Override
    public List<LoanRecord> findAllLoans() throws LibraryException {
        // TODO: Chạy SELECT * FROM loans đơn bảng để lấy member_id và document_id,
        // sau đó gọi findMemberById() và findDocumentById() bằng code Java để ghép vào từng LoanRecord.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public LoanRecord findLoanById(int loanId) throws LibraryException {
        // TODO: Tìm và trả về đối tượng LoanRecord có mã bằng loanId.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void saveLoanAndDecreaseStock(LoanRecord loan, int newAvailableQty) throws LibraryException {
        // TODO: Tắt autoCommit, thực thi INSERT INTO loans và UPDATE documents SET available_qty = ?
        // trong cùng 1 transaction. Gọi commit() nếu thành công, gọi rollback() và ném LibraryException nếu lỗi.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void markReturnedAndIncreaseStock(int loanId, LocalDate returnDate,
                                             String documentId, int newAvailableQty) throws LibraryException {
        // TODO: Tắt autoCommit, thực thi UPDATE loans (return_date, status) và UPDATE documents (available_qty)
        // trong cùng 1 transaction. Gọi commit() nếu thành công, gọi rollback() và ném LibraryException nếu lỗi.
        throw new UnsupportedOperationException("TODO");
    }
}