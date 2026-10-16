// Mức: Vừa — Chương: 6, 8, 9, 10 — Phụ thuộc: LibraryRepository.java, Document.java, Member.java, LoanRecord.java, LibraryException.java
package library.service;

import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.repository.LibraryRepository;

import java.util.List;
import java.util.Map;

public class LibraryService {
    private LibraryRepository repo;

    public LibraryService(LibraryRepository repo) {
        // TODO: Gán đối tượng LibraryRepository được truyền vào cho thuộc tính repo.
        throw new UnsupportedOperationException("TODO");
    }

    // ==================== VÙNG 1: NGHIỆP VỤ TÀI LIỆU (TV1) ====================

    public List<Document> getAllDocuments() throws LibraryException {
        // TODO: Gọi và trả về danh sách toàn bộ tài liệu từ repo.findAllDocuments().
        throw new UnsupportedOperationException("TODO");
    }

    public List<Document> searchDocuments(String keyword) throws LibraryException {
        // TODO: Nếu keyword rỗng hoặc null thì trả về toàn bộ tài liệu; ngược lại gọi repo.searchDocuments(keyword).
        throw new UnsupportedOperationException("TODO");
    }

    public void addDocument(Document doc) throws LibraryException {
        // TODO: Kiểm tra mã và tên tài liệu không rỗng, totalQty > 0, và mã chưa tồn tại trong repo.
        // Nếu vi phạm thì ném LibraryException; nếu hợp lệ thì gọi repo.saveDocument(doc).
        throw new UnsupportedOperationException("TODO");
    }

    public void updateDocument(Document doc) throws LibraryException {
        // TODO: Kiểm tra tài liệu có tồn tại trong repo và 0 <= availableQty <= totalQty.
        // Nếu hợp lệ thì gọi repo.updateDocument(doc), ngược lại ném LibraryException.
        throw new UnsupportedOperationException("TODO");
    }

    public void deleteDocument(String docId) throws LibraryException {
        // TODO: Kiểm tra tài liệu tồn tại, sau đó duyệt repo.findAllLoans() để kiểm tra nếu tài liệu này
        // đang có phiếu ở trạng thái "BORROWED" thì ném LibraryException chặn xóa; nếu an toàn mới gọi repo.deleteDocument(docId).
        throw new UnsupportedOperationException("TODO");
    }

    // ==================== VÙNG 2: NGHIỆP VỤ ĐỘC GIẢ (TV3) ====================

    public List<Member> getAllMembers() throws LibraryException {
        // TODO: Gọi và trả về danh sách toàn bộ độc giả từ repo.findAllMembers().
        throw new UnsupportedOperationException("TODO");
    }

    public List<Member> searchMembers(String keyword) throws LibraryException {
        // TODO: Nếu keyword rỗng hoặc null thì trả về toàn bộ độc giả; ngược lại gọi repo.searchMembers(keyword).
        throw new UnsupportedOperationException("TODO");
    }

    public void addMember(Member member) throws LibraryException {
        // TODO: Kiểm tra mã độc giả và họ tên không rỗng, mã chưa tồn tại trong repo.
        // Nếu vi phạm ném LibraryException; nếu hợp lệ gọi repo.saveMember(member).
        throw new UnsupportedOperationException("TODO");
    }

    public void updateMember(Member member) throws LibraryException {
        // TODO: Kiểm tra độc giả có tồn tại trong repo không; nếu có thì gọi repo.updateMember(member).
        throw new UnsupportedOperationException("TODO");
    }

    public void deleteMember(String memberId) throws LibraryException {
        // TODO: Kiểm tra độc giả tồn tại, sau đó duyệt repo.findAllLoans() để chặn xóa (ném LibraryException)
        // nếu độc giả này đang có phiếu mượn ở trạng thái "BORROWED"; nếu không có mới gọi repo.deleteMember(memberId).
        throw new UnsupportedOperationException("TODO");
    }

    // ==================== VÙNG 3: MƯỢN / TRẢ & THỐNG KÊ (TV2 & TV5) ====================

    public List<LoanRecord> getAllLoans() throws LibraryException {
        // TODO: Gọi và trả về danh sách toàn bộ phiếu mượn từ repo.findAllLoans().
        throw new UnsupportedOperationException("TODO");
    }

    public LoanRecord borrowDocument(String memberId, String documentId) throws LibraryException {
        // TODO: Kiểm tra độc giả và tài liệu tồn tại, availableQty > 0, độc giả chưa vượt hạn mức maxBooks
        // và không giữ phiếu nào đang quá hạn. Tính dueDate = today.plusDays(doc.getMaxBorrowDays())
        // rồi gọi repo.saveLoanAndDecreaseStock(newLoan, doc.getAvailableQty() - 1).
        throw new UnsupportedOperationException("TODO");
    }

    public double returnDocument(int loanId) throws LibraryException {
        // TODO: Kiểm tra phiếu mượn tồn tại và đang ở trạng thái "BORROWED".
        // Gọi repo.markReturnedAndIncreaseStock(...) với ngày hiện tại và số lượng tồn kho + 1,
        // sau đó trả về số tiền phạt quá hạn loan.getFineAmount().
        throw new UnsupportedOperationException("TODO");
    }

    public List<LoanRecord> getOverdueLoans() throws LibraryException {
        // TODO: Duyệt danh sách repo.findAllLoans(), lọc và trả về ArrayList chứa các phiếu có isOverdue() == true.
        throw new UnsupportedOperationException("TODO");
    }

    public double calculateTotalFines() throws LibraryException {
        // TODO: Duyệt danh sách repo.findAllLoans(), cộng dồn và trả về tổng getFineAmount() của toàn bộ phiếu.
        throw new UnsupportedOperationException("TODO");
    }

    public Map<String, Integer> getBorrowCountByDocument() throws LibraryException {
        // TODO: Sử dụng HashMap để đếm và trả về số lượt mượn của từng tài liệu trong repo.findAllLoans().
        throw new UnsupportedOperationException("TODO");
    }
}