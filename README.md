# HỆ THỐNG QUẢN LÝ THƯ VIỆN (BTL IT3100 - HUST)

## 1. Mục tiêu & Lộ trình 6 tuần (Tuần 7 -> Tuần 12)
- **Đầu ra cuối kỳ (Tuần 12):** Ứng dụng Quản lý Thư viện có Giao diện đồ họa (JavaFX thuần code Java) + Cơ sở dữ liệu thật (SQLite) + Báo cáo UML.
- **Chiến thuật triển khai (3 chặng):**
    - **Chặng 1 (Hết Tuần 7):** Hoàn thiện các lớp thực thể (`model`), luật nghiệp vụ (`service`), kho lưu trữ trên RAM (`InMemoryRepository`) và chạy **Demo Console (`ConsoleUI`)**.
    - **Chặng 2 (Tuần 8 - 10):** Ghép Cơ sở dữ liệu **SQLite (`SQLiteConnection`, `SQLiteRepository`)** và hoàn thiện xử lý ngoại lệ (`LibraryException`).
    - **Chặng 3 (Tuần 10 - 11):** Xây dựng 3 màn hình **JavaFX (`DocumentScreen`, `MemberScreen`, `LoanScreen`)** và vẽ biểu đồ lớp **UML**.

## 2. Kiến trúc 4 Package & Luồng chạy của 1 tính năng
Luồng dữ liệu trong ứng dụng luôn đi theo một chiều duy nhất:
`[1. ui (Màn hình Console / JavaFX)]` ---> gọi ---> `[2. service (Kiểm tra luật nghiệp vụ bằng Java)]` ---> gọi ---> `[3. repository (Lưu vào RAM hoặc SQLite)]`
*(Trong đó `[4. model]` gồm `Document`, `Book`, `Thesis`, `Person`, `Member`, `LoanRecord` là các đối tượng dữ liệu được truyền qua lại giữa các tầng).*

## 3. Phân công phụ trách tổng thể (17 file .java cho 5 thành viên)
| Thành viên | Phần phụ trách chính | Các file nắm giữ |
| :--- | :--- | :--- |
| **TV1 (Nhóm trưởng)** | Tài liệu (`Book`, `Thesis`) & Điều phối | `Main.java`, `Document.java`, `Book.java`, `Thesis.java`, `LibraryRepository.java`, Vùng 1 (Tài liệu) trong `LibraryService` & `SQLiteRepository` |
| **TV2** | Mượn / Trả, Tính phạt & Transaction | `LoanRecord.java`, Vùng 3 (Mượn/Trả) trong `LibraryService`, `InMemoryRepository` & `SQLiteRepository` |
| **TV3** | Độc giả (`Member`) | `Person.java`, `Member.java`, Vùng 2 (Độc giả) trong `LibraryService` & `SQLiteRepository`, `MemberScreen.java` |
| **TV4** | Ngoại lệ, Kho RAM & Khung JavaFX | `LibraryException.java`, `InMemoryRepository.java` (CRUD & dữ liệu mẫu), Khung cửa sổ `DocumentScreen.java` |
| **TV5** | Kết nối SQLite, Console, Thống kê & UML | `SQLiteConnection.java`, `ConsoleUI.java`, Hàm thống kê trong `LibraryService`, `LoanScreen.java`, Biểu đồ UML |

## 4. Hướng dẫn bắt đầu & Nhiệm vụ từng tuần
1. Mở **GitHub Desktop**, chọn nhánh chính **`master`**, bấm **Fetch/Pull origin** trước khi code.
2. Mở file **`NhiemVu/Phancong.md`** để xem checklist nhiệm vụ của từng tuần.
3. Chỉ mở và sửa các file `.java` trong **`src/main/java/library/...`** (Không mở thư mục `target/`).
4. Trong mỗi hàm đều có hướng dẫn `// TODO:`. Khi viết code cho hàm nào, hãy xóa dòng `throw new UnsupportedOperationException("TODO");` của hàm đó đi.