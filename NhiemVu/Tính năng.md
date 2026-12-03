# THỰC ĐƠN TÍNH NĂNG NÂNG CẤP (CHẶNG VỀ ĐÍCH)

> **Trạng thái nền tảng (`v1.0`):** Đã hoàn tất và merge lên `master` (SQLite 3 vùng + `DocumentScreen`, `MemberScreen`, `LoanScreen`).
>
> **Cách dùng file này:** File này chạy **song song** với `Phancong_v4_VeDich.md`. File này chỉ quy định **làm tính năng gì & được chạm vào file nào**; mọi mốc thời gian nộp bài xem bên `Phancong_v4_VeDich.md`.

---

## 1. Quy tắc "Vùng Cấm" khi code (Áp dụng cho cả code tay & AI)

* **Bắt buộc `Pull master` mới nhất** rồi mới tạo nhánh riêng theo đầu việc (ví dụ: `feat/ui-css-dashboard`, `feat/time-travel-csv`, `feat/reputation-toast`).
* **KHÔNG sửa schema 3 bảng SQLite** (`documents`, `members`, `loans`) và **KHÔNG thêm lớp Model mới** (`Magazine`, `EBook`...) để tránh phải vẽ lại toàn bộ sơ đồ lớp và sửa dây chuyền 3 vùng SQLite.
* **KHÔNG để AI sửa lan ngoài vùng file được giao** (đặc biệt các nhánh UI tuyệt đối không chạm vào `model/`, `service/`, `repository/`).
* **Không làm đỏ bộ 13 ca kiểm thử JUnit hiện có:** Giữ nguyên dữ liệu khởi tạo mặc định trong `InMemoryRepository`; mọi dữ liệu mẫu mở rộng chỉ nạp bên `SQLiteConnection`.
* **Cơ chế Cổng Đóng Băng:** Đến giờ G đóng băng code, nhánh nào chạy mượt + build xanh sẽ được merge vào `master`; nhánh nào chưa kịp hoặc còn bug sẽ **giữ lại ngoài nhánh phụ**, tuyệt đối không kéo lùi lịch làm Slide, Báo cáo và quay Video.

---

## 2. Danh sách Tính năng & Vùng File Phụ trách

### Nhóm A — Nghiệp vụ OOP & Dữ liệu (Tạo chiều sâu kỹ thuật)

| # | Tính năng | Mô tả kỹ thuật & Đầu ra bắt buộc | Phụ trách | Vùng file được chạm |
| :---: | :--- | :--- | :---: | :--- |
| **1** | **Đa hình Sách vs. Luận văn** *(Sẵn có)* | Rà soát khớp 100% số ngày mượn (`14` ngày vs. `7` ngày) và công thức tiền phạt giữa `Book.java`, `Thesis.java` với sơ đồ Use Case. | **TV1** | `Book.java`, `Thesis.java` |
| **2** | **Tua thời gian (`+15 ngày`)** *(Backend)* | Thêm hàm `updateLoanDates` trong `LibraryRepository` (cài ở cả `InMemory` và `SQLite`: `UPDATE loans SET borrow_date=?, due_date=? WHERE loan_id=?`) + hàm lùi ngày các phiếu `BORROWED` trong `LibraryService`. | **TV1** | `LibraryRepository.java`, `InMemoryRepository.java`, `SQLiteRepository.java`, `LibraryService.java` |
| **3** | **Điểm tín nhiệm & Tự động khóa quyền** *(Backend)* | Tính điểm *động* từ `findAllLoans()` (mặc định `100`, trả đúng hạn `+5`, trả trễ hoặc đang quá hạn `-15`). Điểm `>= 115`: nâng hạn mức lên `7` cuốn; điểm `< 80`: hạ còn `1` cuốn và **chặn mượn Luận văn (`Thesis`)** ngay trong `borrowDocument()`. | **TV1** | `LibraryService.java` |
| **4** | **Bơm dữ liệu mẫu giàu cho SQLite** | Mở rộng dữ liệu khởi tạo trong `SQLiteConnection` lên `12–15` tài liệu (đủ Sách & Luận văn), `6–8` độc giả, `10–12` phiếu mượn (đủ các trạng thái: đã trả đúng hạn, đang mượn, quá hạn) để biểu đồ Dashboard lên hình dày đẹp. | **TV5** | `SQLiteConnection.java` |

### Nhóm B — Giao diện & Đánh bóng UX (Tạo ấn tượng Video chấm chéo)

| # | Tính năng | Mô tả kỹ thuật & Đầu ra bắt buộc | Phụ trách | Vùng file được chạm |
| :---: | :--- | :--- | :---: | :--- |
| **5** | **Áo mới CSS + Sidebar + Cảnh báo `OVERDUE`** | Thay `MenuBar` bằng thanh **Sidebar bên trái**; viết 1 file `style.css` dùng chung (bo góc form, màu nút rõ ràng, bảng thoáng chữ); dùng `setRowFactory` tô nền đỏ nhạt cho các dòng quá hạn trên `LoanScreen` (kèm chỉnh khung cửa sổ cho `DocumentScreen` không bị che dòng trạng thái). | **TV4** | `Main.java` (khung bố cục), `ui/`, `style.css` |
| **6** | **Màn hình Tổng quan (`DashboardScreen`)** | Tạo tab mặc định đầu tiên trên Sidebar gồm **4 thẻ KPI** (*Tổng tài liệu, Đang mượn, Quá hạn, Tổng tiền phạt*) + **`BarChart`** (*Top tài liệu mượn nhiều nhất*) + **`PieChart`** (*Tỷ lệ trạng thái phiếu*) gọi thẳng từ `LibraryService`. | **TV4** | `DashboardScreen.java`, `style.css` |
| **7** | **Dark Mode / Light Mode + `Icons.java`** | Thêm công tắc gạt Sáng/Tối ở góc dưới Sidebar (bật/tắt class `.dark-mode` trên `Scene`) + tạo lớp tiện ích `Icons.java` dùng `SVGPath` thuần JavaFX để icon tự đổi màu đồng bộ khi chuyển theme. | **TV4** | `Icons.java`, `style.css`, khung Sidebar |
| **8** | **Tua thời gian (UI) + Xuất báo cáo `.csv`** | Gắn nút **`⏱ Giả lập +15 ngày`** và nút **`Xuất CSV quá hạn`** lên `LoanScreen` (`FileChooser` + `BufferedWriter`, **bắt buộc ghi UTF-8 BOM `\uFEFF`** ở đầu file để Excel mở không lỗi font tiếng Việt). | **TV5** | `LoanScreen.java` |
| **9** | **Hiển thị Điểm tín nhiệm + `Toast.java`** | Hiển thị cột/nhãn Điểm tín nhiệm & hạng (*Uy tín / Bình thường / Cảnh cáo*) trên `MemberScreen`. Viết lớp tiện ích `Toast.java` (~35 dòng: `Popup` + `PauseTransition` + `FadeTransition`) hiện thông báo xanh tự tắt khi thao tác thành công. | **TV3** | `MemberScreen.java`, `Toast.java` |
| **10** | **Live Search & Lọc nhanh** *(Tùy chọn)* | Chỉ làm nếu đã xong sạch các mục trên trước giờ đóng băng: dùng `FilteredList` lọc bảng theo từng nhịp phím + nút lọc nhanh trạng thái. | **TV3 / TV5** | `MemberScreen.java`, `LoanScreen.java` |

---

## 3. Lưu ý Đồng bộ UML sau khi Đóng băng Code

* **Class Diagram tầng Model:** Giữ nguyên **100%** (do không thêm class mới).
* **Class Diagram tầng Service & Repository:** Chỉ cần thêm 2–3 dòng tên hàm mới (hàm tua ngày, hàm tính điểm tín nhiệm, hàm `updateLoanDates`) vào mã Mermaid cũ và xuất lại ảnh PNG mất chưa tới 1 phút.
* **Use Case Diagram:** Giữ nguyên bản 4 cụm màu đã duyệt (chỉ đảm bảo khớp con số mức phạt với `Book.java` / `Thesis.java`).