# KẾ HOẠCH PHÂN CÔNG CHẶNG CUỐI (PHIÊN BẢN 5 — CHỐT SỔ & BẢO VỆ)
**Môn học:** Lập trình Hướng đối tượng (IT3100) — **Nhóm 5**  
**Đề tài:** Hệ thống Quản lý Thư viện (Java 21 + JavaFX + SQLite JDBC)  
**Cập nhật:** Tối Thứ 2, ngày 07/12/2026

---

## 1. Các mốc cứng bắt buộc từ Giảng viên

> **Lưu ý quan trọng:**
> - **Thứ 4, 09/12/2026** là mốc **khóa cứng sản phẩm** (Báo cáo, Source code, Video/Livestream Teams). **Chưa nộp Slide ở mốc này** — Slide dành cho buổi bảo vệ trực tiếp trên lớp.
> - Quyển Báo cáo in nộp khi bảo vệ bắt buộc in từ đúng bản file nộp ngày **09/12/2026**.

| Mốc thời gian | Yêu cầu nộp / Thực hiện | Hình thức |
| :--- | :--- | :--- |
| **Thứ 4, 09/12/2026** | 1. **Báo cáo BTL** (thông tin nhóm, phân công, **bảng đánh giá điểm thành viên**, thuyết minh đầy đủ)<br>2. **Source code** (link GitHub đã dọn sạch)<br>3. **Video giới thiệu & demo sản phẩm** (không cần dùng Slide, tập trung demo app & kiến trúc trực tiếp) | • Nộp Assignment trên MS Teams<br>• Nộp link Git qua Form<br>• **Record / Livestream trực tiếp trên kênh MS Teams của nhóm** |
| **Thứ 2, 14/12/2026** | Nhận xét kết quả BTL của các nhóm khác | 5 thành viên chia đều danh sách nhận xét, 1 đại diện tổng hợp điền Form |
| **Thứ 4, 16/12/2026**<br>*(và các đợt 23/12, 30/12)* | • Trình bày **Slide** & bảo vệ vấn đáp trực tiếp trên lớp<br>• Nộp quyển Báo cáo bản in<br>• Điền phản hồi quá trình học tập | Offline trên lớp |

---

## 2. Hiện trạng Hệ thống (Tính đến tối 07/12/2026)

* **Trạng thái Code:** **ĐÓNG BĂNG 100% trên nhánh `master`** (không thêm tính năng mới để tránh phát sinh lỗi sát hạn).
* **Chức năng đã hoàn thiện:**
    * Kiến trúc 3 tầng (`ui` – `service` – `repository`) + `model` OOP (`Document` $\leftarrow$ `Book`, `Thesis`; `Person` $\leftarrow$ `Member`; `LoanRecord`).
    * Mặc định lưu bền vững bằng **SQLite** (`SQLiteRepository`), hỗ trợ `--in-memory` và `--console`; `SQLiteConnection.seedSampleData()` khởi tạo động theo `LocalDate.now()` gồm **10 tài liệu** (7 Sách, 3 Luận văn), **5 độc giả** (đủ 3 hạng *Uy tín / Bình thường / Cảnh cáo*) và **9 phiếu mượn** (5 `RETURNED`, 2 `BORROWED`, 2 `OVERDUE`) khớp tồn kho 100%.
    * Giao diện JavaFX 4 màn hình (`DashboardScreen`, `DocumentScreen`, `MemberScreen`, `LoanScreen`) đồng bộ `style.css` **Light / Dark Mode**, icon SVG (`Icons`), thông báo nổi (`Toast`), biểu đồ cột kèm Tooltip, biểu đồ tròn 3 trạng thái, điểm tín nhiệm & khóa mượn Luận văn, tua thời gian (+15 ngày) và xuất CSV quá hạn (UTF-8 BOM).
    * **Kiểm thử tự động:** `mvn clean test` xanh **15/15** ca kiểm thử JUnit 5.

---

## 3. Lộ trình 2 Chặng Cuối (07/12 $\rightarrow$ 16/12+)

### Chặng 1: Khóa Hồ sơ Nộp bài & Record Teams (Tối 07/12 – 09/12)
* **Tối Thứ 2 (07/12):**
    * Cả nhóm `Pull origin` nhánh `master`, xóa `library.sqlite` cũ và chạy thử kiểm chứng trên máy cá nhân.
    * **Họp chốt sổ (15–20 phút):** Thống nhất công khai bảng điểm đánh giá thành viên và chốt giờ Record MS Teams vào tối mai.
    * TV1 dọn rác repo Git, test cài đặt sạch trên thư mục clone mới.
* **Trưa Thứ 3 (08/12 — Hạn cứng 12h00):**
    * TV4 bàn giao 2 ảnh UML đã cập nhật (nền trắng, nét cao).
    * TV5 bàn giao bộ ảnh chụp mới (3 bảng SQLite + 4 màn hình bản cuối) và cập nhật số liệu mục Thiết kế CSDL.
* **Chiều – Tối Thứ 3 (08/12):**
    * TV1 lắp ghép hoàn chỉnh Báo cáo (chèn UML, ảnh mới, bảng điểm) & cập nhật `README.md`; TV3 + TV5 soát lỗi chính tả, định dạng, mục lục trước khi xuất PDF.
    * **20h00 Thứ 3 (08/12):** Cả nhóm tập trung **Record / Livestream trực tiếp trên kênh MS Teams** (dự kiến 5–7 phút), xem lại video ngay sau khi dừng quay để đảm bảo rõ tiếng, rõ hình.
* **Sáng Thứ 4 (09/12):**
    * Rà lại 1 lượt cuối và nộp sớm trước hạn đủ 3 đầu mục: Báo cáo PDF (Teams Assignment), Link GitHub (Form) và kiểm tra bản ghi trên kênh Teams.

### Chặng 2: Nhận xét chéo, Dựng Slide & Bảo vệ Offline (10/12 – 16/12+)
* **10/12 – 13/12:**
    * TV3 dựng hoàn chỉnh **Slide bảo vệ** (8–10 slide, chèn sẵn 2 ảnh UML mới và ảnh chụp bản cuối từ Chặng 1), gửi nhóm góp ý tối **13/12**.
    * Cả 5 thành viên chia đều danh sách nhóm khác để nhận xét khách quan.
* **Thứ 2 (14/12):** Tổng hợp và nộp Form nhận xét các nhóm khác đúng hạn.
* **14/12 – 15/12:**
    * In quyển Báo cáo bản in từ đúng file PDF đã nộp ngày 09/12 (**khổ A4, in 2 mặt, dập ghim, KHÔNG bìa nhựa, KHÔNG đóng gáy xoắn**).
    * Họp **vấn đáp thử nội bộ** (bắt buộc bật mic): chạy thử phần trình bày Slide và ôn bộ câu hỏi kỹ thuật lõi để cả nhóm đều nắm chắc và tự tin trả lời cộng điểm trên lớp.
* **Từ Thứ 4 (16/12):** Có mặt đầy đủ bảo vệ offline, nộp bản in Báo cáo và điền phản hồi học tập.

---

## 4. Phân công Chi tiết Từng Thành viên

### TV1 (Nhóm trưởng) — Chốt Repo, Chủ biên Báo cáo & Nộp bài
* **Chặng 1 (07/12 – 09/12):**
    * [ ] Dọn sạch file rác ở thư mục gốc (`project_snapshot.txt`, file `.csv` test, tài liệu nháp không cần thiết), kiểm tra `.gitignore` chặn `library.sqlite`, `target/`, `*.csv`.
    * [ ] Clone repo ra một thư mục tạm mới, chạy kiểm chứng `mvn clean test` (15/15) và `mvn javafx:run` (test môi trường sạch).
    * [ ] Chốt công khai bảng đánh giá điểm 5 thành viên trong buổi họp tối 07/12.
    * [ ] Ghép UML mới (TV4), ảnh DB/UI mới (TV5), bảng phân công & đánh giá điểm vào Báo cáo; bấm cập nhật Mục lục tự động, rà lỗi ngắt trang và xuất bản PDF chốt cuối.
    * [ ] Điền đầy đủ bảng thành viên vào `README.md` (đồng bộ với Báo cáo), commit & push lên `master`.
    * [ ] Cùng TV2/TV3 mở đầu giới thiệu đề tài & kiến trúc trong buổi Record Teams tối 08/12.
    * [ ] Nộp đủ Báo cáo PDF, link Git và xác nhận bản Record Teams đúng hạn **09/12**.
* **Chặng 2 (10/12 – 16/12):**
    * [ ] Nhận xét phần nhóm khác được chia (trước 14/12), duyệt bản chốt Slide với TV3 và chủ trì buổi ôn vấn đáp nội bộ (14–15/12).

---

### TV2 — Chủ công Demo & Record/Livestream MS Teams
* **Chặng 1 (07/12 – 09/12):**
    * [ ] Pull `master` mới nhất, xóa `library.sqlite` cũ, chạy lại app kiểm tra bộ dữ liệu mẫu 10 tài liệu / 5 độc giả / 9 phiếu.
    * [ ] Chạy nháp mượt kịch bản demo trực tiếp (**trước 18h00 T3 08/12**), đảm bảo đủ các điểm ăn tiền:
        1. **Tổng quan (`DashboardScreen`):** 5 KPI, rê chuột `BarChart` hiện Tooltip, `PieChart` 3 màu, bật/tắt **Dark Mode**.
        2. **Tài liệu (`DocumentScreen`):** Tìm kiếm, thử xóa `B01` (bị chặn do đang có người mượn), thêm nhanh 1 sách mới (hiện `Toast`) rồi xóa thành công.
        3. **Độc giả (`MemberScreen`):** Chỉ rõ 3 hạng tín nhiệm (`M02` Uy tín, `M03` Bình thường, `M01` Cảnh cáo bị khóa mượn Luận văn), thử xóa `M01` (bị chặn `FOREIGN KEY`).
        4. **Mượn / Trả (`LoanScreen`):** Thử cho `M01` mượn Luận văn `T03` (bị chặn); cho `M03` mượn `B05`; bấm **Tua +15 ngày** (nhảy đỏ `OVERDUE`); trả phiếu quá hạn Luận văn `T01` của `M04` (minh họa phạt lũy tiến `Thesis`); lọc **Quá hạn** và **Xuất CSV** mở bằng Excel.
        5. **Lưu bền vững & Kiểm thử:** Quay lại Dashboard làm mới số liệu $\rightarrow$ tắt hẳn app mở lại chứng minh SQLite còn nguyên dữ liệu $\rightarrow$ chạy `mvn clean test` xanh **15/15**.
    * [ ] Dẫn chính, share màn hình và thao tác trong buổi **Record/Livestream MS Teams tối 08/12**.
* **Chặng 2 (10/12 – 16/12):**
    * [ ] Nhận xét phần nhóm khác được chia (trước 14/12).
    * [ ] Ôn kỹ phần SQLite Vùng 3 (`loans`, Transaction `commit`/`rollback`) và quy trình demo để sẵn sàng trả lời vấn đáp ngày 16/12.

---

### TV3 — Rà soát Báo cáo (Chặng 1) & Chủ công Slide Bảo vệ (Chặng 2)
* **Chặng 1 (07/12 – 09/12):**
    * [ ] Pull `master` kiểm tra nhanh luồng `MemberScreen` trên dữ liệu mẫu mới.
    * [ ] Hỗ trợ TV1 soát toàn bộ bản thảo Báo cáo trước khi xuất PDF (kiểm tra lỗi chính tả, đánh số hình/bảng, mục lục, thống nhất tên lớp/hàm với code) — chiều/tối **08/12**.
    * [ ] Tham gia buổi Record MS Teams tối 08/12 (hỗ trợ trình bày phần tổng quan/chức năng Độc giả & kiểm tra âm thanh/chất lượng bản ghi).
* **Chặng 2 (10/12 – 16/12):**
    * [ ] Thiết kế hoàn chỉnh **Slide bảo vệ trên lớp** (8–10 slide: Bìa, Bài toán, 4 tính chất OOP, Kiến trúc 3 lớp + UML mới, CSDL SQLite & Transaction, Tính năng mở rộng, Kết quả JUnit 15/15, Demo & Tổng kết) — hạn hoàn thành **tối Chủ nhật 13/12**.
    * [ ] Nhận xét phần nhóm khác được chia (trước 14/12) và ôn kỹ `MemberScreen`, Vùng 2 `members` cho buổi bảo vệ.

---

### TV4 (UI Lead) — Cập nhật 2 Sơ đồ UML & Hỗ trợ Kỹ thuật
* **Chặng 1 (07/12 – 09/12):**
    * [ ] Cập nhật 2 sơ đồ UML theo danh sách diff đã chốt (**hạn cứng 12h00 trưa T3 08/12**), giữ nguyên bố cục nền trắng nét cao và gửi cho TV1 + TV3:
        * **Use Case:** Sửa *"còn sách chưa trả"* $\rightarrow$ *"còn tài liệu chưa trả"*; thêm *Xem điểm & hạng tín nhiệm*; cập nhật `«include»` của *Cho mượn* (tín nhiệm, hạn mức thực tế); thêm 2 nhánh `«extend»` (*Xuất CSV quá hạn*, *Giả lập tua thời gian +15 ngày*); sửa đầu mũi tên chú thích `«include»` sang đầu mở (`- - >`).
        * **Class Diagram:** Giữ nguyên `library.model`; thêm 4 hàm vào `LibraryService` (`simulateTimeTravel`, `calculateReputationScore`, `getReputationRank`, `getEffectiveMaxBooks`), thêm `updateLoanDates` và đổi `qty` $\rightarrow$ `newAvailableQty` ở `LibraryRepository`, thêm static `seedSampleData` ở `SQLiteConnection`.
    * [ ] Tham gia buổi Record MS Teams tối 08/12.
* **Chặng 2 (10/12 – 16/12):**
    * [ ] Nhận xét phần nhóm khác được chia (trước 14/12).
    * [ ] Ôn kỹ `DocumentScreen`, cơ chế `style.css` Light/Dark Mode, `ObservableList`/`CellValueFactory` và giải thích UML cho buổi bảo vệ.

---

### TV5 — Ảnh CSDL/Giao diện Mới, Kiểm duyệt Kỹ thuật & In ấn
* **Chặng 1 (07/12 – 09/12):**
    * [ ] Pull `master`, **xóa file `library.sqlite` cũ**, chạy lại `Main.java` để sinh dữ liệu mẫu mới sạch (10 tài liệu / 5 độc giả / 9 phiếu), rồi chụp và gửi TV1 (**hạn cứng 12h00 trưa T3 08/12**):
        * Ảnh chụp thực tế **3 bảng trong `library.sqlite`** (DB Browser) khớp số liệu mới.
        * Bộ ảnh **4 màn hình bản cuối** (ưu tiên **Light Mode** cho rõ nét khi in A4 đen trắng, kèm thêm 1–2 ảnh **Dark Mode**, ảnh Tooltip biểu đồ cột, ảnh file CSV mở bằng Excel và ảnh `mvn clean test` xanh 15/15).
    * [ ] Cập nhật lại con số trong mục **"Thiết kế CSDL SQLite"** của Báo cáo cho khớp dữ liệu mẫu mới (nếu bản cũ còn ghi 4 tài liệu / 3 độc giả).
    * [ ] Phối hợp TV1 soát kỹ thuật Báo cáo và tham gia buổi Record MS Teams tối 08/12.
* **Chặng 2 (10/12 – 16/12):**
    * [ ] Nhận xét phần nhóm khác được chia (trước 14/12), đại diện (hoặc luân phiên) điền Form nhận xét chung nếu nhóm thống nhất.
    * [ ] Phụ trách in A4 2 mặt và dập ghim quyển Báo cáo (từ đúng file PDF nộp ngày 09/12) mang đi bảo vệ ngày 16/12.
    * [ ] Ôn kỹ `SQLiteConnection`, Single Table Inheritance bảng `documents`, `LoanScreen` và xuất CSV UTF-8 BOM.

---

## 5. Khung Kịch bản Record / Livestream MS Teams (Tối 08/12 — Tổng ~6 phút)

*Không dùng Slide để tránh trùng lặp với buổi bảo vệ trên lớp; mở trực tiếp giao diện ứng dụng, `README.md`/UML và IntelliJ.*

| Phần | Thời lượng | Người nói | Nội dung trình bày trực tiếp |
| :--- | :---: | :---: | :--- |
| **1. Mở đầu & Kiến trúc** | ~1 phút 30 | TV3 | Giới thiệu Nhóm 5, mục tiêu đề tài; mở nhanh 2 sơ đồ UML (hoặc `README.md`) nêu ngắn gọn kiến trúc 3 tầng, 4 tính chất OOP (nhấn mạnh đa hình `Book`/`Thesis` và `LibraryRepository` interface). |
| **2. Demo Live Ứng dụng** | ~3 phút 30 | TV2 (share màn hình) | Chạy trọn 5 bước đã tập nháp (Dashboard + Dark Mode $\rightarrow$ Tài liệu $\rightarrow$ Độc giả & Tín nhiệm $\rightarrow$ Mượn/Trả, khóa Luận văn, Tua +15 ngày, Phạt lũy tiến, Xuất CSV $\rightarrow$ Tắt/mở lại app chứng minh SQLite). |
| **3. Kiểm thử & Kết thúc** | ~1 phút | TV2 | Chạy trực tiếp `mvn clean test` trên IntelliJ hiện xanh **15/15**, cảm ơn giảng viên và kết thúc bản ghi. |

---

## 6. Nguyên tắc Chốt điểm & Kiểm soát Rủi ro

* **Đánh giá thành viên (khóa trong cuộc họp tối 07/12):** Giữ nguyên quy chế minh bạch của Phiên bản 3 (`-0.15`/lần trễ hạn không lý do hoặc vắng/không tương tác; thưởng `+0.15` đến `+0.30` cho thành viên gánh việc tích hợp, vá lỗi, hoàn thiện UI/Báo cáo/Record xuất sắc). Cả 5 thành viên xác nhận công khai trước khi chốt vào Báo cáo PDF.
* **Quy tắc dự phòng (Plan B):** Hạn trưa **12h00 T3 (08/12)** cho UML (TV4) và Bộ ảnh mới (TV5) là nút thắt cổ chai của Báo cáo — ai gặp sự cố kỹ thuật phải báo trước **10h00 sáng 08/12** để nhóm trưởng điều phối xử lý kịp, không để trượt sang ngày 09/12.
* **Kiểm tra sau khi nộp (09/12):** Sau khi bấm nộp trên Teams và Form, mở lại file PDF vừa tải lên và bấm thử link GitHub ở chế độ ẩn danh (Incognito) để chắc chắn repo đang ở chế độ `Public` và file không bị lỗi.