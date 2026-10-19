# CẨM NANG GIT & GITHUB THỰC CHIẾN TỪ CON SỐ 0
*Tài liệu nội bộ dành cho đội phát triển dự án.*

---

## PHẦN 1: HIỂU BẢN CHẤT - CHÚNG TA ĐANG DÙNG CÁI GÌ?

Nhiều người lầm tưởng Git và GitHub là một. Sự thật là:

1. **Git (Cỗ máy thời gian):** Là một phần mềm chạy ngầm dưới máy tính của bạn. Nó theo dõi sự thay đổi của từng dòng code. Nó cho phép bạn "lưu" lại trạng thái code ở một thời điểm (như save game) và quay lại nếu lỡ làm hỏng.
2. **GitHub (Đám mây):** Là một trang web (như Google Drive) lưu trữ các "bản save game" của toàn bộ thành viên. Nó giúp mọi người chia sẻ code cho nhau mà không cần copy qua USB.
3. **GitHub Desktop:** Bình thường, để ra lệnh cho Git, lập trình viên phải gõ những dòng lệnh đen ngòm (CLI). GitHub Desktop là một ứng dụng có nút bấm giao diện để làm thay việc gõ lệnh đó cho người mới.

### 3 Khu Vực Trong Git (Rất Quan Trọng)
Dù bạn dùng nút bấm nào, đoạn code của bạn luôn đi qua 3 khu vực này:
* **Working Directory (Thư mục làm việc):** Nơi bạn đang mở IntelliJ và gõ code.
* **Local Repository (Kho chứa dưới máy):** Khi bạn ấn `Commit`, code được gói gém và lưu an toàn vào kho dưới máy tính của bạn. (Chưa có mạng vẫn làm được).
* **Remote Repository (Kho chứa trên mạng - GitHub):** Khi bạn ấn `Push`, gói hàng đó mới thực sự bay lên mạng để người khác thấy.

---

## PHẦN 2: TỪ ĐIỂN THUẬT NGỮ (LINGO)

Để giao tiếp chuẩn như lập trình viên, hãy thuộc các từ này:
* **Repository (Repo):** Dự án của chúng ta.
* **Branch (Nhánh):** Các không gian làm việc song song. Nhánh `master` là thân cây chính, chứa code hoàn chỉnh nhất. Các tính năng mới phải được làm ở "cành" (nhánh phụ).
* **Commit:** Hành động đóng gói và dán nhãn những dòng code bạn vừa viết.
* **Push (Đẩy):** Tải các Commit từ máy bạn lên GitHub.
* **Fetch (Cập nhật tin):** Kiểm tra xem trên GitHub có ai vừa tải gì mới lên không (chỉ xem, không tải về).
* **Pull (Kéo):** Tải code mới từ GitHub đè vào máy mình. (`Pull` = `Fetch` + Tự động gộp).
* **Pull Request (PR - Yêu cầu gộp code):** Khi làm xong nhánh phụ, bạn tạo PR để xin Leader: *"Code em làm xong rồi, anh review và gộp nó vào nhánh master nhé!"*.
* **Merge (Gộp):** Hành động Leader đồng ý chèn code của bạn vào nhánh `master`.
* **Conflict (Xung đột):** Khi 2 người cùng sửa chung 1 dòng code, Git sẽ không biết nghe ai. Phải có người đứng ra giải quyết bằng tay.

---

## PHẦN 3: NHỮNG NGUYÊN TẮC THÉP CỦA NHÓM

Nếu vi phạm những điều này, dự án sẽ nát:
1. **KHÔNG AI ĐƯỢC CODE TRỰC TIẾP TRÊN NHÁNH `master`.** Nhánh `master` đã được khóa. Mọi người bắt buộc phải tạo nhánh riêng.
2. **File `.gitignore` là thánh chỉ:** Dự án Java (IntelliJ) luôn sinh ra rác (thư mục `target/`, `.idea/`). `.gitignore` làm nhiệm vụ cấm Git đưa các file này lên mạng để tránh gây lỗi máy người khác. **Tuyệt đối không xóa hay cố tình push các file này.**
3. **Luôn Pull trước khi code:** Bắt đầu ngày làm việc mới phải kéo code mới nhất từ `master` về để tránh tụt hậu.

---

## PHẦN 4: QUY TRÌNH LÀM VIỆC CHUẨN (WORKFLOW)

Khi Leader giao cho bạn làm một chức năng (ví dụ: Chức năng Mượn Sách), hãy làm chính xác 4 bước sau trên GitHub Desktop:

### Bước 1: Đồng bộ hóa (Xuất phát điểm chuẩn)
* Mở GitHub Desktop, chọn **Current Branch** là `master`.
* Bấm nút **Fetch origin** (Nếu nó hiện chữ **Pull**, bấm vào đó luôn).
* *Ý nghĩa:* Lấy code mới nhất của cả nhóm về máy.

### Bước 2: Tách nhánh (Branching)
* Bấm vào ô **Current Branch** -> Chọn **New Branch**.
* Đặt tên có nghĩa: `feature/muon-sach`, `fix/loi-giao-dien`.
* Bấm **Create branch**.
* *Ý nghĩa:* Bạn vừa tạo một không gian an toàn. Mọi thứ bạn phá ở đây không ảnh hưởng đến ai.

### Bước 3: Code & Commit
* Mở IntelliJ và code bình thường.
* Sau khi xong 1 cụm logic (ví dụ: Xong nút bấm, hoặc xong kết nối CSDL), mở GitHub Desktop lên.
* Bạn sẽ thấy các file vừa sửa hiện ở cột trái.
* Ở góc dưới cùng bên trái, viết mô tả ngắn gọn: *"Thêm giao diện mượn sách"*.
* Bấm **Commit to [tên-nhánh]**.
* *Ý nghĩa:* Lưu trạng thái code thành 1 "điểm hồi sinh". (Có thể commit nhiều lần trước khi nộp).

### Bước 4: Nộp bài (Push & Pull Request)
* Bấm nút **Publish branch** (hoặc **Push origin**) để đưa nhánh này lên mạng.
* Bấm nút **Create Pull Request** xuất hiện trên GitHub Desktop.
* Trình duyệt tự mở ra GitHub. Bấm **Create pull request** để gửi cho Leader.
* Nhiệm vụ của bạn kết thúc. Đợi Leader vào xem xét.

---

## PHẦN 5: CÁC TÌNH HUỐNG THƯỜNG GẶP (FAQ)

### 1. Leader báo code của em bị lỗi, cần sửa thêm, em phải làm gì?
* Không cần tạo Pull Request mới!
* Bạn chỉ cần mở máy lên, vẫn ở nhánh đó, sửa lại code trong IntelliJ.
* Xong lại vào GitHub Desktop -> **Commit** -> **Push**.
* Mọi thứ bạn Push sẽ tự động được cập nhật vào cái Pull Request cũ trên web.

### 2. Xung đột code (Conflict) là gì và giải quyết ra sao?
* **Hiện tượng:** Bạn và một bạn khác vô tình sửa cùng 1 hàm trong 1 file. Người kia nộp bài trước, Leader đã gộp vào `master`. Khi bạn nộp sau, GitHub sẽ báo "Conflict".
* **Cách giải quyết:** Mở IntelliJ lên, đi tìm file bị lỗi. Bạn sẽ thấy những ký tự kỳ lạ:
  ```java
  <<<<<<< HEAD
  String chao = "Xin chào các bạn"; // Code của người kia
  =======
  String chao = "Hello everyone"; // Code của bạn
  >>>>>>> feature/cua-ban
  ```
* Bàn bạc với bạn kia xem lấy dòng nào. Xóa các ký tự thừa (`<<<<`, `====`, `>>>>`) đi. Lưu file, rồi Commit và Push lại.

### 3. Làm sao để xem bản code mẫu (Đáp án tham khảo)?
* Leader đã tạo sẵn một nhánh tên là `reference-pull` chứa code hoàn chỉnh.
* **Cách xem:** Trên GitHub Desktop, bấm **Current Branch** -> Chọn nhánh `reference-pull`. Lúc này code trong IntelliJ của bạn tự động biến thành code đáp án để học hỏi.
* **Cách về lại:** Xem xong, bấm **Current Branch** -> Chọn lại nhánh bạn đang làm việc dở (`feature/...`) để code tiếp.
* *(Lưu ý: Tuyệt đối không chỉnh sửa gì trên nhánh reference-pull).*

---
*Cùng nhau tuân thủ quy trình, chúng ta sẽ có một kỳ làm đồ án vui vẻ và không ai phải thức đêm vá lỗi đè code!*