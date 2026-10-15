package library.service;

import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.repository.LibraryRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tầng Nghiệp vụ (Service Layer): Giữ toàn bộ luật kiểm tra bằng code Java
 * trước khi gọi xuống LibraryRepository, đồng thời thực hiện các thống kê phi-CRUD.
 * Chương áp dụng: Chương 6 (Kết tập), Chương 8 (Đa hình), Chương 9 (Collection), Chương 10 (Ngoại lệ).
 * Phụ trách: TV1, TV2, TV3, TV5
 */
public class LibraryService {
    // Tham chiếu tới Interface (Upcasting - Chương 8.1): Chạy được với cả InMemory và SQLite
    private final LibraryRepository repo;

    public LibraryService(LibraryRepository repo) {
        this.repo = repo;
    }

    // ==================== VÙNG 1: NGHIỆP VỤ TÀI LIỆU (Phụ trách: TV1) ====================

    public List<Document> getAllDocuments() throws LibraryException {
        return repo.findAllDocuments();
    }

    public List<Document> searchDocuments(String keyword) throws LibraryException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return repo.findAllDocuments();
        }
        return repo.searchDocuments(keyword.trim());
    }

    public void addDocument(Document doc) throws LibraryException {
        if (doc.getId() == null || doc.getId().trim().isEmpty()) {
            throw new LibraryException("Mã tài liệu không được để trống!");
        }
        if (doc.getTitle() == null || doc.getTitle().trim().isEmpty()) {
            throw new LibraryException("Tên tài liệu không được để trống!");
        }
        if (doc.getTotalQty() <= 0) {
            throw new LibraryException("Tổng số lượng tài liệu phải lớn hơn 0!");
        }
        if (repo.findDocumentById(doc.getId()) != null) {
            throw new LibraryException("Mã tài liệu '" + doc.getId() + "' đã tồn tại!");
        }
        repo.saveDocument(doc);
    }

    public void updateDocument(Document doc) throws LibraryException {
        if (repo.findDocumentById(doc.getId()) == null) {
            throw new LibraryException("Không tìm thấy tài liệu có mã '" + doc.getId() + "' để cập nhật!");
        }
        if (doc.getAvailableQty() < 0 || doc.getAvailableQty() > doc.getTotalQty()) {
            throw new LibraryException("Số lượng tồn kho không hợp lệ!");
        }
        repo.updateDocument(doc);
    }

    /**
     * Luật chặn xóa Tài liệu: Kiểm tra bằng code Java xem có phiếu mượn nào đang BORROWED không.
     */
    public void deleteDocument(String docId) throws LibraryException {
        if (repo.findDocumentById(docId) == null) {
            throw new LibraryException("Không tìm thấy tài liệu mã '" + docId + "'!");
        }
        List<LoanRecord> allLoans = repo.findAllLoans();
        for (LoanRecord loan : allLoans) {
            if (loan.getDocument() != null
                    && loan.getDocument().getId().equalsIgnoreCase(docId)
                    && LoanRecord.STATUS_BORROWED.equalsIgnoreCase(loan.getStatus())) {
                throw new LibraryException("Không thể xóa tài liệu '" + docId + "' vì đang có độc giả mượn chưa trả!");
            }
        }
        repo.deleteDocument(docId);
    }

    // ==================== VÙNG 2: NGHIỆP VỤ ĐỘC GIẢ (Phụ trách: TV3) ====================

    public List<Member> getAllMembers() throws LibraryException {
        return repo.findAllMembers();
    }

    public List<Member> searchMembers(String keyword) throws LibraryException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return repo.findAllMembers();
        }
        return repo.searchMembers(keyword.trim());
    }

    public void addMember(Member member) throws LibraryException {
        if (member.getId() == null || member.getId().trim().isEmpty()) {
            throw new LibraryException("Mã thẻ độc giả không được để trống!");
        }
        if (member.getFullName() == null || member.getFullName().trim().isEmpty()) {
            throw new LibraryException("Họ tên độc giả không được để trống!");
        }
        if (repo.findMemberById(member.getId()) != null) {
            throw new LibraryException("Mã độc giả '" + member.getId() + "' đã tồn tại!");
        }
        repo.saveMember(member);
    }

    public void updateMember(Member member) throws LibraryException {
        if (repo.findMemberById(member.getId()) == null) {
            throw new LibraryException("Không tìm thấy độc giả mã '" + member.getId() + "'!");
        }
        repo.updateMember(member);
    }

    /**
     * Luật chặn xóa Độc giả: Kiểm tra bằng code Java xem độc giả có đang giữ sách chưa trả không.
     */
    public void deleteMember(String memberId) throws LibraryException {
        if (repo.findMemberById(memberId) == null) {
            throw new LibraryException("Không tìm thấy độc giả mã '" + memberId + "'!");
        }
        List<LoanRecord> allLoans = repo.findAllLoans();
        for (LoanRecord loan : allLoans) {
            if (loan.getBorrower() != null
                    && loan.getBorrower().getId().equalsIgnoreCase(memberId)
                    && LoanRecord.STATUS_BORROWED.equalsIgnoreCase(loan.getStatus())) {
                throw new LibraryException("Không thể xóa độc giả '" + memberId + "' vì đang có tài liệu mượn chưa trả!");
            }
        }
        repo.deleteMember(memberId);
    }

    // ==================== VÙNG 3: MƯỢN / TRẢ & THỐNG KÊ (Phụ trách: TV2 & TV5) ====================

    public List<LoanRecord> getAllLoans() throws LibraryException {
        return repo.findAllLoans();
    }

    /**
     * Nghiệp vụ Mượn tài liệu:
     * 1. Kiểm tra độc giả và tài liệu tồn tại.
     * 2. Kiểm tra tồn kho availableQty > 0.
     * 3. Kiểm tra độc giả chưa vượt hạn mức maxBooks và không có sách nào đang quá hạn.
     * 4. Tự động tính dueDate theo đa hình: document.getMaxBorrowDays() (Book: 14 ngày, Thesis: 7 ngày).
     */
    public LoanRecord borrowDocument(String memberId, String documentId) throws LibraryException {
        Member member = repo.findMemberById(memberId);
        if (member == null) {
            throw new LibraryException("Không tìm thấy độc giả có mã '" + memberId + "'!");
        }

        Document doc = repo.findDocumentById(documentId);
        if (doc == null) {
            throw new LibraryException("Không tìm thấy tài liệu có mã '" + documentId + "'!");
        }

        if (doc.getAvailableQty() <= 0) {
            throw new LibraryException("Tài liệu '" + doc.getTitle() + "' đã hết bản sao trong kho!");
        }

        // Kiểm tra các phiếu đang mượn của độc giả này
        int activeBorrows = 0;
        for (LoanRecord loan : repo.findAllLoans()) {
            if (loan.getBorrower() != null
                    && loan.getBorrower().getId().equalsIgnoreCase(memberId)
                    && LoanRecord.STATUS_BORROWED.equalsIgnoreCase(loan.getStatus())) {
                activeBorrows++;
                if (loan.isOverdue()) {
                    throw new LibraryException("Độc giả '" + member.getFullName() +
                            "' đang giữ tài liệu quá hạn (Phiếu #" + loan.getLoanId() + "), không thể mượn mới!");
                }
            }
        }

        if (activeBorrows >= member.getMaxBooks()) {
            throw new LibraryException("Độc giả đã đạt giới hạn mượn tối đa (" + member.getMaxBooks() + " cuốn)!");
        }

        LocalDate today = LocalDate.now();
        // Gọi đa hình getMaxBorrowDays(): Book cộng 14 ngày, Thesis cộng 7 ngày
        LocalDate dueDate = today.plusDays(doc.getMaxBorrowDays());

        LoanRecord newLoan = new LoanRecord(0, member, doc, today, dueDate, null, LoanRecord.STATUS_BORROWED);
        int newAvailableQty = doc.getAvailableQty() - 1;

        repo.saveLoanAndDecreaseStock(newLoan, newAvailableQty);
        return newLoan;
    }

    /**
     * Nghiệp vụ Trả tài liệu: Cập nhật ngày trả, tăng tồn kho và trả về số tiền phạt (nếu có).
     */
    public double returnDocument(int loanId) throws LibraryException {
        LoanRecord loan = repo.findLoanById(loanId);
        if (loan == null) {
            throw new LibraryException("Không tìm thấy phiếu mượn #" + loanId + "!");
        }
        if (LoanRecord.STATUS_RETURNED.equalsIgnoreCase(loan.getStatus())) {
            throw new LibraryException("Phiếu mượn #" + loanId + " đã được trả trước đó!");
        }

        Document doc = repo.findDocumentById(loan.getDocument().getId());
        if (doc == null) {
            throw new LibraryException("Không tìm thấy thông tin tài liệu của phiếu mượn này!");
        }

        LocalDate returnDate = LocalDate.now();
        int newAvailableQty = doc.getAvailableQty() + 1;

        repo.markReturnedAndIncreaseStock(loanId, returnDate, doc.getId(), newAvailableQty);

        // Cập nhật ngày trả trên đối tượng để tính tiền phạt chính xác
        loan.setReturnDate(returnDate);
        loan.setStatus(LoanRecord.STATUS_RETURNED);
        return loan.getFineAmount();
    }

    /**
     * Chức năng phân tích phi-CRUD #1 (Chương 9 ArrayList): Lọc danh sách các phiếu mượn đang quá hạn.
     */
    public List<LoanRecord> getOverdueLoans() throws LibraryException {
        List<LoanRecord> overdueList = new ArrayList<>();
        for (LoanRecord loan : repo.findAllLoans()) {
            if (loan.isOverdue()) {
                overdueList.add(loan);
            }
        }
        return overdueList;
    }

    /**
     * Chức năng phân tích phi-CRUD #2 (Chương 8 Đa hình): Tính tổng tiền phạt quá hạn toàn thư viện.
     */
    public double calculateTotalFines() throws LibraryException {
        double total = 0.0;
        for (LoanRecord loan : repo.findAllLoans()) {
            total += loan.getFineAmount();
        }
        return total;
    }

    /**
     * Chức năng phân tích phi-CRUD #3 (Chương 9 HashMap): Thống kê số lượt mượn theo từng Tài liệu.
     */
    public Map<String, Integer> getBorrowCountByDocument() throws LibraryException {
        Map<String, Integer> countMap = new HashMap<>();
        for (LoanRecord loan : repo.findAllLoans()) {
            if (loan.getDocument() != null) {
                String key = "[" + loan.getDocument().getId() + "] " + loan.getDocument().getTitle();
                countMap.put(key, countMap.getOrDefault(key, 0) + 1);
            }
        }
        return countMap;
    }
}