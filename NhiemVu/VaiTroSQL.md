### PHÂN CÔNG NHIỆM VỤ SQL / DATABASE CHO TỪNG THÀNH VIÊN

#### 1. TV5 (Phụ trách Khởi tạo CSDL & Bảng tổng quan)

- **Phải cover cái gì?**

    - Viết file `SQLiteConnection.java` để mở kết nối JDBC tới file `library.sqlite`.

    - Chạy câu lệnh bật khóa ngoại: `PRAGMA foreign_keys = ON;`.

    - Chạy câu lệnh tạo 3 bảng (`documents`, `members`, `loans`) bằng cú pháp `CREATE TABLE IF NOT EXISTS`.

    - Viết đoạn code kiểm tra bảng trống `SELECT COUNT(*)` và chạy câu lệnh `INSERT` để nạp sẵn dữ liệu mẫu (Seed Data) khi ứng dụng khởi động lần đầu.

- **Số lượng câu lệnh SQL phải cover:** 3 loại (`PRAGMA`, `CREATE TABLE`, `INSERT`).


#### 2. TV1 (Nhóm trưởng — Phụ trách CSDL bảng Tài liệu `documents`)

- **Phải cover cái gì?**

    - Viết toàn bộ các hàm thao tác CSDL trong `SQLiteRepository` cho phần Sách và Luận văn (Bảng `documents`).

    - Cụ thể gồm: Lấy tất cả (`SELECT`), Tìm theo mã (`SELECT ... WHERE id = ?`), Thêm mới (`INSERT`), Cập nhật (`UPDATE`), Xóa (`DELETE` có chặn khi đang mượn), và Tìm kiếm gần đúng (`SELECT ... WHERE title LIKE ?`).

    - _Lưu ý xử lý OOP:_ Phải viết hàm `mapRowToDocument` để đọc cột `doc_type` từ CSDL, nếu là `"BOOK"` thì tạo đối tượng `Book`, nếu là `"THESIS"` thì tạo đối tượng `Thesis` (Upcasting - Chương 8).

- **Số lượng câu lệnh SQL phải cover:** 5 loại (`SELECT`, `SELECT ... WHERE`, `LIKE`, `UPDATE`, `DELETE`).


#### 3. TV3 (Phụ trách CSDL bảng Độc giả `members`)

- **Phải cover cái gì?**

    - Viết toàn bộ các hàm thao tác CSDL trong `SQLiteRepository` cho phần Độc giả (Bảng `members`).

    - Cụ thể gồm: Lấy danh sách độc giả (`SELECT`), Tìm độc giả theo mã (`SELECT ... WHERE id = ?`), Thêm độc giả (`INSERT`), Sửa thông tin (`UPDATE`), Xóa độc giả (`DELETE` có chặn khi đang giữ sách), và Tìm kiếm độc giả (`SELECT ... WHERE full_name LIKE ?`).

- **Số lượng câu lệnh SQL phải cover:** 5 loại tương tự như phần Tài liệu, áp dụng riêng cho bảng `members`.


#### 4. TV2 (Phụ trách CSDL bảng Phiếu mượn `loans` & Giao dịch Transaction)

- **Phải cover cái gì?**

    - Đây là phần **nặng ký nhất**, chịu trách nhiệm viết các hàm truy vấn bảng `loans` và đặc biệt là cơ chế **Transaction (Giao dịch nguyên tử)**.

    - **Hàm 1 (Mượn sách):** Phải viết đoạn code tắt chế độ tự động lưu (`conn.setAutoCommit(false)`), thực hiện đồng thời 2 lệnh: `INSERT` thêm dòng vào bảng `loans` VÀ `UPDATE` giảm `available_qty` của bảng `documents` xuống 1. Nếu mọi thứ OK thì gọi `conn.commit()`, nếu có lỗi thì gọi `conn.rollback()`.

    - **Hàm 2 (Trả sách):** Tắt `autoCommit`, thực hiện đồng thời: `UPDATE` bảng `loans` (ghi nhận ngày trả, đổi trạng thái thành `"RETURNED"`) VÀ `UPDATE` tăng `available_qty` của tài liệu lên 1, sau đó `commit` hoặc `rollback`.

    - **Hàm 3 (Đọc phiếu mượn):** Viết lệnh `SELECT * FROM loans;`, sau đó dùng code Java để gọi `findMemberById` và `findDocumentById` lắp ghép vào `LoanRecord` (không dùng `JOIN`).

- **Số lượng câu lệnh SQL phải cover:** `SELECT`, `INSERT`, `UPDATE` kết hợp lập trình Transaction (`setAutoCommit`, `commit`, `rollback`).


#### 5. TV4 (Không phải gõ SQL — Phụ trách Ngoại lệ & RAM)

- **Phải cover cái gì?**

    - **0 dòng SQL.** TV4 tập trung hoàn toàn vào việc viết lớp ngoại lệ `LibraryException.java` và viết kho lưu trữ tạm trên bộ nhớ RAM (`InMemoryRepository.java` dùng `ArrayList`) để nhóm có cái test giao diện ngay từ Tuần 7 trước khi lắp CSDL SQLite vào.


### TÓM LẠI: ANH EM TRONG NHÓM CẦN HỌC VÀ GÕ NHỮNG GÌ?

Khi bạn đưa lộ trình này sang cửa sổ chat Gemini mới cho TV2, TV3, TV5 đọc, các bạn ấy sẽ nhận ra mình chỉ cần học **đúng một khuôn mẫu `PreparedStatement` duy nhất** lặp đi lặp lại:

Java

```
// Khung mẫu chung mà TV1, TV2, TV3, TV5 đều phải dùng:
String sql = "CÂU_LỆNH_SQL_Ở_ĐÂY (? , ?)";
Connection conn = SQLiteConnection.getConnection();
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, "giá_trị_1");
    pstmt.setInt(2, 10);
    // Nếu là câu lấy dữ liệu (SELECT):
    try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
            // Đọc dữ liệu ra...
        }
    }
    // Nếu là câu thay đổi dữ liệu (INSERT/UPDATE/DELETE):
    // pstmt.executeUpdate();
} catch (SQLException e) {
    throw new LibraryException("Lỗi CSDL: " + e.getMessage(), e);
}
```