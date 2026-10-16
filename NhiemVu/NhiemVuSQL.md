## BƯỚC 0: CHUẨN BỊ MÔI TRƯỜNG KỸ THUẬT

**1. Tải phần mềm xem CSDL (Dành cho cả nhóm):**
Tất cả mọi người tải và cài đặt phần mềm **DB Browser for SQLite** (tại trang chủ `sqlitebrowser.org`). Nó giống như Excel, giúp chúng ta mở file `library.sqlite` ra để xem tận mắt các bảng và dữ liệu bên trong.

**2. Cài thư viện kết nối (Chỉ cần 1 người làm trên IntelliJ rồi đẩy code lên Git):**
Mở file `pom.xml`, tìm đến thẻ `<dependencies>` (nếu chưa có thì tự gõ thêm) và dán đoạn mã này vào để Java biết cách làm việc với SQLite:

```xml
<dependencies>
    <!-- Thư viện SQLite JDBC -->
    <dependency>
        <groupId>org.xerial</groupId>
        <artifactId>sqlite-jdbc</artifactId>
        <version>3.45.1.0</version>
    </dependency>
</dependencies>

```

Sau khi dán, IntelliJ sẽ hiện một icon nhỏ hình chữ **"M" (hoặc nút Reload) có mũi tên xoay tròn** ở góc trên bên phải màn hình code. Bấm vào đó để tải thư viện về.

---

## BÀI 1: TỒN TẠI VỚI SQL (DÀNH CHO CẢ NHÓM)

Để làm việc với file `.sqlite`, anh em chỉ cần nắm 3 khái niệm cốt lõi:

* **Bảng (Table):** Giống hệt 1 sheet trong Excel. Mỗi cột là một thuộc tính (VD: Tên, Mã SV), mỗi hàng là 1 dữ liệu cụ thể (VD: Thông tin của 1 người). Chúng ta có 3 bảng: `documents`, `members`, `loans`.
* **Khóa chính (Primary Key - PK):** Là số Căn cước công dân của mỗi hàng. Khóa chính không bao giờ được trùng nhau. Trong bảng `documents`, mã sách `id` chính là Khóa chính.
* **Khóa ngoại (Foreign Key - FK):** Là cái còng tay liên kết các bảng với nhau. Khi tạo một phiếu mượn (bảng `loans`), bạn phải điền `member_id`. Hệ thống sẽ ép buộc cái `member_id` này **phải có thật** bên bảng `members`. Không thể cho một người ma mượn sách. Lệnh `PRAGMA foreign_keys = ON;` chính là để bật tính năng kiểm tra nghiêm ngặt này.

**Thực hành:**
Mở DB Browser, chọn **"New Database"**, lưu tên file là `library.sqlite`. Chuyển sang tab **"Execute SQL"** và thử gõ một vài trong 8 câu lệnh thần thánh của nhóm để xem nó hoạt động thế nào (ví dụ: gõ lệnh `CREATE TABLE...` rồi xem bảng xuất hiện ở tab Database Structure).

---

## BÀI 2: KHỞI TẠO NỀN MÓNG (DÀNH RIÊNG CHO TV5)

TV5 là người chạy code đầu tiên để tạo file `library.sqlite` cho cả nhóm xài. Bạn cần hiểu 2 "nhân viên" của Java:

* `DriverManager.getConnection(url)`: Cánh cửa kết nối. Bạn đưa đường dẫn file `.sqlite`, nó sẽ mở file đó ra. Nếu file chưa tồn tại, nó tự động tạo file mới.
* `Statement`: Người giao liên. Nó cầm câu chữ SQL (dạng String) từ Java, chạy sang SQLite để bắt thực thi, rồi báo kết quả về.

**Nhiệm vụ của TV5:**
Tạo file `SQLiteConnection.java` trong thư mục `src` và copy toàn bộ đoạn code dưới đây. Code này sẽ tạo sẵn 3 bảng, bật khóa ngoại, và nạp sẵn 1 quyển sách + 1 độc giả (tên Hải) để các thành viên khác có dữ liệu test.

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class SQLiteConnection {
    // Biến static này giữ cánh cửa kết nối mở xuyên suốt quá trình chạy app
    private static Connection conn = null;

    public static Connection getConnection() {
        if (conn == null) {
            try {
                // 1. Chỉ định tên file CSDL. Nó sẽ được tạo ra ngay trong thư mục gốc dự án
                String url = "jdbc:sqlite:library.sqlite";
                conn = DriverManager.getConnection(url);
                
                // 2. Dùng Statement để gửi lệnh SQL setup ban đầu
                try (Statement stmt = conn.createStatement()) {
                    // Bật tính năng kiểm tra Khóa ngoại
                    stmt.execute("PRAGMA foreign_keys = ON;");
                    
                    // Tạo bảng Sách/Luận văn
                    stmt.execute("CREATE TABLE IF NOT EXISTS documents (" +
                            "id TEXT PRIMARY KEY, doc_type TEXT, title TEXT, author TEXT, " +
                            "extra_1 TEXT, extra_2 TEXT, total_qty INTEGER, available_qty INTEGER)");
                    
                    // Tạo bảng Độc giả
                    stmt.execute("CREATE TABLE IF NOT EXISTS members (" +
                            "id TEXT PRIMARY KEY, student_code TEXT UNIQUE, full_name TEXT, " +
                            "phone TEXT, email TEXT, max_books INTEGER)");
                    
                    // Tạo bảng Phiếu mượn
                    stmt.execute("CREATE TABLE IF NOT EXISTS loans (" +
                            "loan_id INTEGER PRIMARY KEY AUTOINCREMENT, member_id TEXT, " +
                            "document_id TEXT, borrow_date TEXT, due_date TEXT, return_date TEXT, " +
                            "status TEXT, " +
                            "FOREIGN KEY(member_id) REFERENCES members(id), " +
                            "FOREIGN KEY(document_id) REFERENCES documents(id))");
                    
                    // 3. Nạp dữ liệu mẫu nếu bảng documents đang trống
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM documents");
                    if (rs.next() && rs.getInt(1) == 0) {
                        stmt.execute("INSERT INTO documents VALUES ('DOC01', 'BOOK', 'Lập trình Java', 'Nhiều tác giả', '123456789', 'IT', 5, 5)");
                        stmt.execute("INSERT INTO members VALUES ('MEM01', '20230001', 'Nguyen Hoang Hai', '0987654321', 'hai@email.com', 5)");
                        System.out.println("Đã khởi tạo CSDL và nạp dữ liệu mẫu thành công!");
                    }
                }
            } catch (Exception e) {
                System.out.println("Lỗi kết nối CSDL: " + e.getMessage());
            }
        }
        return conn;
    }
}

```

