// Mức: Vừa — Chương: ngoài đề cương (SQLite/JDBC), Chương 10 — Phụ thuộc: LibraryException.java
package library.repository;

import library.service.LibraryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
        // và kiểm tra nếu bảng documents trống thì INSERT dữ liệu mẫu ban đầu.
        throw new UnsupportedOperationException("TODO");
    }

    public static void closeConnection() {
        // TODO: Kiểm tra nếu connection khác null thì đóng kết nối khi thoát chương trình.
        throw new UnsupportedOperationException("TODO");
    }
}