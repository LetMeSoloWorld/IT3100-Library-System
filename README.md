# Hệ thống Quản lý Thư viện (IT3100 - OOP Project)

Ứng dụng desktop quản lý thư viện xây dựng bằng **Java 21**, **JavaFX** (pure Java UI, không FXML) và **SQLite (JDBC)** theo kiến trúc 3 lớp (UI – Service – Repository), phục vụ bài tập lớn học phần **Lập trình Hướng đối tượng (IT3100)** – Trường CNTT & TT (SOICT), Đại học Bách khoa Hà Nội.

---

## 1. Tính năng nổi bật

- **Quản lý Tài liệu (`DocumentScreen`):** Thêm, sửa, xóa, tìm kiếm thời gian thực cho 2 phân loại kế thừa từ `Document`:
  - **Sách (`Book`):** Hạn mượn 14 ngày, phạt quá hạn 3.000 VNĐ/ngày.
  - **Luận văn (`Thesis`):** Hạn mượn 7 ngày, phạt lũy tiến 10.000 VNĐ/ngày (3 ngày đầu) và 20.000 VNĐ/ngày (từ ngày thứ 4).
  - Chặn xóa tài liệu khi đang có phiếu mượn chưa trả hoặc lệch tồn kho.
- **Quản lý Độc giả & Điểm tín nhiệm (`MemberScreen`):**
  - CRUD độc giả kèm validation dữ liệu và thông báo nổi (`Toast`).
  - Tự động tính **Điểm tín nhiệm** và phân hạng (*Uy tín / Bình thường / Cảnh cáo*), tự động điều chỉnh hạn mức mượn thực tế và **khóa quyền mượn Luận văn** khi điểm dưới 80.
- **Quản lý Mượn / Trả (`LoanScreen`):**
  - Lập phiếu mượn, tiếp nhận trả sách và tính tiền phạt đa hình theo từng loại tài liệu (đảm bảo toàn vẹn giao dịch SQLite Transaction).
  - Bộ lọc nhanh trạng thái (`Tất cả`, `Đang mượn`, `Quá hạn (OVERDUE)`, `Đã trả`) và tô đỏ nổi bật các phiếu quá hạn.
  - **Tua thời gian (+15 ngày):** Giả lập kiểm thử nhanh các kịch bản quá hạn và tính phạt.
  - **Xuất báo cáo CSV:** Xuất danh sách phiếu quá hạn hỗ trợ UTF-8 BOM (mở trực tiếp trên Excel không lỗi phông tiếng Việt).
- **Tổng quan & Biểu đồ (`DashboardScreen`):** Hiển thị 5 thẻ KPI thời gian thực, `BarChart` lượt mượn theo tài liệu (kèm Tooltip chi tiết), `PieChart` cơ cấu trạng thái phiếu mượn và bảng phiếu quá hạn cần xử lý.
- **Giao diện hiện đại:** Hỗ trợ chuyển đổi **Light / Dark Mode** linh hoạt bằng `style.css` và bộ icon vector thuần JavaFX (`Icons`).

---

## 2. Kiến trúc dự án

Dự án áp dụng kiến trúc 3 lớp kết hợp Repository Pattern, cho phép hoán đổi linh hoạt giữa `SQLiteRepository` (lưu trữ bền vững) và `InMemoryRepository` (chạy kiểm thử đơn vị nhanh):

```text
src/
├── main/
│   ├── java/library/
│   │   ├── Main.java                      # Điểm khởi chạy (mặc định JavaFX + SQLite)
│   │   ├── model/                         # Lớp thực thể & kế thừa OOP
│   │   │   ├── Document.java (abstract), Book.java, Thesis.java
│   │   │   ├── Person.java (abstract), Member.java
│   │   │   └── LoanRecord.java
│   │   ├── repository/                    # Tầng truy xuất dữ liệu
│   │   │   ├── LibraryRepository.java (interface)
│   │   │   ├── SQLiteConnection.java      # Kết nối JDBC, tạo bảng & seed dữ liệu mẫu
│   │   │   ├── SQLiteRepository.java      # Triển khai SQLite (PreparedStatement & Transaction)
│   │   │   └── InMemoryRepository.java    # Triển khai trên RAM phục vụ JUnit
│   │   ├── service/                       # Tầng nghiệp vụ & ngoại lệ
│   │   │   ├── LibraryService.java
│   │   │   └── LibraryException.java
│   │   └── ui/                            # Tầng giao diện JavaFX & Console
│   │       ├── DocumentScreen.java        # Cửa sổ chính, Sidebar & quản lý tài liệu
│   │       ├── DashboardScreen.java       # KPI & biểu đồ BarChart / PieChart
│   │       ├── MemberScreen.java          # Quản lý độc giả & tín nhiệm
│   │       ├── LoanScreen.java            # Mượn/Trả, lọc, tua ngày & xuất CSV
│   │       ├── ConsoleUI.java             # Giao diện dòng lệnh dự phòng
│   │       ├── Icons.java                 # Icon vector SVGPath
│   │       └── Toast.java                 # Thông báo nổi
│   └── resources/library/ui/
│       └── style.css                      # Stylesheet Light / Dark Mode
└── test/java/library/service/
    └── LibraryServiceTest.java            # 15 ca kiểm thử tự động JUnit 5

```

---

## 3. Công nghệ sử dụng

* **Ngôn ngữ:** Java 21 (JDK 21)
* **Giao diện:** JavaFX + CSS (Pure Java UI)
* **Cơ sở dữ liệu:** SQLite (`sqlite-jdbc`)
* **Quản lý build & kiểm thử:** Apache Maven, JUnit 5

---

## 4. Hướng dẫn cài đặt và chạy

### Yêu cầu môi trường

* JDK 21 trở lên
* IntelliJ IDEA (khuyên dùng, đã tích hợp sẵn Maven) hoặc Apache Maven 3.8+ đã cấu hình biến môi trường `PATH`

### Khởi chạy ứng dụng

**Cách 1: Chạy trực tiếp trên IntelliJ IDEA (Khuyên dùng)**
1. Mở dự án bằng IntelliJ IDEA và bấm **Reload All Maven Projects** để tải các thư viện trong `pom.xml`.
2. Mở file `src/main/java/library/Main.java` và bấm nút **Run (▶)** để khởi chạy giao diện JavaFX với SQLite mặc định.
3. Để chạy kiểm thử tự động: mở bảng **Maven** bên phải → **Lifecycle** → nháy đúp **`test`** (hoặc chuột phải vào `LibraryServiceTest.java` → **Run**).

**Cách 2: Chạy bằng dòng lệnh (yêu cầu máy đã cài Maven vào `PATH`)**
```bash
# Chạy giao diện JavaFX với SQLite mặc định (tự tạo file library.sqlite kèm dữ liệu mẫu)
mvn javafx:run

# Chạy kiểm thử tự động (JUnit 5)
mvn clean test
```
Kết quả kỳ vọng: `Tests run: 15, Failures: 0, Errors: 0, Skipped: 0`.

> **Lưu ý dữ liệu mẫu:** Lần chạy đầu tiên (khi chưa có file `library.sqlite`), hệ thống tự động khởi tạo 10 tài liệu (7 Sách, 3 Luận văn), 5 độc giả đủ 3 hạng tín nhiệm (*Uy tín, Bình thường, Cảnh cáo*) và 9 phiếu mượn ở đủ 3 trạng thái. Để reset về dữ liệu gốc, đóng ứng dụng và xóa file `library.sqlite`.


---

## 5. Thành viên & Phân công công việc (Nhóm 16)

| STT | Họ và tên | MSSV | Vai trò & Nhiệm vụ chính |
| :---: | :--- | :---: | :--- |
| 1 | **Nguyễn Hoàng Hải** | 202516366 | **Nhóm trưởng** — Thiết kế kiến trúc 3 lớp (`UI – Service – Repository`), dựng khung Maven/Git; SQLite Vùng 1 (`documents`); kiểm thử đơn vị JUnit 5 (15/15 test); tích hợp hệ thống, hoàn thiện UI/CSS & chủ biên Báo cáo. |
| 2 | **Nguyễn Thái Minh** | 202516431 | Cài đặt nghiệp vụ Mượn/Trả (Vùng 3); SQLite Vùng 3 (`loans` & JDBC Transaction); soạn kịch bản demo & thuyết trình Record MS Teams. |
| 3 | **Cao Thanh Hiếu** | 202516371 | Cài đặt thực thể `Person`/`Member`; SQLite Vùng 2 (`members`); giao diện `MemberScreen` & thiết kế Slide bảo vệ. |
| 4 | **Bùi Tuấn Nghĩa** | 202516446 | **UI Lead** — Thiết kế sơ đồ UML (Use Case, Class Diagram); giao diện `DocumentScreen`, `DashboardScreen` & hệ thống định kiểu `style.css` (Light/Dark Mode). |
| 5 | **Đoàn Xuân Bảng** | 202516321 | Cài đặt `SQLiteConnection` (khởi tạo lược đồ 3 bảng & dữ liệu mẫu); giao diện `LoanScreen`; tài liệu thiết kế CSDL, kiểm thử tích hợp & thuyết trình Slide bảo vệ. |
