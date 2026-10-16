// Mức: Dễ — Chương: 3, 4, 7 — Phụ thuộc: Không có
package library.model;

public abstract class Person {
    private String id;
    private String fullName;
    private String phone;
    private String email;

    public Person() {
        // TODO: Khởi tạo mặc định cho đối tượng Person.
        throw new UnsupportedOperationException("TODO");
    }

    public Person(String id, String fullName, String phone, String email) {
        // TODO: Gán id, fullName, phone, email vào các thuộc tính tương ứng.
        throw new UnsupportedOperationException("TODO");
    }

    // TODO: Trả về chuỗi mô tả vai trò và thông tin chi tiết của cá nhân.
    public abstract String getRoleDescription();

    public String getId() {
        // TODO: Trả về mã định danh (id).
        throw new UnsupportedOperationException("TODO");
    }

    public void setId(String id) {
        // TODO: Cập nhật mã định danh (id).
        throw new UnsupportedOperationException("TODO");
    }

    public String getFullName() {
        // TODO: Trả về họ và tên (fullName).
        throw new UnsupportedOperationException("TODO");
    }

    public void setFullName(String fullName) {
        // TODO: Cập nhật họ và tên (fullName).
        throw new UnsupportedOperationException("TODO");
    }

    public String getPhone() {
        // TODO: Trả về số điện thoại (phone).
        throw new UnsupportedOperationException("TODO");
    }

    public void setPhone(String phone) {
        // TODO: Cập nhật số điện thoại (phone).
        throw new UnsupportedOperationException("TODO");
    }

    public String getEmail() {
        // TODO: Trả về địa chỉ email.
        throw new UnsupportedOperationException("TODO");
    }

    public void setEmail(String email) {
        // TODO: Cập nhật địa chỉ email.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String toString() {
        // TODO: Gọi và trả về kết quả của getRoleDescription().
        throw new UnsupportedOperationException("TODO");
    }
}