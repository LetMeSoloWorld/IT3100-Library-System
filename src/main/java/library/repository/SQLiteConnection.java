package library.repository;

import library.service.LibraryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Lớp quản lý kết nối JDBC tới file SQLite (library.sqlite).
 * Nhãn: Ngoài đề cương - Phục vụ CSDL.
 * Giữ một kết nối mở xuyên suốt phiên làm việc để bảo toàn hiệu lực của PRAGMA foreign_keys = ON.
 * Phụ trách: TV5
 */
public class SQLiteConnection {
    private static final String DB_URL = "jdbc:sqlite:library.sqlite";
    private static Connection connection = null;

    private SQLiteConnection() {
    }

    /**
     * Lấy kết nối SQLite đang mở. Nếu chưa khởi tạo thì mở kết nối và tạo bảng một lần duy nhất.
     */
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

    /**
     * Bật khóa ngoại, tạo 3 bảng nếu chưa có, và chỉ nạp dữ liệu mẫu khi bảng đang trống.
     */
    private static void initDatabase(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // 1. Bật lưới an toàn khóa ngoại của SQLite
            stmt.execute("PRAGMA foreign_keys = ON;");

            // 2. Tạo 3 bảng cơ bản (documents dùng chung cho cả Book và Thesis)
            stmt.execute("CREATE TABLE IF NOT EXISTS documents (" +
                    "id TEXT PRIMARY KEY, " +
                    "doc_type TEXT NOT NULL, " +
                    "title TEXT NOT NULL, " +
                    "author TEXT NOT NULL, " +
                    "extra_1 TEXT, " +
                    "extra_2 TEXT, " +
                    "total_qty INTEGER NOT NULL, " +
                    "available_qty INTEGER NOT NULL);");

            stmt.execute("CREATE TABLE IF NOT EXISTS members (" +
                    "id TEXT PRIMARY KEY, " +
                    "student_code TEXT UNIQUE NOT NULL, " +
                    "full_name TEXT NOT NULL, " +
                    "phone TEXT, " +
                    "email TEXT, " +
                    "max_books INTEGER NOT NULL);");

            stmt.execute("CREATE TABLE IF NOT EXISTS loans (" +
                    "loan_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "member_id TEXT NOT NULL, " +
                    "document_id TEXT NOT NULL, " +
                    "borrow_date TEXT NOT NULL, " +
                    "due_date TEXT NOT NULL, " +
                    "return_date TEXT, " +
                    "status TEXT NOT NULL, " +
                    "FOREIGN KEY(member_id) REFERENCES members(id), " +
                    "FOREIGN KEY(document_id) REFERENCES documents(id));");

            // 3. Kiểm tra nếu bảng documents đang trống thì mới nạp dữ liệu mẫu (Seed Data)
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM documents;")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute("INSERT INTO documents VALUES " +
                            "('B01', 'BOOK', 'Lập trình Hướng đối tượng Java', 'Trịnh Thành Trung', '978-604-1', 'CNTT', 5, 4), " +
                            "('B02', 'BOOK', 'Cấu trúc dữ liệu và Giải thuật', 'Đỗ Trung Tuấn', '978-604-2', 'CNTT', 3, 3), " +
                            "('B03', 'BOOK', 'Giải tích 1', 'Nguyễn Đình Trí', '978-604-3', 'Toán học', 6, 6), " +
                            "('T01', 'THESIS', 'Nghiên cứu hệ thống gợi ý sách', 'Nguyễn Minh Hiếu', 'TS. Lê Văn A', '2025', 2, 1);");

                    stmt.execute("INSERT INTO members VALUES " +
                            "('M01', '20251001', 'Nguyễn Văn An', '0912345678', 'an.nv@sis.hust.edu.vn', 5), " +
                            "('M02', '20251002', 'Trần Thị Bình', '0923456789', 'binh.tt@sis.hust.edu.vn', 5), " +
                            "('M03', '20251003', 'Lê Hoàng Cường', '0934567890', 'cuong.lh@sis.hust.edu.vn', 3);");

                    // Tạo sẵn 2 phiếu mượn quá hạn (1 Book, 1 Thesis) để kiểm thử tính phạt đa hình
                    stmt.execute("INSERT INTO loans (member_id, document_id, borrow_date, due_date, return_date, status) VALUES " +
                            "('M01', 'B01', '2026-09-25', '2026-10-09', NULL, 'BORROWED'), " +
                            "('M02', 'T01', '2026-10-01', '2026-10-08', NULL, 'BORROWED');");
                }
            }
        }
    }

    /**
     * Đóng kết nối khi kết thúc chương trình.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }
}