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
import java.sql.Types;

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

    private static class RawLoanRow {
        final int loanId;
        final String memberId;
        final String documentId;
        final String borrowDate;
        final String dueDate;
        final String returnDate;
        final String status;

        RawLoanRow(int loanId, String memberId, String documentId,
                   String borrowDate, String dueDate, String returnDate, String status) {
            this.loanId = loanId;
            this.memberId = memberId;
            this.documentId = documentId;
            this.borrowDate = borrowDate;
            this.dueDate = dueDate;
            this.returnDate = returnDate;
            this.status = status;
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(value.trim());
    }

    private LoanRecord buildLoanRecord(RawLoanRow row) throws LibraryException {
        Member borrower = findMemberById(row.memberId);
        Document document = findDocumentById(row.documentId);
        return new LoanRecord(
                row.loanId,
                borrower,
                document,
                parseDate(row.borrowDate),
                parseDate(row.dueDate),
                parseDate(row.returnDate),
                row.status
        );
    }

    @Override
    public List<LoanRecord> findAllLoans() throws LibraryException {
        List<RawLoanRow> rawRows = new ArrayList<>();
        String sql = "SELECT loan_id, member_id, document_id, borrow_date, due_date, return_date, status " +
                "FROM loans ORDER BY loan_id ASC";
        Connection conn = SQLiteConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                rawRows.add(new RawLoanRow(
                        rs.getInt("loan_id"),
                        rs.getString("member_id"),
                        rs.getString("document_id"),
                        rs.getString("borrow_date"),
                        rs.getString("due_date"),
                        rs.getString("return_date"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi lấy danh sách phiếu mượn: " + e.getMessage(), e);
        }

        // ResultSet đã đóng hoàn toàn, giờ mới truy vấn ghép Member và Document
        List<LoanRecord> loans = new ArrayList<>(rawRows.size());
        for (RawLoanRow row : rawRows) {
            loans.add(buildLoanRecord(row));
        }
        return loans;
    }

    @Override
    public LoanRecord findLoanById(int loanId) throws LibraryException {
        RawLoanRow rawRow = null;
        String sql = "SELECT loan_id, member_id, document_id, borrow_date, due_date, return_date, status " +
                "FROM loans WHERE loan_id = ?";
        Connection conn = SQLiteConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, loanId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    rawRow = new RawLoanRow(
                            rs.getInt("loan_id"),
                            rs.getString("member_id"),
                            rs.getString("document_id"),
                            rs.getString("borrow_date"),
                            rs.getString("due_date"),
                            rs.getString("return_date"),
                            rs.getString("status")
                    );
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Lỗi khi tìm phiếu mượn theo mã " + loanId + ": " + e.getMessage(), e);
        }

        if (rawRow == null) {
            return null;
        }
        return buildLoanRecord(rawRow);
    }

    @Override
    public void saveLoanAndDecreaseStock(LoanRecord loan, int newAvailableQty) throws LibraryException {
        if (loan == null || loan.getBorrower() == null || loan.getDocument() == null) {
            throw new LibraryException("Thông tin phiếu mượn không hợp lệ (thiếu độc giả hoặc tài liệu).");
        }

        String insertLoanSql = "INSERT INTO loans (member_id, document_id, borrow_date, due_date, return_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        String lastIdSql = "SELECT last_insert_rowid()";
        String decreaseStockSql = "UPDATE documents SET available_qty = available_qty - 1 " +
                "WHERE id = ? AND available_qty > 0";

        Connection conn = SQLiteConnection.getConnection();
        int generatedLoanId = 0;

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement insertStmt = conn.prepareStatement(insertLoanSql)) {
                insertStmt.setString(1, loan.getBorrower().getId());
                insertStmt.setString(2, loan.getDocument().getId());

                LocalDate borrowDate = (loan.getBorrowDate() != null) ? loan.getBorrowDate() : LocalDate.now();
                insertStmt.setString(3, borrowDate.toString());

                if (loan.getDueDate() != null) {
                    insertStmt.setString(4, loan.getDueDate().toString());
                } else {
                    insertStmt.setNull(4, Types.VARCHAR);
                }

                if (loan.getReturnDate() != null) {
                    insertStmt.setString(5, loan.getReturnDate().toString());
                } else {
                    insertStmt.setNull(5, Types.VARCHAR);
                }

                String status = (loan.getStatus() != null && !loan.getStatus().trim().isEmpty())
                        ? loan.getStatus()
                        : LoanRecord.STATUS_BORROWED;
                insertStmt.setString(6, status);

                insertStmt.executeUpdate();
            }

            try (PreparedStatement keyStmt = conn.prepareStatement(lastIdSql);
                 ResultSet rs = keyStmt.executeQuery()) {
                if (rs.next()) {
                    generatedLoanId = rs.getInt(1);
                } else {
                    throw new SQLException("Không thể lấy loan_id vừa tạo từ SQLite.");
                }
            }

            try (PreparedStatement stockStmt = conn.prepareStatement(decreaseStockSql)) {
                stockStmt.setString(1, loan.getDocument().getId());
                int updatedRows = stockStmt.executeUpdate();
                if (updatedRows == 0) {
                    throw new SQLException("Tài liệu mã '" + loan.getDocument().getId()
                            + "' không tồn tại hoặc đã hết bản sẵn có để mượn.");
                }
            }

            conn.commit();
            // Chỉ gán lại loanId vào đối tượng sau khi commit thành công
            loan.setLoanId(generatedLoanId);

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw new LibraryException("Lỗi giao dịch mượn tài liệu: " + e.getMessage(), e);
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
        String checkLoanSql = "SELECT document_id, status FROM loans WHERE loan_id = ?";
        String updateLoanSql = "UPDATE loans SET return_date = ?, status = ? WHERE loan_id = ? AND status = ?";
        String increaseStockSql = "UPDATE documents SET available_qty = available_qty + 1 WHERE id = ?";

        Connection conn = SQLiteConnection.getConnection();

        try {
            conn.setAutoCommit(false);

            String dbDocumentId;
            String currentStatus;
            try (PreparedStatement checkStmt = conn.prepareStatement(checkLoanSql)) {
                checkStmt.setInt(1, loanId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy phiếu mượn mã " + loanId + ".");
                    }
                    dbDocumentId = rs.getString("document_id");
                    currentStatus = rs.getString("status");
                }
            }

            if (!LoanRecord.STATUS_BORROWED.equals(currentStatus)) {
                throw new SQLException("Phiếu mượn mã " + loanId + " không ở trạng thái "
                        + LoanRecord.STATUS_BORROWED + " (hiện tại: " + currentStatus + ").");
            }

            LocalDate actualReturnDate = (returnDate != null) ? returnDate : LocalDate.now();
            try (PreparedStatement updateLoanStmt = conn.prepareStatement(updateLoanSql)) {
                updateLoanStmt.setString(1, actualReturnDate.toString());
                updateLoanStmt.setString(2, LoanRecord.STATUS_RETURNED);
                updateLoanStmt.setInt(3, loanId);
                updateLoanStmt.setString(4, LoanRecord.STATUS_BORROWED);
                int updatedLoans = updateLoanStmt.executeUpdate();
                if (updatedLoans == 0) {
                    throw new SQLException("Không thể cập nhật trạng thái trả cho phiếu mượn mã " + loanId + ".");
                }
            }

            // Ưu tiên dùng document_id thực tế gắn với phiếu mượn trong DB để đảm bảo tính nhất quán
            String targetDocId = (dbDocumentId != null && !dbDocumentId.trim().isEmpty()) ? dbDocumentId : documentId;
            try (PreparedStatement stockStmt = conn.prepareStatement(increaseStockSql)) {
                stockStmt.setString(1, targetDocId);
                int updatedDocs = stockStmt.executeUpdate();
                if (updatedDocs == 0) {
                    throw new SQLException("Không tìm thấy tài liệu mã '" + targetDocId + "' để cộng lại tồn kho.");
                }
            }

            conn.commit();

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw new LibraryException("Lỗi giao dịch trả tài liệu: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    @Override
    public void updateLoanDates(int loanId, LocalDate newBorrowDate, LocalDate newDueDate) throws LibraryException {
        String sql = "UPDATE loans SET borrow_date = ?, due_date = ? WHERE loan_id = ?";
        Connection conn = SQLiteConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newBorrowDate.toString());
            pstmt.setString(2, newDueDate.toString());
            pstmt.setInt(3, loanId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Lỗi cập nhật ngày phiếu mượn #" + loanId + ": " + e.getMessage());
        }
    }
}