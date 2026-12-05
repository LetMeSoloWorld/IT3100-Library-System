// Mức: Vừa — Chương: ngoài đề cương (SQLite/JDBC), Chương 10 — Phụ thuộc: LibraryException.java
package library.repository;

import library.service.LibraryException;

import java.sql.*;

public class SQLiteConnection {
    private static final String DB_URL = "jdbc:sqlite:library.sqlite";
    private static Connection connection = null;

    private SQLiteConnection() {
    }

    public static Connection getConnection() throws LibraryException {
        try {
            if (connection == null || connection.isClosed()) {
                // Thêm dòng này để ép Java nạp Driver SQLite ngay lập tức
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
                initDatabase(connection);
            }
            return connection;
        } catch (ClassNotFoundException e) {
            throw new LibraryException("Chưa nạp thư viện sqlite-jdbc trong Maven (Hãy chuột phải vào pom.xml -> Maven -> Reload project)!", e);
        } catch (SQLException e) {
            throw new LibraryException("Không thể kết nối tới CSDL SQLite: " + e.getMessage(), e);
        }
    }

    private static void initDatabase(Connection conn) throws SQLException {
        // TODO: Chạy lệnh PRAGMA foreign_keys = ON, tạo 3 bảng (documents, members, loans) bằng CREATE TABLE IF NOT EXISTS,
        try(var statement = conn.createStatement()) {
            statement.execute("PRAGMA foreign_keys=ON;");

            statement.execute("CREATE TABLE IF NOT EXISTS documents("+
                    "id TEXT PRIMARY KEY, " +
                    "doc_type TEXT, " +
                    "title TEXT, " +
                    "author TEXT, " +
                    "extra_1 TEXT, " +
                    "extra_2 TEXT, " +
                    "total_qty INTEGER, " +
                    "available_qty INTEGER" +
                    ");");

            statement.execute("CREATE TABLE IF NOT EXISTS members (" +
                    "id TEXT PRIMARY KEY, " +
                    "student_code TEXT, " +
                    "full_name TEXT, " +
                    "phone TEXT, " +
                    "email TEXT, " +
                    "max_books INTEGER" +
                    ");");

            statement.execute("CREATE TABLE IF NOT EXISTS loans (" +
                    "loan_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "member_id TEXT, " +
                    "document_id TEXT, " +
                    "borrow_date TEXT, " +
                    "due_date TEXT, " +
                    "return_date TEXT, " +
                    "status TEXT, " +
                    "FOREIGN KEY(member_id) REFERENCES members(id), " +
                    "FOREIGN KEY(document_id) REFERENCES documents(id)" +
                    ");");

            try (ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM documents;")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    statement.execute("INSERT INTO documents VALUES " +
                            "('B01', 'BOOK', 'Lập trình Hướng đối tượng Java', 'Trịnh Thành Trung', '978-604-1', 'CNTT', 5, 4), " +
                            "('B02', 'BOOK', 'Cấu trúc dữ liệu và Giải thuật', 'Đỗ Trung Tuấn', '978-604-2', 'CNTT', 3, 3), " +
                            "('B03', 'BOOK', 'Giải tích 1', 'Nguyễn Đình Trí', '978-604-3', 'Toán học', 6, 6), " +
                            "('T01', 'THESIS', 'Nghiên cứu hệ thống gợi ý sách', 'Nguyễn Minh Hiếu', 'TS. Lê Văn A', '2025', 2, 1);");

                    statement.execute("INSERT INTO members VALUES " +
                            "('M01', '20251001', 'Nguyễn Văn An', '0912345678', 'an.nv@sis.hust.edu.vn', 5), " +
                            "('M02', '20251002', 'Trần Thị Bình', '0923456789', 'binh.tt@sis.hust.edu.vn', 5), " +
                            "('M03', '20251003', 'Lê Hoàng Cường', '0934567890', 'cuong.lh@sis.hust.edu.vn', 3);");

                    statement.execute("INSERT INTO loans (member_id, document_id, borrow_date, due_date, return_date, status) VALUES " +
                            "('M01', 'B01', '2026-09-25', '2026-10-09', NULL, 'BORROWED'), " +
                            "('M02', 'T01', '2026-10-01', '2026-10-08', NULL, 'BORROWED');");
                }
            }
        }
    }

    public void seedSampleData() throws SQLException {
        if (connection == null) {
            return;
        }

        // 1. Khởi tạo dữ liệu mẫu bảng members
        String insertMemberSql =
                "INSERT OR IGNORE INTO members(id, student_code, full_name, phone, email, max_books) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
        Object[][] membersData = {
                {"M01", "20250001", "Nguyễn Văn An", "0912345678", "an.nv@sis.hust.edu.vn", 5},
                {"M02", "20250002", "Trần Thị Bình", "0923456789", "binh.tt@sis.hust.edu.vn", 5},
                {"M03", "20250003", "Lê Hoàng Cường", "0934567890", "cuong.lh@sis.hust.edu.vn", 3}
        };

        try (PreparedStatement ps = connection.prepareStatement(insertMemberSql)) {
            for (Object[] m : membersData) {
                ps.setString(1, (String) m[0]);
                ps.setString(2, (String) m[1]);
                ps.setString(3, (String) m[2]);
                ps.setString(4, (String) m[3]);
                ps.setString(5, (String) m[4]);
                ps.setInt(6, (Integer) m[5]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        // 2. Khởi tạo dữ liệu mẫu bảng documents (khớp cột total_qty và available_qty)
        String insertDocSql =
                "INSERT OR IGNORE INTO documents(id, doc_type, title, author, extra_1, extra_2, total_qty, available_qty) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] docsData = {
                {"B01", "BOOK", "Lập trình Hướng đối tượng Java", "Trịnh Thành Trung", "978-604-1", "CNTT", 5, 4},
                {"B02", "BOOK", "Cấu trúc dữ liệu và Giải thuật", "Đỗ Trung Tuấn", "978-604-2", "CNTT", 4, 4},
                {"B03", "BOOK", "Giải tích 1", "Nguyễn Đình Trí", "978-604-3", "Toán học", 6, 6},
                {"T01", "THESIS", "Nghiên cứu hệ thống gợi ý sách", "Nguyễn Minh Hiếu", "TS. Lê Văn A", 2025, 2, 1}
        };

        try (PreparedStatement ps = connection.prepareStatement(insertDocSql)) {
            for (Object[] d : docsData) {
                ps.setString(1, (String) d[0]);
                ps.setString(2, (String) d[1]);
                ps.setString(3, (String) d[2]);
                ps.setString(4, (String) d[3]);
                ps.setString(5, (String) d[4]);
                ps.setString(6, (String) d[5]);
                ps.setInt(7, (Integer) d[6]);
                ps.setInt(8, (Integer) d[7]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        // 3. Khởi tạo dữ liệu mẫu bảng loans chỉ khi bảng loans chưa có bản ghi nào
        String countLoansSql = "SELECT COUNT(*) FROM loans";
        try (PreparedStatement countPs = connection.prepareStatement(countLoansSql);
             ResultSet rs = countPs.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertLoanSql =
                        "INSERT INTO loans(member_id, document_id, borrow_date, due_date, return_date, status) " +
                                "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = connection.prepareStatement(insertLoanSql)) {
                    // Phiếu đang mượn (đã trừ 1 ở available_qty của B01: 5 -> 4)
                    ps.setString(1, "M01");
                    ps.setString(2, "B01");
                    ps.setString(3, "2026-11-20");
                    ps.setString(4, "2026-12-04");
                    ps.setString(5, null);
                    ps.setString(6, "BORROWED");
                    ps.addBatch();

                    // Phiếu đã trả (không trừ tồn kho)
                    ps.setString(1, "M02");
                    ps.setString(2, "B02");
                    ps.setString(3, "2026-11-01");
                    ps.setString(4, "2026-11-15");
                    ps.setString(5, "2026-11-14");
                    ps.setString(6, "RETURNED");
                    ps.addBatch();

                    ps.executeBatch();
                }
            }
        }
    }

    public static void closeConnection() {
        // TODO: Kiểm tra nếu connection khác null thì đóng kết nối khi thoát chương trình.
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
            } finally {
                connection = null; // Đảm bảo reset lại trạng thái
            }
        }
    }
}