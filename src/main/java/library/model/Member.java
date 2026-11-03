// Mức: Dễ — Chương: 5, 6, 7 — Phụ thuộc: Person.java
package library.model;

public class Member extends Person {
    private String studentCode;
    private int maxBooks;

    public static final int DEFAULT_MAX_BOOKS = 5;

    public Member() {
        super();
    }

    public Member(String id, String studentCode, String fullName, String phone, String email, int maxBooks) {
        super(id, fullName, phone, email);
        this.studentCode = studentCode;
        this.maxBooks = maxBooks;
    }

    public Member(String id, String studentCode, String fullName, String phone, String email) {
        this(id, studentCode, fullName, phone, email, DEFAULT_MAX_BOOKS);
    }

    @Override
    public String getRoleDescription() {
        return "Mã thẻ: " + getId()
                + "| Họ tên: " + getFullName()
                + "| MSSV: " + studentCode
                + "| SĐT: " + getPhone()
                + "| Hạn mức mượn: " + maxBooks + " cuốn";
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