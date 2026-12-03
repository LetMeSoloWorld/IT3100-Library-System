# KẾ HOẠCH PHÂN CÔNG CHẶNG VỀ ĐÍCH (PHIÊN BẢN 4)

**Môn học:** Lập trình Hướng đối tượng (IT3100) — **Nhóm 5**  
**Phạm vi:** Chặng cuối từ **04/12/2026 → 09/12/2026** (và hậu kỳ **10/12 → 16/12/2026**)  
**Lưu ý cấu trúc:** File này thay thế lịch cũ của `Phancongv3.md` và chạy **song song** với `ThucDon_TinhNang_ChangB.md`. Mọi thông số kỹ thuật tính năng xem bên file Thực đơn; file này chỉ chốt **Mốc giờ cứng & Trách nhiệm bàn giao**.

---

## 1. Quy tắc Tháo gỡ Phụ thuộc (Để cả nhóm không bị loạn)

Toàn bộ phần việc còn lại được chia làm **3 nhịp cứng nối tiếp nhau** — **KHÔNG làm trước việc của nhịp sau khi nhịp trước chưa khóa**:

1. **Nhịp 1 — Khóa Sản phẩm (`04/12 → 12h trưa T7, 05/12`):** Dồn toàn lực code & merge tính năng trong `ThucDon_TinhNang_ChangB.md`. Đúng **12h trưa Thứ 7 (05/12) ĐÓNG BĂNG CODE 100%** (những gì chưa kịp merge coi như cắt bỏ để bảo toàn tiến độ chung).
2. **Nhịp 2 — Đóng gói Sản phẩm (`Chiều T7 05/12 → CN 06/12`):** Dựa trên *đúng những gì đã có trên `master` sau giờ đóng băng* để: Test chéo & dọn Repo Git → Chụp bộ ảnh bản cuối → Cập nhật nhẹ UML/DB → Làm Slide, hoàn thiện Báo cáo (theo luồng riêng), viết Kịch bản chi tiết & **Record Video trên MS Teams**.
3. **Nhịp 3 — Kiểm duyệt & Nộp bài (`T2 07/12 → T4 09/12`):** Rà soát đồng bộ 3 đầu mục → Chốt công khai Bảng điểm thành viên (`T2 07/12`) → Ngày đệm xuất PDF (`T3 08/12`) → **Nộp cứng `T4 09/12`**.

---

## 2. Lịch Trình Tổng Thể Chặng Về Đích

| Mốc thời gian | Trọng tâm & Đầu ra bắt buộc | Ai chịu trách nhiệm chính |
| :--- | :--- | :--- |
| **T6, 04/12** | • TV1 đẩy xong backend `#2 Tua ngày` + `#3 Điểm tín nhiệm` lên `master` sớm nhất có thể (ưu tiên sáng/trưa T6) để TV3 & TV5 kéo về nối UI.<br>• TV4 dựng khung CSS + Sidebar + Dark Mode + `Icons.java` + `DashboardScreen`.<br>• TV5 bơm dữ liệu mẫu giàu + làm nút Xuất CSV + Tua ngày trên `LoanScreen`.<br>• TV3 làm `Toast.java` + cột Điểm tín nhiệm trên `MemberScreen`. | **TV1, TV3, TV4, TV5** *(TV2 rà soát lỗi Vùng 3 nếu phát sinh & lên khung nháp kịch bản demo)* |
| **Sáng T7, 05/12**<br>*(Chốt cứng **12h00**)* | • Review & merge toàn bộ PR hoàn thiện vào `master`.<br>• **12h00 T7 (05/12): ĐÓNG BĂNG CODE 100%.**<br>• Test chéo toàn luồng trên SQLite, chạy xanh 13 test JUnit, dọn sạch repo Git (`library.sqlite`, file rác IDE) và chốt `README.md`. | **TV1** giữ cổng `master`; **Cả nhóm** test chéo |
| **Chiều – Tối T7, 05/12** | • Chụp trọn bộ ảnh màn hình bản cuối (Dashboard, 3 màn hình, Dark Mode, bôi đỏ quá hạn, chặn mượn, CSV mở bằng Excel) đẩy vào thư mục chung.<br>• Cập nhật khớp 2–3 dòng hàm mới trên Class Diagram Mermaid (TV4) và ảnh DB mới nếu đổi dữ liệu mẫu (TV5).<br>• TV3 dựng hoàn chỉnh **Slide** từ ảnh thật; TV1 ghép ảnh & hoàn thiện bản thảo **Báo cáo**.<br>• TV2 + TV1 chốt **Kịch bản Video 5–7 phút** bám sát 100% tính năng đã đóng băng. | **TV1** (Báo cáo + ảnh), **TV3** (Slide), **TV2** (Kịch bản Video), **TV4/TV5** (Sync UML/DB) |
| **CN, 06/12** | • Chạy nháp (Rehearsal) ít nhất 1 lần: kiểm tra mic, cỡ chữ màn hình, thứ tự bấm nút mượt không vấp.<br>• **Record Video giới thiệu & demo chính thức trên kênh MS Teams** (dư thời gian quay lại lần 2 nếu cần). | **Cả nhóm** *(TV1 kiểm duyệt nhịp quay; TV2/TV1 thao tác demo & thuyết minh)* |
| **T2, 07/12** | • Cả nhóm đọc chéo rà soát tính thống nhất giữa **Code – Báo cáo – Slide – Video**.<br>• **21h00 T2 (07/12):** Công khai và chốt đồng thuận **Bảng đánh giá điểm thành viên** (ghi nhận rõ công thưởng/trừ trễ hạn) để khóa vào Báo cáo. | **Cả nhóm** |
| **T3, 08/12** | • **Ngày đệm bắt buộc:** Soát chính tả, mục lục tự động, đánh số trang, kiểm tra độ rõ UML khi in đen trắng A4 → xuất file **PDF bản cuối**.<br>• Kiểm tra lại quyền truy cập link GitHub và file Record trên kênh Teams. | **TV1** chủ trì, **TV5** hỗ trợ soát kỹ thuật |
| **T4, 09/12** | • **NỘP CHÍNH THỨC ĐỦ 3 ĐẦU MỤC TRƯỚC HẠN:**<br>  1. Báo cáo BTL (Assignment MS Teams)<br>  2. Link Source Code Git (Form)<br>  3. Video Record giới thiệu BTL (Kênh MS Teams của nhóm) | **TV1** nộp & chụp ảnh xác nhận gửi nhóm |
| **10/12 → 16/12+** | • Chia đều danh sách nhận xét các nhóm khác, hoàn thành Form trước **14/12**.<br>• In & đóng quyển Báo cáo bản cứng (từ đúng file PDF nộp ngày 09/12).<br>• **14–15/12:** Họp vấn đáp thử nội bộ (thống nhất chiến thuật giữ chuỗi câu hỏi của thầy).<br>• **16/12+:** Bảo vệ offline trên lớp & điền phản hồi môn học. | **Cả nhóm** |

---

## 3. Checklist Tóm Gọn Theo Từng Thành Viên (Từ 04/12 đến 09/12)

### TV1 (Nhóm trưởng) — Giữ lõi, Giữ cổng Git & Chủ biên Báo cáo
* [ ] **Sáng/Trưa 04/12:** Đẩy sớm backend `#2 Tua ngày` và `#3 Điểm tín nhiệm` lên `master` để nhóm nối UI.
* [ ] **12h00 05/12:** Merge các nhánh đạt chuẩn, đóng băng code, dọn sạch repo Git & cập nhật `README.md`.
* [ ] **Chiều 05/12 – 07/12:** Chụp bộ ảnh bản cuối, hoàn thiện file Báo cáo (tại luồng soạn thảo riêng), điều phối quay Video Teams và gửi công khai bảng điểm thành viên tối `07/12`.
* [ ] **08/12 – 09/12:** Xuất PDF bản in, nộp đủ 3 đầu mục đúng hạn `09/12`.

### TV2 — Kịch bản Demo, Kiểm thử & Tham gia Record Teams *(Cơ hội gỡ điểm)*
* [ ] **04/12 – Sáng 05/12:** Hỗ trợ fix ngay nếu phát sinh lỗi ở Vùng 3 SQLite; tham gia test chéo toàn bộ luồng nghiệp vụ khi ghép nhánh.
* [ ] **Chiều 05/12:** Viết **Kịch bản Video 5–7 phút** chi tiết từng câu dẫn và bước bấm chuột (bám đúng các tính năng đã lên `master` lúc `12h00 05/12`).
* [ ] **06/12:** Chạy nháp và tham gia dẫn/thao tác chính trong buổi **Record Teams** để gỡ điểm sau đợt trễ Vùng 3.

### TV3 — Giao diện Độc giả (`MemberScreen`), `Toast` & Chủ công Slide
* [ ] **Trước 12h00 05/12:** Hoàn thiện PR `Toast.java` + cột Điểm tín nhiệm trên `MemberScreen` (làm thêm Live Search nếu còn thời gian).
* [ ] **Chiều – Tối 05/12:** Thiết kế hoàn chỉnh **Slide giới thiệu BTL** bằng ảnh bản cuối (ngắn gọn, trực quan, không nhồi chữ).
* [ ] **06/12 – 07/12:** Chỉnh sửa Slide nếu cần trước lúc quay Video; tham gia Record & rà soát chéo.

### TV4 (UI Lead) — Lột xác Giao diện, Dashboard & Đồng bộ UML
* [ ] **Trước 12h00 05/12:** Hoàn thiện PR khung Sidebar + `style.css` + tô đỏ `OVERDUE` + Dark Mode (`Icons.java`) + `DashboardScreen` (biểu đồ thật).
* [ ] **Chiều 05/12:** Cập nhật nhanh 2–3 dòng hàm mới (nếu có) trên Class Diagram Mermaid, xuất lại ảnh PNG nền trắng gửi TV1 & TV3.
* [ ] **06/12 – 07/12:** Tham gia test giao diện trước khi quay Video và rà soát chéo tài liệu.

### TV5 — Dữ liệu mẫu, `LoanScreen` (Tua ngày + CSV) & Kiểm duyệt Kỹ thuật
* [ ] **Trước 12h00 05/12:** Hoàn thiện PR bơm dữ liệu mẫu giàu trong `SQLiteConnection` + nút Tua ngày & nút Xuất `.csv` (UTF-8 BOM) trên `LoanScreen`.
* [ ] **Chiều 05/12:** Chụp lại ảnh 3 bảng DB trong DB Browser nếu dữ liệu mẫu đã thay đổi để đồng bộ mục CSDL trong Báo cáo.
* [ ] **06/12 – 08/12:** Tham gia Record Teams và hỗ trợ TV1 soát lỗi kỹ thuật/định dạng PDF trước khi nộp `09/12`.

---

## 4. Nguyên tắc Xử lý Điểm Thành viên (Chốt tối 07/12)

* Mọi thành viên đều được đánh giá minh bạch theo thực tế đóng góp, đúng tiến độ và thái độ phối hợp (ghi nhận rõ việc trễ Vùng 3 và mức độ hoàn thành các đầu việc gỡ điểm ở chặng cuối).
* Bảng điểm dự kiến được gửi công khai trong nhóm lúc **21h00 Thứ 2 (07/12)** để cả 5 người rà soát và đồng thuận trước khi khóa sổ đưa vào Báo cáo nộp ngày `09/12`.