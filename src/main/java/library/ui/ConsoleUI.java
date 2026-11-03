// Mức: Dễ — Chương: 2, 5, 10 — Phụ thuộc: LibraryService.java, Document.java, Book.java, Thesis.java, Member.java, LoanRecord.java, LibraryException.java
package library.ui;

import library.service.LibraryException;
import library.service.LibraryService;

import library.model.Document;
import library.model.Book;
import library.model.Thesis;
import library.model.Member;
import library.model.LoanRecord;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {
    private final LibraryService service;
    private final Scanner scanner;

    public ConsoleUI(LibraryService service) {
        // TODO: Gán đối tượng LibraryService và khởi tạo Scanner(System.in) để đọc dữ liệu từ bàn phím.
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        // TODO: Vòng lặp hiển thị menu, đọc lựa chọn của người dùng, gọi các hàm xử lý tương ứng
        // và đặt trong khối try-catch (LibraryException) để in thông báo lỗi rõ ràng.
        int choice = -1;
        do {
            printMenu();
            System.out.print("Nhập lựa chọn của bạn: ");
            try {
                // Đọc chuỗi rồi parse sang int để tránh trôi dòng (newline bug của Scanner)
                String input = scanner.nextLine();
                choice = Integer.parseInt(input.trim());

                switch (choice) {
                    case 1:
                        showAllDocuments();
                        break;
                    case 2:
                        addBookFlow();
                        break;
                    case 3:
                        addThesisFlow();
                        break;
                    case 4:
                        searchDocumentsFlow();
                        break;
                    case 5:
                        deleteDocumentFlow();
                        break;
                    case 6:
                        showAllMembers();
                        break;
                    case 7:
                        addMemberFlow();
                        break;
                    case 8:
                        borrowDocumentFlow();
                        break;
                    case 9:
                        returnDocumentFlow();
                        break;
                    case 10:
                        showLoansAndAnalytics();
                        break;
                    case 0:
                        System.out.println("Cảm ơn bạn đã sử dụng hệ thống quản lý thư viện. Tạm biệt!");
                        break;
                    default:
                        System.out.println("Lựa chọn không hợp lệ! Vui lòng chọn từ 0 đến 10.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Vui lòng nhập một số nguyên hợp lệ!");
            } catch (LibraryException e) {
                // Bắt các ngoại lệ nghiệp vụ do Service/Repository quăng ra và in thông báo rõ ràng
                System.out.println("Lỗi nghiệp vụ: " + e.getMessage());
            } catch (Exception e) {
                // Bắt các lỗi không lường trước khác
                System.out.println("Đã xảy ra lỗi hệ thống: " + e.getMessage());
            }
            System.out.println(); // Dòng trống cho dễ nhìn giữa các lần lặp
        } while (choice != 0);
    }

    private void printMenu() {
        // TODO: In danh sách các chức năng của chương trình ra màn hình Console.
        System.out.println("===== HỆ THỐNG QUẢN LÝ THƯ VIỆN =====");
        System.out.println("1. Hiển thị tất cả tài liệu");
        System.out.println("2. Thêm sách mới");
        System.out.println("3. Thêm luận văn mới");
        System.out.println("4. Tìm kiếm tài liệu");
        System.out.println("5. Xóa tài liệu");
        System.out.println("6. Hiển thị danh sách độc giả");
        System.out.println("7. Thêm độc giả mới");
        System.out.println("8. Mượn tài liệu");
        System.out.println("9. Trả tài liệu");
        System.out.println("10. Xem danh sách mượn, quá hạn, tiền phạt & thống kê");
        System.out.println("0. Thoát chương trình");
        System.out.println("=====================================");
    }

    private void showAllDocuments() throws LibraryException {
        // TODO: Gọi service.getAllDocuments() và in thông tin tóm tắt của từng tài liệu.
        List<Document> docs = service.getAllDocuments();
        if (docs.isEmpty()) {
            System.out.println("Thư viện hiện chưa có tài liệu nào.");
            return;
        }
        System.out.println("--- DANH SÁCH TÀI LIỆU ---");
        for (Document doc : docs) {
            System.out.println(doc.getSummaryInfo()); // Giả sử lớp Document có hàm toString() mô tả tóm tắt
        }
    }

    private void addBookFlow() throws LibraryException {
        // TODO: Nhập thông tin sách từ bàn phím, tạo đối tượng Book và gọi service.addDocument().
        System.out.println("--- THÊM SÁCH MỚI ---");
        System.out.print("Nhập ID tài liệu: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nhập tiêu đề: ");
        String title = scanner.nextLine().trim();
        System.out.print("Nhập tác giả: ");
        String author = scanner.nextLine().trim();
        System.out.print("Nhập tổng số lượng: ");
        int totalQty = Integer.parseInt(scanner.nextLine().trim());

        // Các thông tin riêng của Book (ví dụ extra_1 là ISBN, extra_2 là Publisher/Genre tùy thiết kế nhóm bạn)
        System.out.print("Nhập ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Nhập thể loại: ");
        String category = scanner.nextLine().trim();

        // Khởi tạo đối tượng Book (kế thừa từ Document)
        Book book = new Book(id, title, author, isbn, category,totalQty);
        service.addDocument(book);
        System.out.println("Thêm sách thành công!");
    }

    private void addThesisFlow() throws LibraryException {
        // TODO: Nhập thông tin luận văn từ bàn phím, tạo đối tượng Thesis và gọi service.addDocument().
        System.out.println("--- THÊM LUẬN VĂN MỚI ---");
        System.out.print("Nhập ID tài liệu: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nhập tiêu đề: ");
        String title = scanner.nextLine().trim();
        System.out.print("Nhập tác giả: ");
        String author = scanner.nextLine().trim();
        System.out.print("Nhập tổng số lượng: ");
        int totalQty = Integer.parseInt(scanner.nextLine().trim());

        // Thông tin riêng của Thesis (ví dụ extra_1 là University, extra_2 là Degree/Year)
        System.out.print("Nhập tên người hướng dẫn: ");
        String advisor = scanner.nextLine().trim();
        System.out.print("Nhập năm bảo vệ: ");
        int defenseYear = Integer.parseInt(scanner.nextLine().trim());

        Thesis thesis = new Thesis(id, title, author, advisor, defenseYear, totalQty);
        service.addDocument(thesis);
        System.out.println("Thêm luận văn thành công!");
    }

    private void searchDocumentsFlow() throws LibraryException {
        // TODO: Nhập từ khóa tìm kiếm, gọi service.searchDocuments() và in kết quả.
        System.out.print("Nhập từ khóa tìm kiếm (tiêu đề/tác giả): ");
        String keyword = scanner.nextLine().trim();
        List<Document> results = service.searchDocuments(keyword);
        if (results.isEmpty()) {
            System.out.println("Không tìm thấy tài liệu phù hợp với từ khóa: " + keyword);
            return;
        }
        System.out.println("--- KẾT QUẢ TÌM KIẾM ---");
        for (Document doc : results) {
            System.out.println(doc.getSummaryInfo());
        }
    }

    private void deleteDocumentFlow() throws LibraryException {
        // TODO: Nhập mã tài liệu cần xóa và gọi service.deleteDocument().
        System.out.print("Nhập mã tài liệu cần xóa: ");
        String id = scanner.nextLine().trim();
        service.deleteDocument(id);
        System.out.println("Xóa tài liệu thành công!");
    }

    private void showAllMembers() throws LibraryException {
        // TODO: Gọi service.getAllMembers() và in danh sách độc giả.
        List<Member> members = service.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("Thư viện chưa có độc giả nào.");
            return;
        }
        System.out.println("--- DANH SÁCH ĐỘC GIẢ ---");
        for (Member m : members) {
            System.out.println(m.toString());
        }
    }

    private void addMemberFlow() throws LibraryException {
        // TODO: Nhập thông tin độc giả từ bàn phím, tạo đối tượng Member và gọi service.addMember().
        System.out.println("--- THÊM ĐỘC GIẢ MỚI ---");
        System.out.print("Nhập ID độc giả: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nhập mã sinh viên: ");
        String studentCode = scanner.nextLine().trim();
        System.out.print("Nhập họ và tên: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Nhập số điện thoại: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Nhập email: ");
        String email = scanner.nextLine().trim();

        Member member = new Member(id, studentCode, fullName, phone, email);
        service.addMember(member);
        System.out.println("Thêm độc giả thành công!");
    }

    private void borrowDocumentFlow() throws LibraryException {
        // TODO: Nhập mã độc giả và mã tài liệu, gọi service.borrowDocument() và in hạn phải trả.
        System.out.println("--- MƯỢN TÀI LIỆU ---");
        System.out.print("Nhập mã độc giả (member_id): ");
        String memberId = scanner.nextLine().trim();
        System.out.print("Nhập mã tài liệu (document_id): ");
        String documentId = scanner.nextLine().trim();

        // Gọi hàm mượn sách từ service (giả sử trả về ngày/hạn trả hoặc thông tin phiếu mượn)
        LoanRecord loan = service.borrowDocument(memberId, documentId);
        System.out.println("Mượn tài liệu thành công!");
        if (loan != null && loan.getDueDate() != null) {
            System.out.println("Hạn phải trả: " + loan.getDueDate());
        }
    }

    private void returnDocumentFlow() throws LibraryException {
        // TODO: Nhập mã phiếu mượn, gọi service.returnDocument() và in số tiền phạt quá hạn (nếu có).
        System.out.println("--- TRẢ TÀI LIỆU ---");
        System.out.print("Nhập mã phiếu mượn (loan_id): ");
        int loanId = Integer.parseInt(scanner.nextLine().trim());

        // Gọi service trả sách và nhận về số tiền phạt (double hoặc long tùy thiết kế của nhóm)
        double fine = service.returnDocument(loanId);
        System.out.println("Trả tài liệu thành công!");
        if (fine > 0) {
            System.out.println("Có phát sinh tiền phạt quá hạn: " + fine + " VNĐ");
        } else {
            System.out.println("Không có tiền phạt.");
        }
    }

    private void showLoansAndAnalytics() throws LibraryException {
        // TODO: In danh sách phiếu mượn, danh sách phiếu quá hạn, tổng tiền phạt và thống kê lượt mượn.
        System.out.println("\n--- DANH SÁCH TOÀN BỘ PHIẾU MƯỢN ---");
        for (LoanRecord l : service.getAllLoans()) {
            System.out.println(l);
        }

        System.out.println("\n--- THỐNG KÊ QUÁ HẠN & TIỀN PHẠT ĐA HÌNH ---");
        List<LoanRecord> overdue = service.getOverdueLoans();
        System.out.println("Số phiếu quá hạn: " + overdue.size());
        System.out.printf("Tổng tiền phạt toàn thư viện: %,.0f VNĐ%n", service.calculateTotalFines());

        System.out.println("\n--- THỐNG KÊ SỐ LƯỢT MƯỢN THEO TÀI LIỆU ---");
        Map<String, Integer> stats = service.getBorrowCountByDocument();
        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            System.out.println("  + " + entry.getKey() + ": " + entry.getValue() + " lượt mượn");
        }
    }
}