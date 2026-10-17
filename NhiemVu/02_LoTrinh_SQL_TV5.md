# LỘ TRÌNH HỌC & CODE SQL DÀNH RIÊNG CHO TV5
**File phụ trách:** `src/main/java/library/repository/SQLiteConnection.java`
**Mục tiêu:** Mở được kết nối tới file `library.sqlite`, tạo sẵn 3 bảng trống và nạp dữ liệu mẫu ban đầu cho cả nhóm dùng.

---

## BƯỚC 1: Thực hành nhìn tận mắt bảng SQLite (Làm trong Tuần 6 - 7)
1. Tải và cài phần mềm **DB Browser for SQLite** (tại `sqlitebrowser.org` - chọn bản Standard Installer for 64-bit Windows).
2. Mở phần mềm lên -> Bấm nút **New Database** (góc trên bên trái) -> Đặt tên là `test.sqlite` -> Bấm **Save** (Nếu hiện bảng hỏi tạo table thì bấm Cancel để tự gõ lệnh).
3. Bấm sang tab **Execute SQL**, copy đoạn lệnh dưới đây dán vào ô trắng rồi bấm nút **Run (hình tam giác xanh)**:

```sql
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS documents (
    id TEXT PRIMARY KEY,
    doc_type TEXT NOT NULL,
    title TEXT NOT NULL,
    author TEXT NOT NULL,
    extra_1 TEXT,
    extra_2 TEXT,
    total_qty INTEGER NOT NULL,
    available_qty INTEGER NOT NULL
);

INSERT INTO documents VALUES ('B01', 'BOOK', 'Lập trình OOP Java', 'Trịnh Thành Trung', '978-604-1', 'CNTT', 5, 4);

SELECT * FROM documents;
````

4. Nhìn kết quả hiện ra ở khung bên dưới và bấm sang tab **Browse Data** để xem bảng `documents` vừa được tạo ra giống hệt bảng Excel như thế nào! (Sau khi thử xong có thể xóa file `test.sqlite` nháp này đi).




## BƯỚC 2: Hiểu 3 lệnh Java nối với SQLite (Chuẩn bị cho Tuần 8)

Để đưa những câu lệnh bạn vừa gõ ở Bước 1 vào file `SQLiteConnection.java`, Java cung cấp cho bạn 3 công cụ trong gói `java.sql.*`:



1. **`Connection conn = DriverManager.getConnection("jdbc:sqlite:library.sqlite");`**

   -> Mở cánh cửa kết nối tới file `library.sqlite` (nếu chưa có file, nó tự tạo file mới).



2. **`Statement stmt = conn.createStatement();`** -> Tạo "người giao liên" để gửi câu lệnh SQL sang SQLite.


    - Khi muốn chạy lệnh tạo bảng hoặc thêm dữ liệu: gọi `stmt.execute("CÂU_LỆNH_SQL");`



3. **`ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM documents;");`**

   -> Đếm xem trong bảng `documents` đã có dòng nào chưa. Nếu `rs.next() && rs.getInt(1) == 0` (tức là bảng đang trống = 0 dòng) thì mới chạy lệnh `INSERT INTO` để nạp dữ liệu mẫu.




## BƯỚC 3: Tự điền code vào `SQLiteConnection.java` (Làm đầu Tuần 8)

Mở file `src/main/java/library/repository/SQLiteConnection.java` trên IntelliJ IDEA và điền 3 hàm theo đúng hướng dẫn `// TODO:`:



1. **Hàm `getConnection()`:**


    - Kiểm tra `if (connection == null || connection.isClosed())` thì gọi `DriverManager.getConnection(DB_URL)` gán vào `connection`, sau đó gọi `initDatabase(connection);`.
        
          
        
    - Bọc trong khối `try - catch (SQLException e)` và ném `throw new LibraryException("...", e);`.



2. **Hàm `initDatabase(Connection conn)`:**


    - Dùng `try (Statement stmt = conn.createStatement())` để chạy:
        
          
        - Lệnh `PRAGMA foreign_keys = ON;`
            
              
            
        - 3 lệnh `CREATE TABLE IF NOT EXISTS` cho 3 bảng `documents`, `members`, `loans` (như cấu trúc ở file `01_MoDau`).
            
              
            
        - Kiểm tra `SELECT COUNT(*) FROM documents;` nếu bằng 0 thì chạy `INSERT INTO` nạp sẵn 3-4 cuốn sách/luận văn, 3 độc giả và 2 phiếu mượn mẫu.



3. **Hàm `closeConnection()`:**


    - Nếu `connection != null` thì gọi `connection.close()` trong khối `try-catch`.
        
          
        
