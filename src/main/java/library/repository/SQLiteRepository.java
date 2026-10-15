package library.repository;

import library.model.Book;
import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.model.Thesis;
import library.service.LibraryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt LibraryRepository làm việc với CSDL SQLite qua PreparedStatement.
 * Nhãn: Ngoài đề cương - Phục vụ CSDL (Kết hợp Chương 7 Interface & Chương 10 Ngoại lệ).
 * Phụ trách: TV1 (Vùng 1), TV3 (Vùng 2), TV2 (Vùng 3)
 */
public class SQLiteRepository implements LibraryRepository {

    // ==================== VÙNG 1: BẢNG DOCUMENTS (Phụ trách: TV1) ====================

    /**
     * Hàm phụ trợ chuyển 1 dòng ResultSet thành đối tượng Book hoặc Thesis (Upcasting - Chương 8.1).
     */
    private Document mapRowToDocument(ResultSet rs) throws SQLException {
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
        List<Document> list = new ArrayList<>();
        String sql = "SELECT id, doc_type, title, author, extra_1, extra_2, total_qty, available_qty FROM documents;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToDocument(rs));
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi đọc danh sách tài liệu: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Document findDocumentById(String id) throws LibraryException {
        String sql = "SELECT id, doc_type, title, author, extra_1, extra_2, total_qty, available_qty FROM documents WHERE id = ?;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToDocument(rs);
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi tìm tài liệu theo mã: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Document> searchDocuments(String keyword) throws LibraryException {
        List<Document> list = new ArrayList<>();
        String sql = "SELECT id, doc_type, title, author, extra_1, extra_2, total_qty, available_qty " +
                     "FROM documents WHERE title LIKE ? OR author LIKE ?;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToDocument(rs));
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi tìm kiếm tài liệu: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void saveDocument(Document doc) throws LibraryException {
        String sql = "INSERT INTO documents (id, doc_type, title, author, extra_1, extra_2, total_qty, available_qty) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?);";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, doc.getId());
            pstmt.setString(2, doc.getTypeLabel());
            pstmt.setString(3, doc.getTitle());
            pstmt.setString(4, doc.getAuthor());
            if (doc instanceof Thesis) {
                Thesis t = (Thesis) doc; // Downcasting - Chương 8.1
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
            throw new LibraryException("Lỗi CSDL khi thêm tài liệu mới: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateDocument(Document doc) throws LibraryException {
        String sql = "UPDATE documents SET title = ?, author = ?, extra_1 = ?, extra_2 = ?, total_qty = ?, available_qty = ? WHERE id = ?;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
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
            throw new LibraryException("Lỗi CSDL khi cập nhật tài liệu: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteDocument(String id) throws LibraryException {
        String sql = "DELETE FROM documents WHERE id = ?;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi xóa tài liệu: " + e.getMessage(), e);
        }
    }

    // ==================== VÙNG 2: BẢNG MEMBERS (Phụ trách: TV3) ====================

    private Member mapRowToMember(ResultSet rs) throws SQLException {
        return new Member(
                rs.getString("id"),
                rs.getString("student_code"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getInt("max_books")
        );
    }

    @Override
    public List<Member> findAllMembers() throws LibraryException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT id, student_code, full_name, phone, email, max_books FROM members;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToMember(rs));
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi đọc danh sách độc giả: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Member findMemberById(String id) throws LibraryException {
        String sql = "SELECT id, student_code, full_name, phone, email, max_books FROM members WHERE id = ?;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToMember(rs);
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi tìm độc giả theo mã: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Member> searchMembers(String keyword) throws LibraryException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT id, student_code, full_name, phone, email, max_books " +
                     "FROM members WHERE full_name LIKE ? OR student_code LIKE ?;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToMember(rs));
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi tìm kiếm độc giả: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void saveMember(Member member) throws LibraryException {
        String sql = "INSERT INTO members (id, student_code, full_name, phone, email, max_books) VALUES (?, ?, ?, ?, ?, ?);";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, member.getId());
            pstmt.setString(2, member.getStudentCode());
            pstmt.setString(3, member.getFullName());
            pstmt.setString(4, member.getPhone());
            pstmt.setString(5, member.getEmail());
            pstmt.setInt(6, member.getMaxBooks());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi thêm độc giả mới: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateMember(Member member) throws LibraryException {
        String sql = "UPDATE members SET student_code = ?, full_name = ?, phone = ?, email = ?, max_books = ? WHERE id = ?;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, member.getStudentCode());
            pstmt.setString(2, member.getFullName());
            pstmt.setString(3, member.getPhone());
            pstmt.setString(4, member.getEmail());
            pstmt.setInt(5, member.getMaxBooks());
            pstmt.setString(6, member.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi cập nhật độc giả: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteMember(String id) throws LibraryException {
        String sql = "DELETE FROM members WHERE id = ?;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi xóa độc giả: " + e.getMessage(), e);
        }
    }

    // ==================== VÙNG 3: BẢNG LOANS & TRANSACTION (Phụ trách: TV2) ====================

    /**
     * Đọc danh sách phiếu mượn từ bảng loans (Không dùng JOIN).
     * Tạo đối tượng giữ mã member_id và document_id để LibraryService ghép đối tượng đầy đủ bằng code Java.
     */
    @Override
    public List<LoanRecord> findAllLoans() throws LibraryException {
        List<LoanRecord> rawLoans = new ArrayList<>();
        String sql = "SELECT loan_id, member_id, document_id, borrow_date, due_date, return_date, status FROM loans;";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                int loanId = rs.getInt("loan_id");
                String memberId = rs.getString("member_id");
                String docId = rs.getString("document_id");
                LocalDate borrowDate = LocalDate.parse(rs.getString("borrow_date"));
                LocalDate dueDate = LocalDate.parse(rs.getString("due_date"));
                String retStr = rs.getString("return_date");
                LocalDate returnDate = (retStr != null && !retStr.isEmpty()) ? LocalDate.parse(retStr) : null;
                String status = rs.getString("status");

                // Tạo đối tượng tạm giữ ID, sau đó ghép đầy đủ bằng code Java
                Member mStub = new Member(memberId, "", "", "", "");
                Book dStub = new Book(docId, "", "", "", "", 0);
                rawLoans.add(new LoanRecord(loanId, mStub, dStub, borrowDate, dueDate, returnDate, status));
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi CSDL khi đọc danh sách phiếu mượn: " + e.getMessage(), e);
        }

        // Ghép đối tượng Member và Document thực tế vào từng LoanRecord bằng code Java (Kết tập - Chương 6.2)
        for (LoanRecord loan : rawLoans) {
            Member fullMember = findMemberById(loan.getBorrower().getId());
            Document fullDoc = findDocumentById(loan.getDocument().getId());
            loan.setBorrower(fullMember);
            loan.setDocument(fullDoc);
        }
        return rawLoans;
    }

    @Override
    public LoanRecord findLoanById(int loanId) throws LibraryException {
        for (LoanRecord loan : findAllLoans()) {
            if (loan.getLoanId() == loanId) {
                return loan;
            }
        }
        return null;
    }

    /**
     * Giao dịch (Transaction) Mượn tài liệu: Chạy INSERT vào loans và UPDATE giảm kho trong cùng 1 transaction.
     */
    @Override
    public void saveLoanAndDecreaseStock(LoanRecord loan, int newAvailableQty) throws LibraryException {
        String insertLoanSql = "INSERT INTO loans (member_id, document_id, borrow_date, due_date, return_date, status) " +
                               "VALUES (?, ?, ?, ?, NULL, ?);";
        String updateDocSql = "UPDATE documents SET available_qty = ? WHERE id = ?;";

        Connection conn = SQLiteConnection.getConnection();
        try {
            conn.setAutoCommit(false); // Bắt đầu Transaction
            try (PreparedStatement pLoan = conn.prepareStatement(insertLoanSql);
                 PreparedStatement pDoc = conn.prepareStatement(updateDocSql)) {

                pLoan.setString(1, loan.getBorrower().getId());
                pLoan.setString(2, loan.getDocument().getId());
                pLoan.setString(3, loan.getBorrowDate().toString());
                pLoan.setString(4, loan.getDueDate().toString());
                pLoan.setString(5, LoanRecord.STATUS_BORROWED);
                pLoan.executeUpdate();

                pDoc.setInt(1, newAvailableQty);
                pDoc.setString(2, loan.getDocument().getId());
                pDoc.executeUpdate();

                conn.commit(); // Xác nhận thành công cả 2 lệnh
            } catch (SQLException e) {
                conn.rollback(); // Hoàn tác nếu 1 trong 2 lệnh gặp lỗi
                throw new LibraryException("Giao dịch mượn sách thất bại (đã rollback): " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi quản lý transaction khi mượn sách: " + e.getMessage(), e);
        }
    }

    /**
     * Giao dịch (Transaction) Trả tài liệu: Chạy UPDATE trạng thái phiếu mượn và UPDATE tăng kho.
     */
    @Override
    public void markReturnedAndIncreaseStock(int loanId, LocalDate returnDate,
                                             String documentId, int newAvailableQty) throws LibraryException {
        String updateLoanSql = "UPDATE loans SET return_date = ?, status = ? WHERE loan_id = ?;";
        String updateDocSql = "UPDATE documents SET available_qty = ? WHERE id = ?;";

        Connection conn = SQLiteConnection.getConnection();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement pLoan = conn.prepareStatement(updateLoanSql);
                 PreparedStatement pDoc = conn.prepareStatement(updateDocSql)) {

                pLoan.setString(1, returnDate.toString());
                pLoan.setString(2, LoanRecord.STATUS_RETURNED);
                pLoan.setInt(3, loanId);
                pLoan.executeUpdate();

                pDoc.setInt(1, newAvailableQty);
                pDoc.setString(2, documentId);
                pDoc.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new LibraryException("Giao dịch trả sách thất bại (đã rollback): " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi quản lý transaction khi trả sách: " + e.getMessage(), e);
        }
    }
}