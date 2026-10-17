## MẪU PROMPT DÀNH CHO THÀNH VIÊN KHI MUỐN HỎI AI (CHỐNG LỆCH THIẾT KẾ NHÓM)
*(Copy nguyên đoạn dưới đây + dán kèm nội dung file .java bạn đang làm vào ChatGPT/Gemini)*

Tôi đang làm bài tập lớn môn Lập trình hướng đối tượng Java (IT3100) cùng nhóm.
Dưới đây là file code khung của nhóm tôi, trong đó có các dòng `// TODO:` và `throw new UnsupportedOperationException("TODO");`.

QUY TẮC BẮT BUỘC CHO BẠN (AI):
1. TUYỆT ĐỐI KHÔNG thay đổi tên package, tên class, các thuộc tính (fields), tên hàm, kiểu trả về hay danh sách tham số đã có sẵn trong file.
2. TUYỆT ĐỐI KHÔNG thêm thư viện ngoài, không tạo thêm class mới.
3. Nếu là file SQL (`SQLiteRepository` / `SQLiteConnection`):
    - Chỉ dùng 3 bảng: `documents` (id, doc_type, title, author, extra_1, extra_2, total_qty, available_qty), `members` (id, student_code, full_name, phone, email, max_books), `loans` (loan_id, member_id, document_id, borrow_date, due_date, return_date, status).
    - Không dùng lệnh JOIN. Chỉ dùng PreparedStatement với dấu `?`.
    - Không đặt `Connection` vào trong `try-with-resources` (chỉ đặt `PreparedStatement` và `ResultSet` vào `try(...)` để không làm đóng mất kết nối chung).
4. Hãy hướng dẫn tôi điền code vào bên trong thân hàm `[TÊN_HÀM_BẠN_CẦN_HỎI]` theo đúng mô tả `// TODO:`. Hãy giải thích từng dòng bằng tiếng Việt dễ hiểu cho người mới học để tôi hiểu bản chất khi đi bảo vệ.

[DÁN TOÀN BỘ NỘI DUNG FILE .JAVA CỦA BẠN VÀO ĐÂY]