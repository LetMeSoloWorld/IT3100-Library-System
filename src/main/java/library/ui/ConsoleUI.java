package library.ui;

import library.model.Book;
import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.model.Thesis;
import library.service.LibraryException;
import library.service.LibraryService;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Giao diện dòng lệnh (Console UI) phục vụ Demo cuối Tuần 7 và chế độ dự phòng.
 * Chương áp dụng: Chương 2 (Vòng lặp, rẽ nhánh), Chương 5 (Scanner), Chương 10 (try-catch).
 * Phụ trách: TV5
 */
public class ConsoleUI {
    private final LibraryService service;
    private final Scanner scanner;

    public ConsoleUI(LibraryService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("==========================================================");
        System.out.println("   HỆ THỐNG QUẢN LÝ THƯ VIỆN HUST (CHẾ ĐỘ CONSOLE)       ");
        System.out.println("==========================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> showAllDocuments();
                    case "2" -> addBookFlow();
                    case "3" -> addThesisFlow();
                    case "4" -> searchDocumentsFlow();
                    case "5" -> deleteDocumentFlow();
                    case "6" -> showAllMembers();
                    case "7" -> addMemberFlow();
                    case "8" -> borrowDocumentFlow();
                    case "9" -> returnDocumentFlow();
                    case "10" -> showLoansAndAnalytics();
                    case "0" -> {
                        running = false;
                        System.out.println("Đã thoát chương trình.");
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ, vui lòng nhập từ 0 đến 10.");
                }
            } catch (LibraryException e) {
                System.out.println("\n[LỖI NGHIỆP VỤ]: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[LỖI DỮ LIỆU NHẬP]: Vui lòng kiểm tra lại định dạng số! (" + e.getMessage() + ")");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n----------------------- MENU CHÍNH -----------------------");
        System.out.println("1. Xem danh sách Tài liệu (Book & Thesis)");
        System.out.println("2. Thêm Sách mới (Book - Hạn 14 ngày, phạt 3k/ngày)");
        System.out.println("3. Thêm Luận văn mới (Thesis - Hạn 7 ngày, phạt lũy tiến)");
        System.out.println("4. Tìm kiếm Tài liệu theo tên/tác giả");
        System.out.println("5. Xóa Tài liệu (Có kiểm tra chặn xóa khi đang mượn)");
        System.out.println("6. Xem danh sách Độc giả");
        System.out.println("7. Thêm Độc giả mới");
        System.out.println("8. Mượn Tài liệu (Tự động tính hạn trả theo loại tài liệu)");
        System.out.println("9. Trả Tài liệu (Tự động tính tiền phạt quá hạn)");
        System.out.println("10. Xem Phiếu mượn & Thống kê Quá hạn / Xếp hạng (Collection)");
        System.out.println("0. Thoát");
        System.out.print("Chọn chức năng (0-10): ");
    }

    private void showAllDocuments() throws LibraryException {
        System.out.println("\n--- DANH SÁCH TÀI LIỆU TRONG KHO ---");
        List<Document> docs = service.getAllDocuments();
        for (Document d : docs) {
            System.out.println(d.getSummaryInfo());
        }
    }

    private void addBookFlow() throws LibraryException {
        System.out.print("Nhập mã sách (VD: B04): ");
        String id = scanner.nextLine().trim();
        System.out.print("Nhập tên sách: ");
        String title = scanner.nextLine().trim();
        System.out.print("Nhập tác giả: ");
        String author = scanner.nextLine().trim();
        System.out.print("Nhập ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Nhập thể loại: ");
        String category = scanner.nextLine().trim();
        System.out.print("Nhập số lượng: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());

        service.addDocument(new Book(id, title, author, isbn, category, qty));
        System.out.println("-> Đã thêm Sách thành công!");
    }

    private void addThesisFlow() throws LibraryException {
        System.out.print("Nhập mã luận văn (VD: T02): ");
        String id = scanner.nextLine().trim();
        System.out.print("Nhập đề tài luận văn: ");
        String title = scanner.nextLine().trim();
        System.out.print("Nhập sinh viên thực hiện: ");
        String author = scanner.nextLine().trim();
        System.out.print("Nhập giảng viên hướng dẫn: ");
        String advisor = scanner.nextLine().trim();
        System.out.print("Nhập năm bảo vệ: ");
        int year = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Nhập số lượng: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());

        service.addDocument(new Thesis(id, title, author, advisor, year, qty));
        System.out.println("-> Đã thêm Luận văn thành công!");
    }

    private void searchDocumentsFlow() throws LibraryException {
        System.out.print("Nhập từ khóa tên sách hoặc tác giả: ");
        String kw = scanner.nextLine().trim();
        List<Document> results = service.searchDocuments(kw);
        System.out.println("Tìm thấy " + results.size() + " kết quả:");
        for (Document d : results) {
            System.out.println(d.getSummaryInfo());
        }
    }

    private void deleteDocumentFlow() throws LibraryException {
        System.out.print("Nhập mã tài liệu cần xóa (Thử nhập B01 để test chặn xóa): ");
        String id = scanner.nextLine().trim();
        service.deleteDocument(id);
        System.out.println("-> Đã xóa tài liệu '" + id + "' thành công!");
    }

    private void showAllMembers() throws LibraryException {
        System.out.println("\n--- DANH SÁCH ĐỘC GIẢ ---");
        for (Member m : service.getAllMembers()) {
            System.out.println(m);
        }
    }

    private void addMemberFlow() throws LibraryException {
        System.out.print("Nhập mã thẻ (VD: M04): ");
        String id = scanner.nextLine().trim();
        System.out.print("Nhập MSSV: ");
        String code = scanner.nextLine().trim();
        System.out.print("Nhập họ tên: ");
        String name = scanner.nextLine().trim();
        System.out.print("Nhập SĐT: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Nhập Email: ");
        String email = scanner.nextLine().trim();

        service.addMember(new Member(id, code, name, phone, email));
        System.out.println("-> Đã thêm Độc giả thành công!");
    }

    private void borrowDocumentFlow() throws LibraryException {
        System.out.print("Nhập mã độc giả (VD: M03): ");
        String memberId = scanner.nextLine().trim();
        System.out.print("Nhập mã tài liệu muốn mượn (VD: B02): ");
        String docId = scanner.nextLine().trim();

        LoanRecord loan = service.borrowDocument(memberId, docId);
        System.out.println("-> Mượn thành công! Hạn phải trả: " + loan.getDueDate());
    }

    private void returnDocumentFlow() throws LibraryException {
        System.out.print("Nhập mã phiếu mượn cần trả (VD: 1 hoặc 2): ");
        int loanId = Integer.parseInt(scanner.nextLine().trim());

        double fine = service.returnDocument(loanId);
        System.out.printf("-> Đã trả tài liệu thành công! Tiền phạt quá hạn: %,.0f VNĐ%n", fine);
    }

    private void showLoansAndAnalytics() throws LibraryException {
        System.out.println("\n--- DANH SÁCH TOÀN BỘ PHIẾU MƯỢN ---");
        for (LoanRecord l : service.getAllLoans()) {
            System.out.println(l);
        }

        System.out.println("\n--- THỐNG KÊ QUÁ HẠN & TIỀN PHẠT ĐA HÌNH ---");
        List<LoanRecord> overdue = service.getOverdueLoans();
        System.out.println("Số phiếu quá hạn: " + overdue.size());
        System.out.printf("Tổng tiền phạt toàn thư viện: %,.0f VNĐ%n", service.calculateTotalFines());

        System.out.println("\n--- THỐNG KÊ SỐ LƯỢT MƯỢN THEO TÀI LIỆU (HashMap) ---");
        Map<String, Integer> stats = service.getBorrowCountByDocument();
        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            System.out.println("  + " + entry.getKey() + ": " + entry.getValue() + " lượt mượn");
        }
    }
}