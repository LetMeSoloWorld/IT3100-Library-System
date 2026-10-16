// Mức: Dễ — Chương: 2, 5, 10 — Phụ thuộc: LibraryService.java, Document.java, Book.java, Thesis.java, Member.java, LoanRecord.java, LibraryException.java
package library.ui;

import library.service.LibraryException;
import library.service.LibraryService;

import java.util.Scanner;

public class ConsoleUI {
    private LibraryService service;
    private Scanner scanner;

    public ConsoleUI(LibraryService service) {
        // TODO: Gán đối tượng LibraryService và khởi tạo Scanner(System.in) để đọc dữ liệu từ bàn phím.
        throw new UnsupportedOperationException("TODO");
    }

    public void start() {
        // TODO: Vòng lặp hiển thị menu, đọc lựa chọn của người dùng, gọi các hàm xử lý tương ứng
        // và đặt trong khối try-catch (LibraryException) để in thông báo lỗi rõ ràng.
        throw new UnsupportedOperationException("TODO");
    }

    private void printMenu() {
        // TODO: In danh sách các chức năng của chương trình ra màn hình Console.
        throw new UnsupportedOperationException("TODO");
    }

    private void showAllDocuments() throws LibraryException {
        // TODO: Gọi service.getAllDocuments() và in thông tin tóm tắt của từng tài liệu.
        throw new UnsupportedOperationException("TODO");
    }

    private void addBookFlow() throws LibraryException {
        // TODO: Nhập thông tin sách từ bàn phím, tạo đối tượng Book và gọi service.addDocument().
        throw new UnsupportedOperationException("TODO");
    }

    private void addThesisFlow() throws LibraryException {
        // TODO: Nhập thông tin luận văn từ bàn phím, tạo đối tượng Thesis và gọi service.addDocument().
        throw new UnsupportedOperationException("TODO");
    }

    private void searchDocumentsFlow() throws LibraryException {
        // TODO: Nhập từ khóa tìm kiếm, gọi service.searchDocuments() và in kết quả.
        throw new UnsupportedOperationException("TODO");
    }

    private void deleteDocumentFlow() throws LibraryException {
        // TODO: Nhập mã tài liệu cần xóa và gọi service.deleteDocument().
        throw new UnsupportedOperationException("TODO");
    }

    private void showAllMembers() throws LibraryException {
        // TODO: Gọi service.getAllMembers() và in danh sách độc giả.
        throw new UnsupportedOperationException("TODO");
    }

    private void addMemberFlow() throws LibraryException {
        // TODO: Nhập thông tin độc giả từ bàn phím, tạo đối tượng Member và gọi service.addMember().
        throw new UnsupportedOperationException("TODO");
    }

    private void borrowDocumentFlow() throws LibraryException {
        // TODO: Nhập mã độc giả và mã tài liệu, gọi service.borrowDocument() và in hạn phải trả.
        throw new UnsupportedOperationException("TODO");
    }

    private void returnDocumentFlow() throws LibraryException {
        // TODO: Nhập mã phiếu mượn, gọi service.returnDocument() và in số tiền phạt quá hạn (nếu có).
        throw new UnsupportedOperationException("TODO");
    }

    private void showLoansAndAnalytics() throws LibraryException {
        // TODO: In danh sách phiếu mượn, danh sách phiếu quá hạn, tổng tiền phạt và thống kê lượt mượn.
        throw new UnsupportedOperationException("TODO");
    }
}