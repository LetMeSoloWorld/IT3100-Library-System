package library.model;

/**
 * Lớp Độc giả (Sinh viên mượn sách) kế thừa từ Person.
 * Chương áp dụng: Chương 5.1 (Overloading), Chương 6.3 (Kế thừa), Chương 7.1 (Overriding).
 * Phụ trách: TV3
 */
public class Member extends Person {
    private String studentCode; // Mã số sinh viên (VD: "20251001")
    private int maxBooks;       // Hạn mức mượn tối đa cùng lúc

    public static final int DEFAULT_MAX_BOOKS = 5;

    public Member() {
        super();
    }

    // Constructor đầy đủ 6 tham số
    public Member(String id, String studentCode, String fullName, String phone, String email, int maxBooks) {
        super(id, fullName, phone, email);
        this.studentCode = studentCode;
        this.maxBooks = maxBooks;
    }

    // Chồng phương thức khởi tạo (Overloading): Tự gán hạn mức mặc định là 5 cuốn
    public Member(String id, String studentCode, String fullName, String phone, String email) {
        this(id, studentCode, fullName, phone, email, DEFAULT_MAX_BOOKS);
    }

    @Override
    public String getRoleDescription() {
        return String.format("Độc giả [%s] %s - MSSV: %s | SĐT: %s | Hạn mức: %d cuốn",
                getId(), getFullName(), studentCode, getPhone(), maxBooks);
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public int getMaxBooks() {
        return maxBooks;
    }

    public void setMaxBooks(int maxBooks) {
        this.maxBooks = maxBooks;
    }
}