// Mức: Khó — Chương: ngoài đề cương (SQLite/JDBC), Chương 7, 8, 10 — Phụ thuộc: SQLiteConnection.java, LibraryRepository.java, Document.java, Book.java, Thesis.java, Member.java, LoanRecord.java, LibraryException.java
package library.repository;

import library.model.Book;
import library.model.Thesis;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.service.LibraryException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.sql.Connection;

public class SQLiteRepository implements LibraryRepository {

    public SQLiteRepository() {
        // TODO: Khởi tạo đối tượng SQLiteRepository
    }

    // ==================== VÙNG 1: BẢNG DOCUMENTS (TV1) ====================

    private Document mapRowToDocument(ResultSet rs) throws SQLException {
        // TODO: Đọc các cột từ ResultSet; nếu doc_type là "THESIS" thì tạo đối tượng Thesis,
        // ngược lại tạo đối tượng Book và trả về dưới kiểu lớp cha Document (Upcasting).
        String id = rs.getString("id");
        String type = rs.getString("doc_type");
        String title = rs.getString("title");
        String author = rs.getString("author");
        String extra1 = rs.getString("extra_1");
        String extra2 = rs.getString("extra_2");
        int totalQty = rs.getInt("total_qty");
        int availQty = rs.getInt("available_qty");

        if ("THESIS".equalsIgnoreCase(type)) {
            int year = 2025;
            try {
                year = Integer.parseInt(extra2);
            } catch (NumberFormatException ignored) {
            }
            return new Thesis(id, title, author, extra1, year, totalQty, availQty);
        } else {
            return new Book(id, title, author, extra1, extra2, totalQty, availQty);
        }
    }

    @Override
    public List<Document> findAllDocuments() throws LibraryException {
        // TODO: Chạy câu lệnh SELECT * FROM documents qua PreparedStatement và trả về danh sách Document.
        // Lưu ý: Không đóng Connection trong try-with-resources, chỉ đóng PreparedStatement và ResultSet.
        List<Document> list = new ArrayList<>();
        String sql = "SELECT * FROM documents";
        // Chỉ đặt PreparedStatement và ResultSet vào try-with-resources để không làm đóng mất kết nối chung
        try (PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToDocument(rs));
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi lấy danh sách tài liệu: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Document findDocumentById(String id) throws LibraryException {
        // TODO: Chạy SELECT ... FROM documents WHERE id = ? qua PreparedStatement và trả về Document tìm được.
        String sql = "SELECT * FROM documents WHERE id = ?";
        try (PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToDocument(rs);
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi tìm tài liệu theo ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Document> searchDocuments(String keyword) throws LibraryException {
        // TODO: Chạy SELECT ... FROM documents WHERE title LIKE ? OR author LIKE ? với tham số "%keyword%".
        List<Document> list = new ArrayList<>();
        String sql = "SELECT * FROM documents WHERE title LIKE ? OR author LIKE ?";
        try (PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToDocument(rs));
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi tìm kiếm tài liệu: " + e.getMessage());
        }
        return list;
    }

    @Override
    public void saveDocument(Document doc) throws LibraryException {
        // TODO: Chạy INSERT INTO documents VALUES (?, ?, ?, ?, ?, ?, ?, ?) qua PreparedStatement.
        // Dùng instanceof để lấy thêm thông tin riêng của Book (isbn, category) hoặc Thesis (advisor, defenseYear).
        String sql = "INSERT INTO documents (id, doc_type, title, author, extra_1, extra_2, total_qty, available_qty) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, doc.getId());
            pstmt.setString(2, doc.getTypeLabel());
            pstmt.setString(3, doc.getTitle());
            pstmt.setString(4, doc.getAuthor());
            if (doc instanceof Thesis) {
                Thesis t = (Thesis) doc; // Downcasting
                pstmt.setString(5, t.getAdvisor());
                pstmt.setString(6, String.valueOf(t.getDefenseYear()));
            } else if (doc instanceof Book) {
                Book b = (Book) doc;
                pstmt.setString(5, b.getIsbn());
                pstmt.setString(6, b.getCategory());
            } else {
                pstmt.setString(5, "");
                pstmt.setString(6, "");
            }
            pstmt.setInt(7, doc.getTotalQty());
            pstmt.setInt(8, doc.getAvailableQty());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi thêm tài liệu mới: " + e.getMessage());
        }
    }

    @Override
    public void updateDocument(Document doc) throws LibraryException {
        // TODO: Chạy UPDATE documents SET ... WHERE id = ? qua PreparedStatement để cập nhật thông tin tài liệu.
        String sql = "UPDATE documents SET title = ?, author = ?, extra_1 = ?, extra_2 = ?, total_qty = ?, available_qty = ? WHERE id = ?";
        try (PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, doc.getTitle());
            pstmt.setString(2, doc.getAuthor());
            if (doc instanceof Thesis) {
                Thesis t = (Thesis) doc;
                pstmt.setString(3, t.getAdvisor());
                pstmt.setString(4, String.valueOf(t.getDefenseYear()));
            } else if (doc instanceof Book) {
                Book b = (Book) doc;
                pstmt.setString(3, b.getIsbn());
                pstmt.setString(4, b.getCategory());
            } else {
                pstmt.setString(3, "");
                pstmt.setString(4, "");
            }
            pstmt.setInt(5, doc.getTotalQty());
            pstmt.setInt(6, doc.getAvailableQty());
            pstmt.setString(7, doc.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi cập nhật tài liệu: " + e.getMessage());
        }
    }

    @Override
    public void deleteDocument(String id) throws LibraryException {
        // TODO: Chạy DELETE FROM documents WHERE id = ? qua PreparedStatement.
        String sql = "DELETE FROM documents WHERE id = ?";
        try (PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi xóa tài liệu: " + e.getMessage());
        }
    }

    // ==================== VÙNG 2: BẢNG MEMBERS (TV3) ====================

    private Member mapRowToMember(ResultSet rs) throws SQLException {
        // TODO: Đọc các cột từ ResultSet của bảng members và khởi tạo đối tượng Member.
        String id = rs.getString("id");
        String studentCode = rs.getString("student_code");
        String fullName = rs.getString("full_name");
        String phone = rs.getString("phone");
        String email = rs.getString("email");
        int maxBooks = rs.getInt("max_books");
        return new Member(id, studentCode, fullName, phone, email, maxBooks);
    }

    @Override
    public List<Member> findAllMembers() throws LibraryException {
        // TODO: Chạy SELECT * FROM members qua PreparedStatement và trả về danh sách Member.
        List<Member> members = new java.util.ArrayList<>();
        String sql = "SELECT * FROM members";
        // Chỉ đặt PreparedStatement và ResultSet vào try-with-resources để không làm đóng mất kết nối chung
        try (java.sql.PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                members.add(mapRowToMember(rs));
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi lấy danh sách độc giả: " + e.getMessage());
        }
        return members;
    }

    @Override
    public Member findMemberById(String id) throws LibraryException {
        // TODO: Chạy SELECT ... FROM members WHERE id = ? qua PreparedStatement và trả về Member.
        String sql = "SELECT * FROM members WHERE id = ?";
        try (java.sql.PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToMember(rs);
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi tìm độc giả theo ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Member> searchMembers(String keyword) throws LibraryException {
        // TODO: Chạy SELECT ... FROM members WHERE full_name LIKE ? OR student_code LIKE ? với "%keyword%".
        List<Member> members = new java.util.ArrayList<>();
        String sql = "SELECT * FROM members WHERE full_name LIKE ? OR student_code LIKE ?";
        try (java.sql.PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    members.add(mapRowToMember(rs));
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi tìm kiếm độc giả: " + e.getMessage());
        }
        return members;
    }

    @Override
    public void saveMember(Member member) throws LibraryException {
        // TODO: Chạy INSERT INTO members VALUES (?, ?, ?, ?, ?, ?) qua PreparedStatement.
        String sql = "INSERT INTO members (id, student_code, full_name, phone, email, max_books) VALUES (?, ?, ?, ?, ?, ?)";
        try (java.sql.PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, member.getId());
            pstmt.setString(2, member.getStudentCode());
            pstmt.setString(3, member.getFullName());
            pstmt.setString(4, member.getPhone());
            pstmt.setString(5, member.getEmail());
            pstmt.setInt(6, member.getMaxBooks());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi thêm độc giả: " + e.getMessage());
        }
    }

    @Override
    public void updateMember(Member member) throws LibraryException {
        // TODO: Chạy UPDATE members SET ... WHERE id = ? qua PreparedStatement.
        String sql = "UPDATE members SET student_code = ?, full_name = ?, phone = ?, email = ?, max_books = ? WHERE id = ?";
        try (java.sql.PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, member.getStudentCode());
            pstmt.setString(2, member.getFullName());
            pstmt.setString(3, member.getPhone());
            pstmt.setString(4, member.getEmail());
            pstmt.setInt(5, member.getMaxBooks());
            pstmt.setString(6, member.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi cập nhật độc giả: " + e.getMessage());
        }
    }

    @Override
    public void deleteMember(String id) throws LibraryException {
        // TODO: Chạy DELETE FROM members WHERE id = ? qua PreparedStatement.
        String sql = "DELETE FROM members WHERE id = ?";
        try (java.sql.PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi xóa độc giả: " + e.getMessage());
        }
    }

    // ==================== VÙNG 3: BẢNG LOANS & TRANSACTION (TV2) ====================

    @Override
    public List<LoanRecord> findAllLoans() throws LibraryException {
        // TODO: Chạy SELECT * FROM loans đơn bảng để lấy member_id và document_id,
        // sau đó gọi findMemberById() và findDocumentById() bằng code Java để ghép vào từng LoanRecord.
        List<LoanRecord> loans = new ArrayList<>();
        String sql = "SELECT * FROM loans";

        try (PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int loanId = rs.getInt("loan_id");
                String memberId = rs.getString("member_id");
                String documentId = rs.getString("document_id");
                String borrowDateStr = rs.getString("borrow_date");
                String dueDateStr = rs.getString("due_date");
                String returnDateStr = rs.getString("return_date");
                String status = rs.getString("status");

                LocalDate borrowDate = (borrowDateStr != null) ? LocalDate.parse(borrowDateStr) : null;
                LocalDate dueDate = (dueDateStr != null) ? LocalDate.parse(dueDateStr) : null;
                LocalDate returnDate = (returnDateStr != null) ? LocalDate.parse(returnDateStr) : null;

                Member member = findMemberById(memberId);
                Document document = findDocumentById(documentId);

                LoanRecord record = new LoanRecord(loanId, member, document, borrowDate, dueDate, returnDate, status);
                loans.add(record);
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi lấy danh sách phiếu mượn: " + e.getMessage());
        }
        return loans;
    }

    @Override
    public LoanRecord findLoanById(int loanId) throws LibraryException {
        // TODO: Tìm và trả về đối tượng LoanRecord có mã bằng loanId.
        String sql = "SELECT * FROM loans WHERE loan_id = ?";
        try (PreparedStatement pstmt = SQLiteConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, loanId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("loan_id");
                    String memberId = rs.getString("member_id");
                    String documentId = rs.getString("document_id");

                    String borrowDateStr = rs.getString("borrow_date");
                    String dueDateStr = rs.getString("due_date");
                    String returnDateStr = rs.getString("return_date");
                    String status = rs.getString("status");

                    LocalDate borrowDate = (borrowDateStr != null) ? LocalDate.parse(borrowDateStr) : null;
                    LocalDate dueDate = (dueDateStr != null) ? LocalDate.parse(dueDateStr) : null;
                    LocalDate returnDate = (returnDateStr != null) ? LocalDate.parse(returnDateStr) : null;

                    Member member = findMemberById(memberId);
                    Document document = findDocumentById(documentId);

                    return new LoanRecord(id, member, document, borrowDate, dueDate, returnDate, status);
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi tìm phiếu mượn theo ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public void saveLoanAndDecreaseStock(LoanRecord loan, int newAvailableQty) throws LibraryException {
        // TODO: Tắt autoCommit, thực thi INSERT INTO loans và UPDATE documents SET available_qty = ?
        // trong cùng 1 transaction. Gọi commit() nếu thành công, gọi rollback() và ném LibraryException nếu lỗi.
        String insertLoanSql = "INSERT INTO loans (member_id, document_id, borrow_date, due_date, return_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        String updateDocSql = "UPDATE documents SET available_qty = ? WHERE id = ?";

        Connection conn = SQLiteConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmtLoan = conn.prepareStatement(insertLoanSql)) {
                pstmtLoan.setString(1, loan.getBorrower().getId());
                pstmtLoan.setString(2, loan.getDocument().getId());
                pstmtLoan.setString(3, loan.getBorrowDate() != null ? loan.getBorrowDate().toString() : null);
                pstmtLoan.setString(4, loan.getDueDate() != null ? loan.getDueDate().toString() : null);
                pstmtLoan.setString(5, loan.getReturnDate() != null ? loan.getReturnDate().toString() : null);
                pstmtLoan.setString(6, loan.getStatus());
                pstmtLoan.executeUpdate();
            }

            try (PreparedStatement pstmtDoc = conn.prepareStatement(updateDocSql)) {
                pstmtDoc.setInt(1, newAvailableQty);
                pstmtDoc.setString(2, loan.getDocument().getId());
                pstmtDoc.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                throw new LibraryException("Lỗi khi rollback giao dịch mượn sách: " + rollbackEx.getMessage());
            }
            throw new LibraryException("Lỗi khi lưu phiếu mượn và cập nhật tồn kho: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    @Override
    public void markReturnedAndIncreaseStock(int loanId, LocalDate returnDate,
                                             String documentId, int newAvailableQty) throws LibraryException {
        // TODO: Tắt autoCommit, thực thi UPDATE loans (return_date, status) và UPDATE documents (available_qty)
        // trong cùng 1 transaction. Gọi commit() nếu thành công, gọi rollback() và ném LibraryException nếu lỗi.
        String updateLoanSql = "UPDATE loans SET return_date = ?, status = ? WHERE loan_id = ?";
        String updateDocSql = "UPDATE documents SET available_qty = ? WHERE id = ?";

        java.sql.Connection conn = SQLiteConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmtLoan = conn.prepareStatement(updateLoanSql)) {
                pstmtLoan.setString(1, returnDate != null ? returnDate.toString() : null);
                pstmtLoan.setString(2, "RETURNED");
                pstmtLoan.setInt(3, loanId);
                pstmtLoan.executeUpdate();
            }

            try (PreparedStatement pstmtDoc = conn.prepareStatement(updateDocSql)) {
                pstmtDoc.setInt(1, newAvailableQty);
                pstmtDoc.setString(2, documentId);
                pstmtDoc.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                throw new LibraryException("Lỗi khi rollback giao dịch trả sách: " + rollbackEx.getMessage());
            }
            throw new LibraryException("Lỗi khi cập nhật trả sách và tồn kho: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }
}