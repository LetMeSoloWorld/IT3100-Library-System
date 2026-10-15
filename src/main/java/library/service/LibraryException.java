package library.service;

/**
 * Ngoại lệ tự định nghĩa (User-defined Exception) dùng chung cho toàn hệ thống.
 * Chương áp dụng: Chương 10.4 (Tự định nghĩa ngoại lệ).
 * Phụ trách: TV4
 */
public class LibraryException extends Exception {

    // Khởi tạo ngoại lệ với thông báo lỗi tiếng Việt
    public LibraryException(String message) {
        super(message);
    }

    // Khởi tạo ngoại lệ bọc một ngoại lệ gốc bên dưới (ví dụ bọc SQLException)
    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}