// Mức: Dễ — Chương: 5, 6, 7 — Phụ thuộc: Person.java
package library.model;

public class Member extends Person {
    private String studentCode;
    private int maxBooks;

    public static final int DEFAULT_MAX_BOOKS = 5;

    public Member() {
        // TODO: Gọi constructor mặc định của lớp cha Person.
        throw new UnsupportedOperationException("TODO");
    }

    public Member(String id, String studentCode, String fullName, String phone, String email, int maxBooks) {
        // TODO: Gọi super(id, fullName, phone, email) và gán studentCode, maxBooks.
        throw new UnsupportedOperationException("TODO");
    }

    public Member(String id, String studentCode, String fullName, String phone, String email) {
        // TODO: Chồng phương thức khởi tạo: gọi constructor 6 tham số với maxBooks = DEFAULT_MAX_BOOKS (5).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String getRoleDescription() {
        // TODO: Trả về chuỗi thông tin độc giả gồm mã thẻ, họ tên, MSSV, SĐT và hạn mức mượn.
        throw new UnsupportedOperationException("TODO");
    }

    public String getStudentCode() {
        // TODO: Trả về mã số sinh viên (studentCode).
        throw new UnsupportedOperationException("TODO");
    }

    public void setStudentCode(String studentCode) {
        // TODO: Cập nhật mã số sinh viên (studentCode).
        throw new UnsupportedOperationException("TODO");
    }

    public int getMaxBooks() {
        // TODO: Trả về hạn mức sách được mượn tối đa (maxBooks).
        throw new UnsupportedOperationException("TODO");
    }

    public void setMaxBooks(int maxBooks) {
        // TODO: Cập nhật hạn mức sách được mượn tối đa (maxBooks).
        throw new UnsupportedOperationException("TODO");
    }
}