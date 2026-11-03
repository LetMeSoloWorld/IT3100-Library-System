Bảng phân công nhiệm vụ và lộ trình hành động của 5 thành viên được chốt hạ theo đúng 3 chặng mốc từ nay đến khi hoàn thiện sản phẩm:

---

### CHẶNG 1: HOÀN THIỆN DEMO CONSOLE TRÊN RAM (HẠN CHÓT: 23:59 CHỦ NHẬT 08/11/2026)

*Mục tiêu: Đóng băng bản chạy trên RAM (`InMemoryRepository`), đảm bảo nhóm chắc chắn có điểm qua môn trước đợt thi giữa kỳ.*

* **TV1 (Nhóm trưởng):**
* Hoàn thiện code theo chuẩn review: `Document.java`, `Book.java` và Vùng 1 (Tài liệu) trong `LibraryService.java`.


* Nhận code nộp lại của TV3 và TV5; thực hiện merge toàn bộ 5 nhánh vào `master`.


* Chạy thử `Main.java` nối `InMemoryRepository` với `ConsoleUI` qua 6 kịch bản kiểm thử.




* **TV2:** Đã hoàn thành code chuẩn (`LoanRecord.java`, 2 hàm mượn/trả RAM, Vùng 3 `LibraryService`). Phối hợp cùng TV1 test kiểm tra logic tính phạt quá hạn.


* **TV3:** Sửa lại và nộp lại code đạt chuẩn review: `Person.java`, `Member.java` và Vùng 2 (Độc giả) trong `LibraryService.java` (hạn chót nộp lại: 07/11).


* **TV4:** Đã hoàn thành code chuẩn (`LibraryException.java`, `InMemoryRepository.java` nạp `seedData`). Giữ nguyên code, sẵn sàng hỗ trợ test luồng dữ liệu RAM.


* **TV5:** Hoàn thiện `ConsoleUI.java` (menu tương tác 10 chức năng, vòng lặp `while`, `switch-case`, `Scanner` đọc dữ liệu và khối `try-catch` bắt `LibraryException` in thông báo lỗi).



---

### CHẶNG 2: KẾT NỐI CƠ SỞ DỮ LIỆU SQLITE (09/11/2026 – 22/11/2026)

*Chiến thuật: Tách làm 2 pha né lịch thi giữa kỳ (07/11 và 18/11).*

#### Pha 1: Kích hoạt file CSDL (09/11 – 11/11/2026)

* **TV5 (Hạn chót: 23:00 Thứ Tư 11/11/2026):**
* Dán code chuẩn của `SQLiteConnection.java` vào project, bấm chạy để tự sinh file `library.sqlite` có sẵn 3 bảng (`documents`, `members`, `loans`).


* Mở phần mềm DB Browser for SQLite, chụp ảnh màn hình cấu trúc 3 bảng gửi vào nhóm để xác nhận thông tuyến CSDL (hoàn thành 100% nhiệm vụ kết nối, không phải dạy ai).




* *(Từ 12/11 đến hết 18/11: Cả nhóm tạm dừng code để tập trung 100% ôn thi giữa kỳ).*

#### Pha 2: Tổng lực viết truy vấn SQL (19/11 – 22/11/2026)

* **TV1 (Nhóm trưởng):** Viết 7 hàm Vùng 1 (Bảng `documents`) trong `SQLiteRepository.java` (gồm `mapRowToDocument`, thêm, sửa, xóa, tìm kiếm qua `PreparedStatement`).


* **TV3:** Nhìn mẫu Vùng 1 của TV1 để viết 7 hàm Vùng 2 (Bảng `members`) trong `SQLiteRepository.java`.


* **TV2:** Viết Vùng 3 (Bảng `loans`) trong `SQLiteRepository.java`: hàm đọc phiếu mượn và 2 hàm Transaction mượn/trả (`conn.setAutoCommit(false)`, `commit()`, `rollback()`).


* **TV5:** Viết 3 hàm thống kê Collection ở cuối `LibraryService.java` (`getOverdueLoans`, `calculateTotalFines`, `getBorrowCountByDocument` dùng `HashMap`).


* **Hạn chót Chặng 2 (Chủ nhật 22/11/2026):** TV1 chuyển `Main.java` sang gọi `SQLiteRepository`, chạy kiểm thử dữ liệu bền vững trên file `library.sqlite` qua giao diện Console.



---