package library.model;

/**
 * Lớp cha trừu tượng đại diện cho Cá nhân trong hệ thống.
 * Chương áp dụng: Chương 3 (Đóng gói), Chương 4 (Constructor), Chương 7.2 (Abstract Class).
 * Phụ trách: TV3
 */
public abstract class Person {
    private String id;        // Mã định danh (VD: "M01")
    private String fullName;  // Họ và tên
    private String phone;     // Số điện thoại
    private String email;     // Email liên hệ

    public Person() {
    }

    public Person(String id, String fullName, String phone, String email) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    // Phương thức trừu tượng mô tả vai trò của cá nhân
    public abstract String getRoleDescription();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return getRoleDescription();
    }
}