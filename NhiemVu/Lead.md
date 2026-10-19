# CẨM NANG GIT & GITHUB DÀNH RIÊNG CHO TEAM LEAD

*Tài liệu tác chiến dành cho Trưởng nhóm dự án (Tuyệt mật).*

Với tư cách là Leader, bạn là **"Người gác cổng" (Gatekeeper)**. Code từ máy thành viên không thể tự động chạy vào dự án chung nếu không qua tay bạn duyệt. Dưới đây là toàn bộ quy trình và bí kíp để bạn quản lý nhóm hiệu quả.

---

## PHẦN 1: THIẾT LẬP DỰ ÁN BAN ĐẦU (CHỈ LÀM 1 LẦN)

### 1. Phân quyền thành viên (Collaborators)
* Truy cập GitHub.com -> Vào Repo -> **Settings** -> **Collaborators**.
* Nhấn **Add people** -> Điền username/email GitHub của các thành viên.
* *Lưu ý:* Phải nhắc các bạn vào Email hoặc vào Github để bấm nút "Accept Invitation" (Chấp nhận lời mời) thì mới có quyền nộp code.

### 2. Khóa nhánh chính (`master`)
Đây là thao tác quan trọng nhất để ngăn thành viên lỡ tay push đè code:
* Vào **Settings** -> **Branches** -> **Add branch protection rule**.
* Ô **Branch name pattern**: Điền chính xác chữ `master`.
* Tích chọn: **Require a pull request before merging**.
* Tích chọn: **Require approvals** (Chọn 1 approval - Tức là phải có 1 người duyệt, chính là bạn).
* Kéo xuống dưới cùng nhấn **Save changes**.

### 3. Cấu hình nhánh đáp án (`reference-pull`)
* Tạo thêm 1 rule mới trong **Settings -> Branches**.
* Ô **Branch name pattern**: Điền `reference-pull`.
* Tích chọn **Lock branch** (Dưới cùng).
* *Kết quả:* Nhánh này trở thành "Bảo tàng", mọi người có thể lấy về xem nhưng tuyệt đối không ai (kể cả bạn) lỡ tay push nhầm code mới vào đây được.

---

## PHẦN 2: QUY TRÌNH KIỂM DUYỆT BÀI NỘP (DAILY WORKFLOW)

Khi một thành viên nhắn: *"Anh ơi em gửi Pull Request (PR) chức năng X rồi nhé!"*, đây là quy trình 4 bước chuẩn World-Class của bạn:

### Bước 1: Xem lướt trên web (Code Review)
* Vào Repo trên GitHub.com -> Tab **Pull Requests**.
* Nhấp vào PR của thành viên đó.
* Chuyển sang tab **Files changed**:
  * Chữ màu xanh (dấu `+`): Code họ mới thêm.
  * Chữ màu đỏ (dấu `-`): Code họ đã xóa.
* *Kinh nghiệm:* Xem nhanh xem họ có lỡ push file rác (`target/`, `.idea/`) lên không. Nếu có, bắt họ xóa.

### Bước 2: Test code thực tế trên máy bạn (Local Testing)
Đừng bao giờ tin tưởng code chỉ bằng việc đọc. Hãy chạy thử:
1. Mở GitHub Desktop của bạn -> Nhấn **Fetch origin**.
2. Bấm vào ô **Current Branch** -> Chuyển sang nhánh của thành viên (ví dụ: `origin/feature/chuc-nang-X`).
3. Mở IntelliJ (code trên máy bạn lúc này sẽ tự đổi thành code của họ).
4. Bấm **Run** để test phần mềm. Nếu chạy ngon lành, không lỗi -> Pass.

### Bước 3: Phê duyệt (Approve) và Gộp (Merge)
* Quay lại trang PR trên GitHub.com.
* Góc trên bên phải, bấm **Review changes**.
* Nếu code tốt: Tích **Approve** -> Nhấn **Submit review**.
* Sau đó nhấn nút xanh lá cây to đùng: **Merge pull request** -> **Confirm merge**.
* Xin chúc mừng, tính năng mới đã chính thức thuộc về dự án!

### Bước 4: Dọn dẹp & Cập nhật máy bạn
* Sau khi merge xong trên web, hãy xóa nhánh phụ đó đi cho đỡ rác (Bấm nút **Delete branch** ngay trên web).
* Mở GitHub Desktop của bạn -> Chuyển lại về nhánh `master`.
* Bấm **Fetch / Pull origin** để kéo đoạn code bạn vừa duyệt từ mạng về lại máy tính của mình. 

---

## PHẦN 3: CẨM NANG XỬ LÝ SỰ CỐ (TROUBLESHOOTING)

### Sự cố 1: Thành viên báo "Anh ơi em bị Conflict rồi"
* **Nguyên nhân:** Thành viên đó và một người khác cùng sửa chung 1 dòng ở 1 file. 
* **Cách xử lý của Leader:**
  1. Bảo thành viên đó tự giải quyết: Nhắc họ `Pull` nhánh `master` mới nhất về máy họ, tự sửa file bị conflict dưới IntelliJ của họ, rồi Push lại. (Đẩy trách nhiệm cho người làm tính năng).
  2. Nếu họ không biết làm: Bạn mở PR của họ trên web, Github sẽ có nút **Resolve Conflicts**. Bạn vào đó, đọc xem nên giữ lại dòng code nào, xóa dòng nào, rồi bấm **Mark as resolved** -> **Commit merge**.

### Sự cố 2: Có người lỡ đẩy file rác (`.idea`, `target`) lên GitHub
Dù đã nhắc nhưng đôi khi file `.gitignore` bị thiết lập sai khiến rác bay lên mạng.
* **Cách Leader dọn rác:**
  1. Trên IntelliJ của máy Leader (đang ở nhánh `master`), mở Terminal (Góc dưới cùng).
  2. Gõ lệnh sau để xóa file rác khỏi bộ nhớ Git (nhưng giữ nguyên trên máy tính):
     ```bash
     git rm -r --cached target/
     git rm -r --cached .idea/
     ```
  3. Mở GitHub Desktop, bạn sẽ thấy nó ghi nhận là các file đó bị xóa (dấu đỏ). Commit với nội dung "Xóa file rác" và Push lên lại. 
  4. Sau đó kiểm tra lại file `.gitignore` xem đã chuẩn chưa.

### Sự cố 3: Thành viên nộp bài nhưng code chạy bị lỗi
* Trên web GitHub, trong tab **Files changed** của PR đó, bạn di chuột vào dòng code bị lỗi, bấm biểu tượng dấu cộng (`+`).
* Ghi comment: *"Đoạn này bị NullPointerException, em check lại vòng lặp nhé"*.
* Nhấn **Request changes** thay vì Approve.
* PR sẽ bị chặn lại không cho Merge. Khi nào thành viên sửa xong trên máy họ, Push lên lại, bạn thấy OK mới Approve.

---

## PHẦN 4: TƯ DUY CỦA MỘT LEADER GIỎI

1. **Tin tưởng nhưng phải xác minh:** Không bao giờ bấm Merge mà không lướt qua xem code thay đổi những gì. 1 cú click nhầm có thể làm hỏng công sức của cả nhóm.
2. **Commit rõ ràng:** Yêu cầu thành viên viết commit rõ ràng. Ví dụ không viết là "sua code", "update", "ahihi". Phải viết: "Thêm API kết nối CSDL độc giả".
3. **Thường xuyên liên lạc:** Git chỉ là công cụ, giao tiếp mới là chìa khóa. Luôn nhắn tin cho nhóm: *"Anh vừa merge chức năng mượn sách vào master rồi nhé, mọi người pull về đi!"* để cả team luôn đồng bộ.