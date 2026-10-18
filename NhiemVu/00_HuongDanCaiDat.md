# BƯỚC 0: TẢI VÀ CÀI ĐẶT CÔNG CỤ (BẮT BUỘC VỚI TOÀN NHÓM)

Chào anh em, để bắt đầu dự án, chúng ta cần trang bị đủ "vũ khí". Anh em hãy làm lần lượt từng bước dưới đây, tuyệt đối không nhảy cóc nhé. Quá trình này mất khoảng 15-20 phút.

---

## 1. MẢNG LƯU TRỮ MÃ NGUỒN (GITHUB & GITHUB DESKTOP)
Chúng ta sẽ làm việc nhóm, nên code không để trên máy cá nhân mà để trên GitHub.
- **Bước 1.1:** Nếu chưa có tài khoản, hãy vào [github.com](https://github.com/) để đăng ký 1 tài khoản miễn phí.
- **Bước 1.2:** Nhắn tên tài khoản (username) của bạn vào group chat để Nhóm trưởng add bạn vào kho code chung (Repository) của nhóm.
- **Bước 1.3:** Tải **GitHub Desktop** tại [desktop.github.com](https://desktop.github.com/). Đây là phần mềm giúp tải code về và đẩy code lên chỉ bằng vài nút bấm (không cần gõ lệnh Git phức tạp).
- **Bước 1.4:** Cài đặt GitHub Desktop, đăng nhập bằng tài khoản GitHub của bạn. Sau đó bấm `File` -> `Clone repository...` -> Chọn kho code của nhóm mình và bấm `Clone` để tải toàn bộ mã nguồn về máy tính.

---

## 2. MẢNG VIẾT CODE (INTELLIJ IDEA & JDK)
Chúng ta thống nhất dùng IntelliJ IDEA làm trình soạn thảo chính để không bị lệch môi trường.
- **Bước 2.1:** Vào trang chủ JetBrains tải **IntelliJ IDEA** bản **Community Edition** (Bản này miễn phí, nhớ tải đúng bản Community, đừng tải bản Ultimate bắt trả phí). Link tải: [jetbrains.com/idea/download/](https://www.jetbrains.com/idea/download/)
- **Bước 2.2:** Cài đặt xong, mở IntelliJ lên. Chọn `Open` -> Tìm đến cái thư mục project mà GitHub Desktop vừa tải về ở Bước 1.4 để mở lên.
- **Bước 2.3 (Cực kỳ quan trọng - Cài JDK 21):** 
  - Khi mở code lên, IntelliJ có thể sẽ báo thiếu JDK (Java Development Kit). 
  - Bạn vào `File` -> `Project Structure` -> `Project`. Ở phần `SDK`, nếu thấy báo đỏ (No SDK), hãy xổ xuống chọn `Download JDK...` -> Chọn phiên bản **21** (Vendor: Oracle OpenJDK hoặc Amazon Corretto đều được) -> Bấm Download để nó tự tải về.
- **Bước 2.4 (Đồng bộ Maven):**
  - Nhìn sang mép bên phải màn hình IntelliJ, bạn sẽ thấy một chữ **"m" (Maven)**. Bấm vào đó, rồi bấm nút **Reload All Maven Projects** (icon hình 2 mũi tên xoay tròn). 
  - Bước này giúp IntelliJ tự động tải thư viện `sqlite-jdbc` về máy cho bạn. Chờ nó chạy cái thanh bar ở dưới đáy màn hình xong là ok.

---

## 3. MẢNG CƠ SỞ DỮ LIỆU (DB BROWSER FOR SQLITE)
Vì dự án dùng SQLite (CSDL dạng file cục bộ), chúng ta cần phần mềm để mở file này ra xem như xem Excel.
- **Bước 3.1:** Vào [sqlitebrowser.org/dl/](https://sqlitebrowser.org/dl/)
- **Bước 3.2:** Tải bản **Standard installer for 64-bit Windows** và cài đặt (Cứ bấm Next l
- iên tục).
- **Bước 3.3:** Khi nào Nhóm trưởng (hoặc TV5) thông báo đã tạo xong file `library.sqlite`, bạn chỉ cần mở phần mềm này lên, bấm `Open Database` và chọn file `.sqlite` đó trong thư mục code của bạn để xem dữ liệu.

---

## ✅ BƯỚC KIỂM TRA (CHECKLIST HOÀN THÀNH)
Sau khi cài xong 3 phần trên, hãy mở thư mục `src/main/java/library/Main.java` trên IntelliJ, bấm nút **Run** (hình tam giác màu xanh lá cây). 
- Nếu máy console bên dưới chạy không báo lỗi đỏ lòm, tức là máy bạn đã sẵn sàng chiến đấu! 
- Nếu có lỗi, chụp ngay màn hình gửi lên group để Nhóm trưởng hỗ trợ xử lý. Cài xong cái này thì anh em bắt đầu đọc tiếp file `01_MoDau_Va_VaiTro_SQL.md` nhé!