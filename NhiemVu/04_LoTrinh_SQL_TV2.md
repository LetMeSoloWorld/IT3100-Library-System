# LỘ TRÌNH HỌC & CODE SQL DÀNH RIÊNG CHO TV2 (MƯỢN / TRẢ & TRANSACTION)
**File phụ trách:** `src/main/java/library/repository/SQLiteRepository.java` (**VÙNG 3: BẢNG LOANS**)
**Mục tiêu:** Đọc danh sách phiếu mượn (ghép đối tượng bằng code Java) và viết 2 hàm Giao dịch (Transaction) cho Mượn sách và Trả sách.

---

## BƯỚC 1: Hiểu khái niệm "Transaction" (Giao dịch nguyên tử) trong 1 phút
Khi một sinh viên mượn 1 cuốn sách, trong CSDL phải xảy ra **2 câu lệnh SQL cùng lúc**:
- **Lệnh 1:** `INSERT INTO loans ...` (Ghi thêm 1 phiếu mượn mới vào bảng `loans`).
- **Lệnh 2:** `UPDATE documents SET available_qty = ? WHERE id = ?` (Trừ số lượng sách trong kho đi 1).

**Vấn đề:** Chuyện gì xảy ra nếu Lệnh 1 chạy xong xuôi, nhưng đến Lệnh 2 thì máy tính bị lỗi? Khi đó phiếu mượn đã được tạo ra, nhưng số lượng sách trong kho lại không bị trừ -> Dữ liệu bị sai lệch!
**Giải pháp (Transaction):** Gom 2 lệnh đó vào một cái hộp an toàn bằng 3 dòng lệnh của `Connection`:
1. `conn.setAutoCommit(false);` -> Tạm thời chưa lưu vĩnh viễn vào ổ cứng.
2. Chạy Lệnh 1 và Lệnh 2.
3. Nếu cả 2 cùng chạy trót lọt -> Gọi **`conn.commit();`** (Xác nhận lưu cả 2).
4. Nếu 1 trong 2 bị lỗi (nhảy vào `catch`) -> Gọi **`conn.rollback();`** (Hủy bỏ toàn bộ, quay về trạng thái ban đầu như chưa có chuyện gì xảy ra).
5. Cuối cùng trong khối `finally` -> Bật lại `conn.setAutoCommit(true);`.

---

## BƯỚC 2: Khuôn mẫu Code Transaction cho hàm Mượn và Trả (Làm ở Tuần 9 - 10)
TV2 áp dụng đúng khuôn mẫu này cho 2 hàm `saveLoanAndDecreaseStock` và `markReturnedAndIncreaseStock` ở Vùng 3 của `SQLiteRepository.java`:

```java
String sqlLoan = "INSERT INTO loans (member_id, document_id, borrow_date, due_date, return_date, status) VALUES (?, ?, ?, ?, NULL, ?);";
String sqlDoc  = "UPDATE documents SET available_qty = ? WHERE id = ?;";

Connection conn = SQLiteConnection.getConnection();
try {
    conn.setAutoCommit(false); // 1. Bắt đầu giao dịch
    try (PreparedStatement pLoan = conn.prepareStatement(sqlLoan);
         PreparedStatement pDoc = conn.prepareStatement(sqlDoc)) {

        // Điền các dấu ? cho pLoan rồi gọi pLoan.executeUpdate();
        // Điền các dấu ? cho pDoc rồi gọi pDoc.executeUpdate();

        conn.commit(); // 2. Cả 2 lệnh thành công -> Lưu chính thức!
    } catch (SQLException e) {
        conn.rollback(); // 3. Có lỗi -> Hoàn tác cả 2 lệnh!
        throw new LibraryException("Giao dịch thất bại (đã rollback): " + e.getMessage(), e);
    } finally {
        conn.setAutoCommit(true); // 4. Trả lại chế độ mặc định
    }
} catch (SQLException e) {
    throw new LibraryException("Lỗi Transaction: " + e.getMessage(), e);
}
````

## BƯỚC 3: Cách viết hàm `findAllLoans()` không cần dùng lệnh `JOIN`

Bảng `loans` trong SQLite chỉ lưu chữ `member_id` (VD: `"M01"`) và `document_id` (VD: `"B01"`), trong khi đối tượng `LoanRecord` của Java lại cần chứa nguyên đối tượng `Member` và `Document` (Quan hệ Kết tập - Chương 6.2).

Để không phải học lệnh `JOIN` phức tạp của SQL, TV2 làm theo 2 nhịp đơn giản bằng code Java:



1. **Nhịp 1:** Chạy `SELECT * FROM loans;` để đọc từng dòng ra (`loan_id`, `member_id`, `document_id`, `borrow_date`, `due_date`, `return_date`, `status`). Lưu ý chuyển chuỗi ngày tháng (`"2026-10-15"`) sang `LocalDate` bằng hàm `LocalDate.parse(...)`.



2. **Nhịp 2:** Với mỗi phiếu mượn, gọi luôn hàm `findMemberById(memberId)` (của TV3) và `findDocumentById(docId)` (của TV1) ngay trong cùng class `SQLiteRepository` để lấy đối tượng `Member` và `Document` đầy đủ gắn vào `LoanRecord`!
    