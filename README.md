# Hệ thống Quản lý Thư viện (IT3100 - HUST)

## 1. Mục tiêu
Xây dựng phần mềm Quản lý Thư viện áp dụng OOP (Java 21 + SQLite + JavaFX).

## 2. Hướng dẫn Clone và Chạy thử
1. Mở **GitHub Desktop** -> `File` -> `Clone repository...` -> Chọn repo này.
2. Mở **IntelliJ IDEA** -> `Open` -> Chọn thư mục `IT3100-Library-System`.
3. Đợi Maven tải thư viện ở góc dưới phải (hoặc mở `pom.xml` bấm nút Load Maven Changes).
4. Mở `src/main/java/library/Main.java` và bấm nút **Run** (tam giác xanh).

## 3. Phân công thành viên (Sẽ cập nhật sau buổi họp)
- TV1: Tài liệu (`Document`, `Book`, `Thesis`) & `LibraryRepository`
- TV2: Mượn/Trả (`LoanRecord`, Transaction SQLite)
- TV3: Độc giả (`Person`, `Member`)
- TV4: Ngoại lệ (`LibraryException`), `InMemoryRepository` & Khung JavaFX
- TV5: Kết nối CSDL (`SQLiteConnection`), `ConsoleUI` & UML