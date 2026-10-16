# CHECKLIST PHÂN CÔNG THEO CHẶNG (TUẦN 6 -> TUẦN 12)

---

## CHẶNG 1: TUẦN 6 – CUỐI TUẦN 7 (Mục tiêu: Chạy được Demo Console trên RAM)
*(Chưa cần viết code SQL hay JavaFX ở chặng này)*

### 1. TV1 (Nhóm trưởng - Tài liệu & Khung chính)
- [ ] Điền code cho `library/model/Document.java`, `Book.java` (và `Thesis.java`).
- [ ] Điền **Vùng 1 (Nghiệp vụ Tài liệu)** trong `library/service/LibraryService.java`.
- [ ] Điền `library/Main.java` (khởi tạo `InMemoryRepository`, `LibraryService` và gọi `ConsoleUI.start()`).

### 2. TV2 (Phiếu mượn & Logic Mượn/Trả)
- [ ] Điền code cho `library/model/LoanRecord.java` (`isOverdue`, `getOverdueDays`, `getFineAmount`).
- [ ] Điền 2 hàm `saveLoanAndDecreaseStock` và `markReturnedAndIncreaseStock` trong `library/repository/InMemoryRepository.java`.
- [ ] Điền hàm `getAllLoans`, `borrowDocument`, `returnDocument` (**Vùng 3**) trong `library/service/LibraryService.java`.
- [ ] Cùng TV5 đọc trước lộ trình SQLite để chuẩn bị cho Tuần 8.

### 3. TV3 (Độc giả)
- [ ] Điền code cho `library/model/Person.java` và `library/model/Member.java`.
- [ ] Điền **Vùng 2 (Nghiệp vụ Độc giả)** trong `library/service/LibraryService.java`.

### 4. TV4 (Ngoại lệ & Kho dữ liệu RAM)
- [ ] Điền code cho `library/service/LibraryException.java` (gọi `super`).
- [ ] Điền hàm `seedData()` và các hàm thêm/sửa/xóa/tìm kiếm trên `ArrayList` trong `library/repository/InMemoryRepository.java`.

### 5. TV5 (Giao diện Console & Chuẩn bị SQLite)
- [ ] Điền code menu tương tác trong `library/ui/ConsoleUI.java` để ghép nối chạy Demo cuối Tuần 7.
- [ ] Cài phần mềm **DB Browser for SQLite** và tự học trước lộ trình SQLite cơ bản để Tuần 8 code `SQLiteConnection.java`.

---

## CHẶNG 2: TUẦN 8 – TUẦN 10 (Mục tiêu: Ghép CSDL SQLite thật & Thống kê Collection)
- [ ] **TV5:** Điền `library/repository/SQLiteConnection.java` (Bật `PRAGMA foreign_keys = ON`, tạo 3 bảng `documents`, `members`, `loans` và nạp dữ liệu mẫu).
- [ ] **TV1:** Điền **Vùng 1 (Bảng `documents`)** trong `library/repository/SQLiteRepository.java`.
- [ ] **TV3:** Điền **Vùng 2 (Bảng `members`)** trong `library/repository/SQLiteRepository.java`.
- [ ] **TV2:** Điền **Vùng 3 (Bảng `loans` & Transaction `commit`/`rollback`)** trong `library/repository/SQLiteRepository.java`.
- [ ] **TV2 & TV5:** Điền 3 hàm thống kê (`getOverdueLoans`, `calculateTotalFines`, `getBorrowCountByDocument`) ở cuối `LibraryService.java`.
- [ ] **TV4:** Tự học sớm JavaFX bằng code Java thuần, dựng khung cửa sổ chính trong `DocumentScreen.java` chạy thử với `InMemoryRepository`.

---

## CHẶNG 3: TUẦN 10 – TUẦN 11 (Mục tiêu: Hoàn thiện 3 màn hình JavaFX & Báo cáo UML)
- [ ] **TV4 & TV1:** Hoàn thiện màn hình Quản lý Tài liệu (`library/ui/DocumentScreen.java`).
- [ ] **TV3 & TV4:** Hoàn thiện màn hình Quản lý Độc giả (`library/ui/MemberScreen.java`).
- [ ] **TV2 & TV5:** Hoàn thiện màn hình Mượn/Trả & Thống kê (`library/ui/LoanScreen.java`).
- [ ] **TV5:** Vẽ Biểu đồ lớp UML khớp với 17 file `.java` và tổng hợp Báo cáo Word.