# LỘ TRÌNH HỌC & CODE SQL DÀNH CHO TV1 (TÀI LIỆU) & TV3 (ĐỘC GIẢ)
**File phụ trách:** `src/main/java/library/repository/SQLiteRepository.java`
- **TV1:** Phụ trách **VÙNG 1 (Bảng `documents`)** — gồm 7 hàm.
- **TV3:** Phụ trách **VÙNG 2 (Bảng `members`)** — gồm 7 hàm.

---

## BƯỚC 1: Hiểu "1 Khuôn mẫu Code Java duy nhất" (`PreparedStatement`)
Khác với TV5 chỉ tạo bảng cố định, TV1 và TV3 phải truyền biến của người dùng nhập (như `id`, `title`, `fullName`) vào câu lệnh SQL. Để an toàn và không bị lỗi dấu nháy, chúng ta đặt dấu chấm hỏi **`?`** vào câu lệnh SQL và dùng **`PreparedStatement`** để điền giá trị vào dấu `?` đó:

### Khuôn mẫu A: Dùng cho các hàm THÊM (`save`), SỬA (`update`), XÓA (`delete`)
```java
String sql = "DELETE FROM members WHERE id = ?;"; // Dấu ? thứ 1
Connection conn = SQLiteConnection.getConnection();
// CHÚ Ý: Chỉ đặt PreparedStatement trong ngoặc tròn của try(...), KHÔNG đặt Connection vào đó!
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, id); // Điền biến id vào dấu ? thứ 1
    pstmt.executeUpdate();  // Thực thi lệnh thay đổi dữ liệu
} catch (SQLException e) {
    throw new LibraryException("Lỗi CSDL: " + e.getMessage(), e);
}
```

### Khuôn mẫu B: Dùng cho các hàm LẤY DỮ LIỆU (`findAll`, `findById`, `search`)

Java

```java
List<Member> list = new ArrayList<>();
String sql = "SELECT id, student_code, full_name, phone, email, max_books FROM members WHERE id = ?;";
Connection conn = SQLiteConnection.getConnection();
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, id); // (Nếu là hàm findAll không có dấu ? thì bỏ dòng này)
    try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) { // Duyệt qua từng dòng kết quả trả về
            Member m = mapRowToMember(rs); // Chuyển 1 dòng của bảng thành 1 Object Java
            list.add(m);
        }
    }
} catch (SQLException e) {
    throw new LibraryException("Lỗi CSDL: " + e.getMessage(), e);
}
return list;
```

## BƯỚC 2: Nhiệm vụ cụ thể của TV3 (Vùng 2 - Bảng `members` - Làm ở Tuần 9)

Trong `SQLiteRepository.java`, TV3 tìm đến **`// === VÙNG 2: BẢNG MEMBERS (TV3) ===`** và điền 7 hàm:



1. `mapRowToMember(ResultSet rs)`: Đọc 6 cột bằng `rs.getString("id")`, `rs.getString("student_code")`, ..., `rs.getInt("max_books")` rồi `return new Member(...)`.



2. `findAllMembers()`: Dùng Khuôn mẫu B với câu lệnh `SELECT * FROM members;`.



3. `findMemberById(String id)`: Dùng Khuôn mẫu B với `SELECT * FROM members WHERE id = ?;`.



4. `searchMembers(String keyword)`: Dùng Khuôn mẫu B với `WHERE full_name LIKE ? OR student_code LIKE ?;`. Truyền `"%" + keyword + "%"` vào cả 2 dấu `?`.



5. `saveMember(Member member)`: Dùng Khuôn mẫu A với `INSERT INTO members VALUES (?, ?, ?, ?, ?, ?);` (dùng `pstmt.setString` từ 1 đến 5, và `pstmt.setInt(6, member.getMaxBooks())`).



6. `updateMember(Member member)`: Dùng Khuôn mẫu A với `UPDATE members SET student_code=?, full_name=?, phone=?, email=?, max_books=? WHERE id=?;`.



7. `deleteMember(String id)`: Dùng Khuôn mẫu A với `DELETE FROM members WHERE id = ?;`.




## BƯỚC 3: Nhiệm vụ cụ thể của TV1 (Vùng 1 - Bảng `documents` - Làm ở Tuần 9)

Làm tương tự hệt như 7 hàm của TV3 nhưng trên bảng `documents`. Lưu ý 2 điểm ăn điểm OOP Đa hình (Chương 8):



1. Trong hàm `mapRowToDocument(ResultSet rs)`:


    - Kiểm tra cột `String type = rs.getString("doc_type");`
        
          
        
    - Nếu `"THESIS".equalsIgnoreCase(type)` -> khởi tạo `return new Thesis(...)` (lấy `extra_1` làm `advisor`, ép kiểu `extra_2` sang `int` làm `defenseYear`).
        
          
        
    - Ngược lại -> khởi tạo `return new Book(...)` (lấy `extra_1` làm `isbn`, `extra_2` làm `category`).



2. Trong hàm `saveDocument` và `updateDocument`:


    - Kiểm tra `if (doc instanceof Thesis)` để lấy `advisor` và `defenseYear` gán vào cột `extra_1`, `extra_2`; nếu `doc instanceof Book` thì lấy `isbn` và `category`.
        
          
        
