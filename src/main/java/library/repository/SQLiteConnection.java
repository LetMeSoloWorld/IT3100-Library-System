// Mức: Vừa — Chương: ngoài đề cương (SQLite/JDBC), Chương 10 — Phụ thuộc: LibraryException.java
package library.repository;

import library.service.LibraryException;

import java.sql.*;
import java.time.LocalDate;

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
        try (var statement = conn.createStatement()) {
            statement.execute("PRAGMA foreign_keys=ON;");

            statement.execute("CREATE TABLE IF NOT EXISTS documents(" +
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
                    seedSampleData(conn);
                }
            }
        }
    }

    public static void seedSampleData(Connection conn) throws SQLException {
        if (conn == null) {
            return;
        }

        // 1. Khởi tạo dữ liệu mẫu bảng members (5 độc giả)
        String insertMemberSql =
                "INSERT OR IGNORE INTO members(id, student_code, full_name, phone, email, max_books) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
        Object[][] membersData = {
                {"M01", "20250001", "Nguyễn Văn An", "0912345678", "an.nv@sis.hust.edu.vn", 5},
                {"M02", "20250002", "Trần Thị Bình", "0923456789", "binh.tt@sis.hust.edu.vn", 5},
                {"M03", "20250003", "Lê Hoàng Cường", "0934567890", "cuong.lh@sis.hust.edu.vn", 3},
                {"M04", "20250004", "Phạm Minh Đức", "0945678901", "duc.pm@sis.hust.edu.vn", 4},
                {"M05", "20250005", "Vũ Thu Hà", "0956789012", "ha.vt@sis.hust.edu.vn", 4}
        };

        try (PreparedStatement ps = conn.prepareStatement(insertMemberSql)) {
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

        // 2. Khởi tạo dữ liệu mẫu bảng documents (10 tài liệu: 7 Sách, 3 Luận văn)
        // available_qty đã trừ khớp với 4 phiếu đang ở trạng thái BORROWED bên dưới (B01: -2, B03: -1, T01: -1)
        String insertDocSql =
                "INSERT OR IGNORE INTO documents(id, doc_type, title, author, extra_1, extra_2, total_qty, available_qty) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] docsData = {
                {"B01", "BOOK", "Lập trình Hướng đối tượng Java", "Trịnh Thành Trung", "978-604-1", "CNTT", 5, 3},
                {"B02", "BOOK", "Cấu trúc dữ liệu và Giải thuật", "Đỗ Trung Tuấn", "978-604-2", "CNTT", 4, 4},
                {"B03", "BOOK", "Giải tích 1", "Nguyễn Đình Trí", "978-604-3", "Toán học", 6, 5},
                {"B04", "BOOK", "Kiến trúc máy tính", "David A. Patterson", "978-604-4", "CNTT", 4, 4},
                {"B05", "BOOK", "Xác suất thống kê", "Tống Đình Quỳ", "978-604-5", "Toán học", 5, 5},
                {"B06", "BOOK", "Hệ cơ sở dữ liệu", "Abraham Silberschatz", "978-604-6", "CNTT", 4, 4},
                {"B07", "BOOK", "Mạng máy tính", "James F. Kurose", "978-604-7", "CNTT", 3, 3},
                {"T01", "THESIS", "Nghiên cứu hệ thống gợi ý sách", "Nguyễn Minh Hiếu", "TS. Lê Văn A", "2025", 2, 1},
                {"T02", "THESIS", "Ứng dụng Deep Learning trong ảnh y khoa", "Phạm Quang Huy", "PGS.TS. Trần Văn B", "2025", 2, 2},
                {"T03", "THESIS", "Tối ưu hóa định tuyến mạng cảm biến IoT", "Đỗ Lan Anh", "TS. Nguyễn Thị C", "2026", 2, 2}
        };

        try (PreparedStatement ps = conn.prepareStatement(insertDocSql)) {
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

        // 3. Khởi tạo dữ liệu mẫu bảng loans (9 phiếu: 5 RETURNED, 2 BORROWED đúng hạn, 2 OVERDUE)
        String countLoansSql = "SELECT COUNT(*) FROM loans";
        try (PreparedStatement countPs = conn.prepareStatement(countLoansSql);
             ResultSet rs = countPs.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                LocalDate today = LocalDate.now();
                String insertLoanSql =
                        "INSERT INTO loans(member_id, document_id, borrow_date, due_date, return_date, status) " +
                                "VALUES (?, ?, ?, ?, ?, ?)";

                String[][] loansData = {
                        // M01: 1 OVERDUE (B01, quá hạn 4 ngày) + 1 RETURNED muộn (B04) -> 70 điểm (Cảnh cáo)
                        {"M01", "B01", today.minusDays(18).toString(), today.minusDays(4).toString(), null, "BORROWED"},
                        {"M01", "B04", today.minusDays(35).toString(), today.minusDays(21).toString(), today.minusDays(18).toString(), "RETURNED"},

                        // M02: 4 RETURNED đúng hạn + 1 BORROWED đúng hạn (B03) -> 120 điểm (Uy tín)
                        {"M02", "B02", today.minusDays(40).toString(), today.minusDays(26).toString(), today.minusDays(28).toString(), "RETURNED"},
                        {"M02", "B01", today.minusDays(30).toString(), today.minusDays(16).toString(), today.minusDays(18).toString(), "RETURNED"},
                        {"M02", "B02", today.minusDays(22).toString(), today.minusDays(8).toString(), today.minusDays(10).toString(), "RETURNED"},
                        {"M02", "T02", today.minusDays(15).toString(), today.minusDays(8).toString(), today.minusDays(9).toString(), "RETURNED"},
                        {"M02", "B03", today.minusDays(3).toString(), today.plusDays(11).toString(), null, "BORROWED"},

                        // M03: 1 BORROWED đúng hạn (B01) -> 100 điểm (Bình thường)
                        {"M03", "B01", today.minusDays(2).toString(), today.plusDays(12).toString(), null, "BORROWED"},

                        // M04: 1 OVERDUE Luận văn (T01, quá hạn 3 ngày) -> 85 điểm (Bình thường)
                        {"M04", "T01", today.minusDays(10).toString(), today.minusDays(3).toString(), null, "BORROWED"}
                };

                try (PreparedStatement ps = conn.prepareStatement(insertLoanSql)) {
                    for (String[] l : loansData) {
                        ps.setString(1, l[0]);
                        ps.setString(2, l[1]);
                        ps.setString(3, l[2]);
                        ps.setString(4, l[3]);
                        if (l[4] == null) {
                            ps.setNull(5, Types.VARCHAR);
                        } else {
                            ps.setString(5, l[4]);
                        }
                        ps.setString(6, l[5]);
                        ps.addBatch();
                    }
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