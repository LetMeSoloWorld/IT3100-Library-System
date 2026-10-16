### 1. CÔNG CỤ CHÚNG TA SẼ DÙNG

Chúng ta không cài các hệ quản trị CSDL cồng kềnh (như MySQL hay SQL Server). CSDL của chúng ta chỉ đơn giản là **1 file duy nhất** tên là `library.sqlite`. Để làm việc, tất cả thành viên cần chuẩn bị 2 thứ:

1. **DB Browser for SQLite:** Đây là phần mềm có giao diện cực dễ dùng để chúng ta mở file `library.sqlite` ra xem dữ liệu bên trong có gì, gõ thử lệnh SQL xem có chạy đúng không trước khi đưa vào code Java. (Nhóm trưởng sẽ gửi link tải).

2. **Driver `sqlite-jdbc`:** Một file thư viện phụ trợ để giúp Java "nói chuyện" được với file `.sqlite`. (Nhóm trưởng sẽ hướng dẫn cài vào project).


### 2. QUY TẮC SINH TỒN (BẮT BUỘC TUÂN THỦ)

Để dự án không bị vỡ trận, mọi người tuyệt đối làm theo 4 quy tắc sau:

- **Quy tắc 1: Chỉ có đúng 3 Bảng dữ liệu.**

    - `documents`: Lưu danh sách Sách/Luận văn.

    - `members`: Lưu danh sách Độc giả.

    - `loans`: Lưu các Phiếu mượn/trả sách.

- **Quy tắc 2: KHÔNG DÙNG LỆNH "JOIN".** Lệnh JOIN trong SQL rất rối với người mới. Nếu cần ghép thông tin độc giả và sách vào phiếu mượn, chúng ta sẽ viết 2 lệnh lấy dữ liệu rời nhau, sau đó dùng code Java để ghép lại.

- **Quy tắc 3: Giới hạn 8 câu lệnh SQL.** Suốt cả dự án, anh em chỉ xào đi xào lại đúng 8 mẫu câu lệnh (Thêm, Sửa, Xóa, Tìm kiếm, Tạo bảng). Không chế thêm lệnh lạ.

- **Quy tắc 4: Chỉ có 1 khuôn mẫu Code Java duy nhất.** Nhóm trưởng đã chốt một cấu trúc `try-with-resources` và `PreparedStatement`. Anh em chỉ cần copy/paste cái khung đó, thay câu lệnh SQL của mình vào là chạy. Không cần sáng tạo thêm.


### 3. CHIA ĐỂ TRỊ: AI LÀM VIỆC NẤY

Mỗi người sẽ cầm một mảnh ghép độc lập, khi ghép lại chúng ta sẽ có một app hoàn chỉnh:

- **TV5 (Thợ xây nền móng):** Khởi tạo file `.sqlite`, viết lệnh tạo 3 bảng trống và nạp một vài cuốn sách/độc giả mẫu vào để anh em khác có dữ liệu test.

- **TV1 (Nhóm trưởng):** Lo toàn bộ các hàm Thêm/Sửa/Xóa/Tìm kiếm cho bảng Sách (`documents`).

- **TV3 (Quản lý Độc giả):** Tương tự TV1, nhưng thao tác trên bảng Độc giả (`members`).

- **TV2 (Trùm cuối - Mượn Trả):** Lo phần khó nhất là bảng `loans`. Khi mượn sách thì phải vừa thêm phiếu mượn, vừa trừ số lượng sách (dùng Transaction để đảm bảo không bị lỗi dữ liệu).

- **TV4 (Hậu phương - RAM & Giao diện):** Không cần đụng vào SQL. Sẽ lo xây dựng kho lưu trữ tạm trên RAM để test giao diện trước, và lo phần xử lý báo lỗi (Exception).


**Mục tiêu tuần này:** Tất cả cài xong tool, hiểu bảng của mình gồm các cột gì, và gõ thử lệnh SQL trên phần mềm DB Browser. Nhóm trưởng sẽ gửi hướng dẫn (Roadmap) chi tiết cho từng người!