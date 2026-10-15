# HỆ THỐNG QUẢN LÝ THƯ VIỆN (BTL IT3100 - HUST)

## 1. Mục tiêu & Lộ trình 6 tuần (Tuần 7 -> Tuần 12)
- **Đầu ra cuối kỳ (Tuần 12):** Ứng dụng Quản lý Thư viện có Giao diện đồ họa (JavaFX) + Cơ sở dữ liệu thật (SQLite) + Báo cáo UML.
- **Chiến thuật:** Không đợi học xong hết lý thuyết mới làm. Chia làm 3 chặng:
    - **Tuần 7:** Hoàn thiện các lớp dữ liệu (`model`), nghiệp vụ (`service`) và chạy **Demo Console trên RAM (`InMemoryRepository`)**.
    - **Tuần 8 - 10:** Ghép Cơ sở dữ liệu **SQLite (`SQLiteRepository`)** và bắt lỗi (`LibraryException`).
    - **Tuần 10 - 11:** Ghép 3 màn hình **JavaFX (`ui`)** và vẽ biểu đồ **UML**.

## 2. Cách 4 thư mục (Package) tương tác với nhau
Luồng chạy của 1 tính năng luôn đi theo 1 chiều duy nhất:
`[1. ui (Màn hình)]` ---> gọi ---> `[2. service (Kiểm tra luật)]` ---> gọi ---> `[3. repository (Lưu RAM / SQLite)]`
*(Trong đó `[4. model]` gồm `Book`, `Thesis`, `Member`, `LoanRecord` là các cục dữ liệu được truyền qua lại giữa các tầng).*

## 3. Phân công phụ trách (17 file .java cho 5 thành viên)
| Thành viên | Phần phụ trách chính | Các file nắm giữ |
| :--- | :--- | :--- |
| **TV1 (Nhóm trưởng)** | Tài liệu (`Book`, `Thesis`) & Khung chung | `Main.java`, `Document.java`, `Book.java`, `Thesis.java`, `LibraryRepository.java`, Vùng 1 trong `LibraryService` & `SQLiteRepository` |
| **TV2** | Mượn / Trả & Tính phạt quá hạn | `LoanRecord.java`, Vùng 3 (Mượn/Trả & Transaction) trong `LibraryService`, `InMemoryRepository` & `SQLiteRepository` |
| **TV3** | Độc giả (`Member`) | `Person.java`, `Member.java`, Vùng 2 (Độc giả) trong `LibraryService` & `SQLiteRepository`, `MemberScreen.java` |
| **TV4** | Ngoại lệ, Kho RAM & Khung JavaFX | `LibraryException.java`, `InMemoryRepository.java` (dữ liệu mẫu), Khung cửa sổ `DocumentScreen.java` |
| **TV5** | Kết nối SQLite, Console, Thống kê & UML | `SQLiteConnection.java`, `ConsoleUI.java`, Hàm thống kê trong `LibraryService`, `LoanScreen.java`, Biểu đồ UML |

## 4. Nhiệm vụ cụ thể ngay sau buổi họp hôm nay
1. **Nhóm tìm hiểu SQLite sớm (TV5 & TV2):**
    - Tải phần mềm **DB Browser for SQLite** mở thử file `library.sqlite` vừa sinh ra khi chạy `Main.java`.
    - Đọc hiểu file `SQLiteConnection.java` và `SQLiteRepository.java`, ghi 3-5 dòng tóm tắt vào `notes/<tên>.md`.
2. **Nhóm đọc hiểu tầng Model & Service (TV1, TV3, TV4):**
    - Đọc các file trong `library/model/` và `LibraryService.java`.
    - Viết 3-5 dòng giải thích bằng lời của mình (lớp đó có thuộc tính gì, kế thừa/ghi đè ở đâu) vào `notes/<tên>.md` và Push lên GitHub.