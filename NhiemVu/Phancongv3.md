# KẾ HOẠCH PHÂN CÔNG & CHẠY NƯỚC RÚT (PHIÊN BẢN 3)
**Môn học:** Lập trình Hướng đối tượng (IT3100) — **Nhóm 5**  
**Đề tài:** Hệ thống Quản lý Thư viện (JavaFX + SQLite JDBC)  
**Cập nhật:** Thứ 7, ngày 28/11/2026

---

## 1. Các mốc cứng bắt buộc từ Giảng viên

> **Lưu ý quan trọng:** Ngày **09/12/2026** là mốc **khóa cứng sản phẩm**. Quyển báo cáo in mang đi bảo vệ sau đó là bản in từ file nộp ngày 09/12, vì vậy toàn bộ code, giao diện và sơ đồ bắt buộc phải ổn định trước mốc này.

| Mốc thời gian | Yêu cầu nộp / Thực hiện | Hình thức |
| :--- | :--- | :--- |
| **Thứ 4, 09/12/2026** | 1. **Báo cáo BTL** (đủ thông tin nhóm, phân công, **đánh giá điểm từng thành viên**, thuyết minh BTL)<br>2. **Source code** (link Git)<br>3. **Giới thiệu kết quả BTL** (Video trình bày & demo sản phẩm) | • Assignment trên MS Teams<br>• Nộp link qua Form<br>• **Record trực tiếp trên kênh MS Teams của nhóm** |
| **Thứ 2, 14/12/2026** | Nhận xét kết quả BTL của các nhóm khác | Cả 5 thành viên chia đều nhóm để nhận xét, 1 đại diện điền Form |
| **Thứ 4, 16/12/2026**<br>*(và các đợt 23/12, 30/12)* | • Bảo vệ BTL trực tiếp (chấm riêng từng thành viên)<br>• Nộp quyển Báo cáo bản in<br>• Phản hồi thông tin quá trình học tập | Offline trên lớp |

---

## 2. Hiện trạng Dự án tính đến ngày 28/11/2026

* **Chặng 1 (Lõi OOP & InMemory):** **100% Hoàn thành** (xanh 13/13 JUnit Test).
* **Chặng 2 (CSDL SQLite):** **~70% Hoàn thành** — Đã xong `SQLiteConnection` (TV5), Vùng 2 `members` (TV3), Vùng 1 `documents` (TV1). **Còn thiếu:** Vùng 3 `loans` & Transaction (TV2).
* **Chặng 3 (Giao diện JavaFX):** **~67% Hoàn thành** — Đã xong `DocumentScreen` (TV4) và `LoanScreen` (TV5). **Còn thiếu:** `MemberScreen` (TV3).
* **Chặng 4 (Cải thiện, Báo cáo, Slide, Record Teams):** Bắt đầu triển khai song song ngay từ hôm nay.

---

## 3. Lộ trình Tổng thể (28/11 $\rightarrow$ 16/12)

> Nguyên tắc chạy nước rút: **Làm song song (Pipelining)**. Thành viên nào đã xong phần code lõi chuyển ngay sang làm UML, mục CSDL của Báo cáo và tinh chỉnh UI — không ngồi chờ phần việc của người khác.

| Chặng | Thời gian | Trọng tâm & Đầu ra bắt buộc |
| :--- | :---: | :--- |
| **Chặng A: Khóa Lõi & Khởi động Tài liệu** | **T7 28/11 – T3 01/12** | • Hoàn tất 100% SQLite (TV2) và `MemberScreen` (TV3).<br>• Chuyển `Main.java` sang chạy `SQLiteRepository` + JavaFX.<br>• Xong song song: 2 sơ đồ UML (TV4), mục Thiết kế DB (TV5), 60% khung Báo cáo (TV1).<br>• **Tối T3 (01/12):** Họp nhóm 20 phút test tổng thể và chốt danh sách cải thiện High-ROI cho Chặng B. |
| **Chặng B: Cải thiện UI & Đóng băng Code** | **T4 02/12 – T5 03/12** | • Phủ CSS dùng chung (`style.css`) + nâng cấp bố cục cho cả 3 màn hình.<br>• Triển khai 1–2 cải thiện nhỏ (không thêm class mới, không đổi schema DB).<br>• Test chéo toàn bộ luồng nghiệp vụ và lỗi khóa ngoại trên `library.sqlite`.<br>• **22h T5 (03/12): ĐÓNG BĂNG CODE 100%.** |
| **Chặng C: Hoàn thiện Báo cáo & Slide** | **T6 04/12 – T7 05/12** | • Chụp ảnh 3 màn hình bản cuối đưa vào Báo cáo và Slide.<br>• TV1 lắp ghép hoàn chỉnh Báo cáo; TV3 hoàn thiện Slide.<br>• Cả nhóm đọc rà soát tính thống nhất giữa Code – Báo cáo – Slide. |
| **Chặng D: Record Teams & Chốt điểm** | **CN 06/12 – T2 07/12** | • Chạy nháp và **record video giới thiệu BTL trên kênh MS Teams**.<br>• **Tối T2 (07/12):** Cả nhóm cùng xem và xác nhận bảng đánh giá điểm thành viên để đưa vào Báo cáo. |
| **Chặng E: Kiểm duyệt & Nộp chính thức** | **T3 08/12 – T4 09/12** | • T3 (08/12): Ngày đệm soát lỗi cuối, xuất PDF, dọn sạch repo Git.<br>• **T4 (09/12):** Nộp đủ 3 đầu mục (Báo cáo Teams, Link Git, Record Teams) trước hạn. |
| **Hậu 09/12: Nhận xét & Bảo vệ** | **10/12 – 16/12+** | • Chia đều nhận xét nhóm khác và nộp Form trước **14/12**.<br>• In A4 2 mặt và dập ghim (không bìa nhựa, không gáy xoắn) quyển báo cáo; họp vấn đáp thử nội bộ ngày **14–15/12**.<br>• Bảo vệ offline + nộp quyển từ **16/12**. |

---

## 4. Checklist Việc riêng của Từng Thành viên

*Mỗi thành viên chỉ cần bám sát đúng khung của mình bên dưới. Xong mục nào đẩy PR/gửi file và báo vào nhóm chung.*

### TV1 (Nhóm trưởng) — Tích hợp hệ thống & Chủ biên Báo cáo
* **Chặng A (28/11 – 01/12):**
  * [x] Merge nhánh Vùng 1 (`documents`) vào `master` (đảm bảo không đẩy file `library.sqlite`).
  * [ ] Dựng sẵn 60% khung Báo cáo (Giới thiệu đề tài, Kiến trúc 3 tầng, Phân tích 4 tính chất OOP, Phân công, Khung bảng đánh giá).
  * [ ] Tối 30/11: Review & merge Vùng 3 của TV2 *(nếu TV2 không kịp giao bài, kích hoạt Plan B tiếp quản Vùng 3 ngay trong ngày 01/12 để không tắc cả nhóm)*.
  * [ ] Tối 01/12: Review & merge `MemberScreen` (TV3), bật `useInMemory = false` trong `Main.java` và chủ trì họp nhóm 20 phút chốt danh sách cải thiện Chặng B.
* **Chặng B – E (02/12 – 09/12):**
  * [ ] Tham gia test chéo toàn hệ thống và hỗ trợ vá bug tích hợp (02–03/12).
  * [ ] Chụp ảnh giao diện bản cuối, ghép phần UML (TV4) và CSDL (TV5) để chốt bản thảo Báo cáo (04–05/12).
  * [ ] Gửi bảng điểm thành viên dự kiến để cả nhóm duyệt tối 07/12, điền vào Báo cáo và xuất bản PDF.
  * [ ] Nộp Báo cáo (Teams Assignment), gửi link Git (Form) và kiểm tra bản record Teams đúng hạn **09/12**.

---

### TV2 — Hoàn thiện Lõi SQLite (`loans` + Transaction) & Chủ công Demo
* **Chặng A — Hạn cứng: 22h Thứ 2 (30/11):**
  * [ ] Kéo `master` mới nhất, hoàn thiện 4 hàm **Vùng 3** trong `SQLiteRepository.java`: `findAllLoans()`, `findLoanById()`, `saveLoanAndDecreaseStock()` và `markReturnedAndIncreaseStock()`.
  * [ ] **Tiêu chí hoàn thành:**
    * Ghép đối tượng trong `findAllLoans()` bằng cách gọi `findMemberById()` và `findDocumentById()` (không đóng `Connection` dùng chung).
    * Hai hàm mượn/trả bắt buộc dùng Transaction (`setAutoCommit(false)` $\rightarrow$ `commit()`, lỗi thì `rollback()`, cuối khối `finally` bật lại `setAutoCommit(true)`).
    * Tạo Pull Request sạch vào `master`, build CI xanh.
  * *Lưu ý mốc Plan B:* Để bảo vệ tiến độ chung, nếu tới **22h Thứ 2 (30/11)** chưa nộp bài hoặc báo không kịp, nhóm trưởng sẽ tiếp quản Vùng 3 trong ngày 01/12.
* **Chặng B – D (02/12 – 07/12):**
  * [ ] Soạn kịch bản demo từng bước (Thêm/Sửa/Xóa sách, Độc giả, Mượn, Trả sách quá hạn hiện tiền phạt đa hình, tắt mở lại app chứng minh lưu SQLite, test cảnh báo lỗi) — hạn **03/12**.
  * [ ] Đảm nhận vai trò dẫn chính & thao tác chia sẻ màn hình trong buổi **record Teams** (06–07/12). *(Hoàn thành sạch Vùng 3 đúng hạn 30/11 + dẫn tốt buổi record sẽ được xét cộng thưởng gỡ điểm theo quy chế nhóm).*

---

### TV3 — Hoàn thiện `MemberScreen` & Chủ công Slide
* **Chặng A — Hạn cứng: 22h Thứ 3 (01/12):**
  * [ ] Kéo `master` mới nhất, hoàn thiện `MemberScreen.java` (có thể tham khảo bố cục từ `DocumentScreen.java` đã có sẵn trên `master`).
  * [ ] **Tiêu chí hoàn thành:**
    * Khớp chữ ký `new MemberScreen(service).createContent()` để bấm menu *Quản lý $\rightarrow$ Độc giả* hiện màn hình thật.
    * Đủ các chức năng: xem bảng `TableView<Member>`, tìm kiếm, Thêm, Sửa, Xóa, Làm mới form và bật hộp thoại `Alert` khi `LibraryService` ném `LibraryException`.
    * Tạo PR sạch vào `master`, build CI xanh.
* **Chặng B – C (02/12 – 05/12):**
  * [ ] Tham gia test chéo luồng Độc giả – Mượn trả trên SQLite (02–03/12).
  * [ ] Thiết kế hoàn chỉnh **Slide giới thiệu BTL** (bám sát Báo cáo, chèn sơ đồ UML của TV4 và ảnh chụp app bản cuối) — hạn **22h Thứ 7 (05/12)**.

---

### TV4 (UI Lead) — Sơ đồ UML, Nâng cấp Giao diện CSS & Kiểm thử
* **Chặng A — Hạn: 22h Thứ 3 (01/12):**
  * [ ] Sửa lỗi chiều cao cửa sổ `DocumentScreen` (giảm nhẹ chiều cao `Scene` hoặc `padding` để không bị thanh taskbar Windows che dòng trạng thái phía dưới).
  * [ ] Vẽ và xuất ảnh nét (PNG/SVG) **2 sơ đồ UML cốt lõi** gửi TV1 đưa vào Báo cáo:
    1. **Class Diagram:** Thể hiện rõ cây kế thừa (`Document` $\leftarrow$ `Book`, `Thesis`; `Person` $\leftarrow$ `Member`), Interface `LibraryRepository` (`InMemoryRepository` / `SQLiteRepository`) và `LibraryService`.
    2. **Use Case Diagram:** Toàn bộ tác vụ của Thủ thư.
    3. Bắt buộc vẽ/xuất 2 sơ đồ UML trên **nền trắng, chữ đen** để in giấy A4 nhìn rõ nét (tránh chụp màn hình nền tối của IDE).
* **Chặng B — Hạn: 22h Thứ 5 (03/12):**
  * [ ] Đóng vai trò **UI Lead** cho toàn bộ 3 màn hình (`DocumentScreen`, `MemberScreen`, `LoanScreen`): viết 1 file `style.css` dùng chung (màu nền, bo góc form, màu nút bấm, căn chỉnh bảng thoáng chữ) và nâng cấp khung điều hướng (nếu nhóm chốt chuyển sang Sidebar ở buổi họp 01/12).
  * [ ] Phối hợp test chéo toàn bộ app bản cuối, chụp lại các lỗi giao diện/nghiệp vụ nếu có.
* **Chuẩn bị Bảo vệ (14–15/12):**
  * [ ] Ôn kỹ để giải thích trôi chảy các đoạn cú pháp trong file JavaFX của mình: Lambda expression, `ObservableList`, `CellValueFactory`, `TableView` selection listener và `Alert`/`Optional<ButtonType>`.

---

### TV5 — Phần Thiết kế CSDL (Báo cáo) & Đánh bóng `LoanScreen`
* **Chặng A — Hạn: 22h Thứ 3 (01/12):**
  * [ ] Tinh chỉnh nhẹ `LoanScreen.java`: đặt độ rộng cột hợp lý cho đỡ cắt chữ, định dạng tiền phạt sang `VNĐ`, bổ sung hiển thị thống kê lượt mượn (`getBorrowCountByDocument()`).
  * [ ] Viết mục **"Thiết kế Cơ sở dữ liệu SQLite"** (khoảng 0.5–0.7 trang Word/Markdown) gửi TV1 ghép vào Báo cáo, gồm:
    * Mô tả cấu trúc 3 bảng (`documents`, `members`, `loans`), khóa chính và khóa ngoại (`PRAGMA foreign_keys = ON`).
    * Giải thích ngắn gọn lý do gộp `Book` và `Thesis` vào chung bảng `documents` (Single Table Inheritance) và cơ chế bảo toàn dữ liệu mẫu ban đầu.
    * Chèn ảnh chụp thực tế 3 bảng trong `library.sqlite` (đã có sẵn trong thư mục `notes/`).
* **Chặng B – D (02/12 – 07/12):**
  * [ ] Phối hợp TV4 áp dụng `style.css` đồng bộ cho `LoanScreen` và test chéo luồng Mượn/Trả quá hạn (02–03/12).
  * [ ] Hỗ trợ kiểm duyệt kỹ thuật cho bản Báo cáo và tham gia buổi record Teams (06–07/12).

---

### Việc chung cho Cả 5 Thành viên (Hậu 09/12)
* [ ] **Trước 14/12:** Chia đều danh sách các nhóm khác để nhận xét khách quan, gửi lại cho đại diện nhóm tổng hợp điền Form.
* [ ] **14/12 – 15/12:** Tham gia đầy đủ buổi **họp vấn đáp thử nội bộ** (bắt buộc bật mic, mỗi người giải thích lại đúng phần code mình phụ trách). Phân công 1 thành viên đi in A4 2 mặt và dập ghim Báo cáo.
* [ ] **16/12+:** Có mặt đầy đủ bảo vệ offline và điền phản hồi quá trình học tập.

---

## 5. Quy tắc Làm việc & Đánh giá Minh bạch

1. **Quy tắc Git bắt buộc:**
   * Luôn `Pull origin` nhánh `master` trước khi tạo nhánh mới làm việc.
   * **Không bao giờ** đẩy file cơ sở dữ liệu chạy thử (`library.sqlite`) hoặc file cấu hình IDE rác lên GitHub.
   * Không thêm class Model mới (`Magazine`, `Newspaper`...) và không sửa cấu trúc 3 bảng SQLite ở giai đoạn này để tránh phát sinh bug dây chuyền.
2. **Quy tắc Đánh giá Thành viên (Nộp trong Báo cáo 09/12):**
   * Áp dụng công bằng cho **tất cả mọi người (kể cả Nhóm trưởng)**: trễ deadline không lý do chính đáng, vắng họp không phép hoặc tắt mic không tương tác bị trừ theo quy chế (`-0.15`/lần).
   * Cửa gỡ điểm & thưởng (`+0.15` đến `+0.30`): ghi nhận rõ cho các đóng góp vượt tiến độ, hỗ trợ gánh việc/vá lỗi hoặc làm xuất sắc khâu UI/Báo cáo/Record Teams.
   * **Cơ chế đồng thuận:** Tối **07/12**, bảng điểm đánh giá chi tiết của cả 5 thành viên sẽ được gửi công khai trong nhóm để mọi người cùng rà soát và xác nhận trước khi khóa sổ đưa vào Báo cáo.