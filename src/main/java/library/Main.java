// Mức: Dễ — Chương: 1, 4, 8 — Phụ thuộc: LibraryRepository.java, InMemoryRepository.java, SQLiteRepository.java, SQLiteConnection.java, LibraryService.java, ConsoleUI.java, DocumentScreen.java
package library;

import library.repository.InMemoryRepository;
import library.repository.LibraryRepository;
import library.repository.SQLiteConnection;
import library.repository.SQLiteRepository;
import library.service.LibraryService;
import library.ui.ConsoleUI;
import library.ui.DocumentScreen;
/** Điểm khởi chạy chính của ứng dụng.
 * - Mặc định: Sử dụng SQLiteRepository.
 * - Nếu truyền tham số "--in-memory": Sử dụng InMemoryRepository (trên RAM).
 * Chương áp dụng: Chương 1, 4 (Khởi tạo đối tượng), Chương 8 (Upcasting với LibraryRepository).
 * Phụ trách: TV1 (Nhóm trưởng)
 */
public class Main {
    public static void main(String[] args) {
        // TODO: Kiểm tra tham số dòng lệnh args để chọn Repository (SQLiteRepository hoặc InMemoryRepository),
        // khởi tạo LibraryService và khởi chạy giao diện chính thức (JavaFX DocumentScreen hoặc ConsoleUI).
        boolean useInMemory = false;
        boolean useGui = true;
        for (String arg : args) {
            if ("--in-memory".equalsIgnoreCase(arg)) {
                useInMemory = true;
            } else if ("--sqlite".equalsIgnoreCase(arg)) {
                useInMemory = false;
            } else if ("--console".equalsIgnoreCase(arg)) {
                useGui = false;
            } else if ("--gui".equalsIgnoreCase(arg)) {
                useGui = true;
            }
        }

        // Upcasting (Chương 8.1): Biến giao diện LibraryRepository trỏ tới cài đặt thực tế
        LibraryRepository repository;
        if (useInMemory) {
            System.out.println("[CẤU HÌNH]: Đang chạy với InMemoryRepository (Dữ liệu trên RAM).");
            repository = new InMemoryRepository();
        } else {
            System.out.println("[CẤU HÌNH]: Đang chạy với SQLiteRepository (File library.sqlite).");
            repository = new SQLiteRepository();
        }

        LibraryService service = new LibraryService(repository);

        // Chạy giao diện JavaFX (truyền --console nếu muốn chạy ConsoleUI)
        if (useGui) {
            DocumentScreen.setSharedService(service);
            DocumentScreen.main(args);
        } else {
            ConsoleUI consoleUI = new ConsoleUI(service);
            consoleUI.start();
        }


        // Đóng kết nối SQLite an toàn khi người dùng chọn Thoát (0)
        if (!useInMemory) {
            SQLiteConnection.closeConnection();
        }
    }
}