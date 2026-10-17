# BƯỚC ĐẦU LÀM QUEN VỚI SQLITE & PHÂN VAI TRONG NHÓM
*(Dành cho người bắt đầu từ con số 0 — Đọc file này trước tiên)*

## 1. Bản chất SQLite trong dự án của chúng ta là gì?
Khi chạy chương trình trên RAM (`InMemoryRepository`), tắt máy là mất hết sách. Để lưu dữ liệu vĩnh viễn trên ổ cứng, nhóm dùng **SQLite**.
- Hãy tưởng tượng cơ sở dữ liệu **`library.sqlite`** chỉ là **1 file Excel duy nhất** nằm trong thư mục dự án, bên trong có **3 trang bảng (Table)**:
  1. Bảng **`documents`**: Lưu Sách và Luận văn.
  2. Bảng **`members`**: Lưu Độc giả.
  3. Bảng **`loans`**: Lưu Phiếu mượn/trả.
- **SQL** chỉ là những câu lệnh ngắn bằng tiếng Anh (viết trong chuỗi `String` của Java) để sai khiến file `library.sqlite` đó (Ví dụ: Tạo bảng, Thêm 1 dòng, Xóa 1 dòng, Tìm kiếm).
- Trong cả dự án 17 file, **chỉ có đúng 2 file chạm vào SQL** là `SQLiteConnection.java` và `SQLiteRepository.java`.

---

## 2. Cấu trúc 3 Bảng và "8 câu lệnh SQL duy nhất" của nhóm

### A. Mặt mũi 3 Bảng dữ liệu (Các cột trong mỗi bảng)
1. **Bảng `documents`** (8 cột):
   `id` (Mã tài liệu - Khóa chính), `doc_type` ('BOOK' hoặc 'THESIS'), `title` (Tên), `author` (Tác giả), `extra_1` (Lưu ISBN hoặc GVHD), `extra_2` (Lưu Thể loại hoặc Năm BV), `total_qty` (Tổng số lượng), `available_qty` (Số lượng còn trong kho).
2. **Bảng `members`** (6 cột):
   `id` (Mã độc giả - Khóa chính), `student_code` (MSSV), `full_name` (Họ tên), `phone` (SĐT), `email` (Email), `max_books` (Số sách tối đa được mượn).
3. **Bảng `loans`** (7 cột):
   `loan_id` (Mã phiếu tự tăng 1, 2, 3... - Khóa chính), `member_id` (Mã người mượn), `document_id` (Mã sách mượn), `borrow_date` (Ngày mượn), `due_date` (Hạn trả), `return_date` (Ngày trả thực tế), `status` ('BORROWED' hoặc 'RETURNED').

### B. 8 mẫu câu lệnh SQL duy nhất nhóm sử dụng (Không dùng lệnh nào ngoài 8 lệnh này)
1. **Bật kiểm tra khóa ngoại:** `PRAGMA foreign_keys = ON;`
2. **Tạo bảng:** `CREATE TABLE IF NOT EXISTS ten_bang (...);`
3. **Thêm 1 dòng mới:** `INSERT INTO ten_bang VALUES (?, ?, ...);`
4. **Lấy tất cả các dòng:** `SELECT * FROM ten_bang;`
5. **Tìm chính xác theo mã:** `SELECT * FROM ten_bang WHERE id = ?;`
6. **Tìm kiếm gần đúng (chứa từ khóa):** `SELECT * FROM documents WHERE title LIKE ? OR author LIKE ?;`
7. **Sửa dữ liệu 1 dòng:** `UPDATE documents SET available_qty = ? WHERE id = ?;`
8. **Xóa 1 dòng theo mã:** `DELETE FROM documents WHERE id = ?;`

---

## 3. Phân vai cụ thể & File lộ trình tiếp theo của từng người

Sau khi đọc xong file này, mỗi thành viên **chỉ cần mở đúng file lộ trình của mình** để thực hành:

- **TV4:** **Không phải code SQL.** Tập trung làm `LibraryException.java` và `InMemoryRepository.java` (trên RAM) theo file `Phancong.md`.
- **TV5 (Thợ xây nền móng):** Phụ trách file `SQLiteConnection.java` (Mở kết nối, tạo 3 bảng và nạp dữ liệu mẫu).
  👉 **Đọc tiếp file:** `02_LoTrinh_SQL_TV5.md`
- **TV1 (Nhóm trưởng) & TV3:** Phụ trách các hàm Thêm/Sửa/Xóa/Tìm kiếm cho bảng `documents` (TV1) và bảng `members` (TV3) trong file `SQLiteRepository.java`.
  👉 **Đọc tiếp file:** `03_LoTrinh_SQL_TV1_TV3.md`
- **TV2 (Phụ trách Mượn/Trả):** Phụ trách bảng `loans` và giao dịch Transaction (vừa ghi phiếu mượn vừa trừ số lượng sách trong kho) trong file `SQLiteRepository.java`.
  👉 **Đọc tiếp file:** `04_LoTrinh_SQL_TV2.md`