// Mức: Vừa — Chương: 6, 8, 9, 10 — Phụ thuộc: LibraryRepository.java, Document.java, Member.java, LoanRecord.java, LibraryException.java
package library.service;

import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.repository.LibraryRepository;

import java.util.List;
import java.util.Map;
import java.time.LocalDate; //phục vụ cho dueDate ở hàm borrowDocument
import java.util.ArrayList;
import java.util.HashMap;

public class LibraryService {
    private LibraryRepository repo;

    public LibraryService(LibraryRepository repo) {
        // TODO: Gán đối tượng LibraryRepository được truyền vào cho thuộc tính repo.
        this.repo = repo;
    }

    // ==================== VÙNG 1: NGHIỆP VỤ TÀI LIỆU (TV1) ====================

    public List<Document> getAllDocuments() throws LibraryException {
        // TODO: Gọi và trả về danh sách toàn bộ tài liệu từ repo.findAllDocuments().
        return repo.findAllDocuments();
    }

    public List<Document> searchDocuments(String keyword) throws LibraryException {
        // TODO: Nếu keyword rỗng hoặc null thì trả về toàn bộ tài liệu; ngược lại gọi repo.searchDocuments(keyword).
        if(keyword == null || keyword.trim().isEmpty()) return repo.findAllDocuments();
        return repo.searchDocuments(keyword.trim());
    }

    public void addDocument(Document doc) throws LibraryException {
        // TODO: Kiểm tra mã và tên tài liệu không rỗng, totalQty > 0, và mã chưa tồn tại trong repo.
        // Nếu vi phạm thì ném LibraryException; nếu hợp lệ thì gọi repo.saveDocument(doc).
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
        // TODO: Kiểm tra tài liệu có tồn tại trong repo và 0 <= availableQty <= totalQty.
        // Nếu hợp lệ thì gọi repo.updateDocument(doc), ngược lại ném LibraryException.
        if (doc == null || doc.getId() == null) {
            throw new LibraryException("Thông tin tài liệu không hợp lệ!");
        }
        if (repo.findDocumentById(doc.getId()) == null) {
            throw new LibraryException("Không tìm thấy tài liệu có mã '" + doc.getId() + "' để cập nhật!");
        }
        if (doc.getAvailableQty() < 0 || doc.getAvailableQty() > doc.getTotalQty()) {
            throw new LibraryException("Số lượng tồn kho không hợp lệ!");
        }
        repo.updateDocument(doc);
    }

    public void deleteDocument(String docId) throws LibraryException {
        // TODO: Kiểm tra tài liệu tồn tại, sau đó duyệt repo.findAllLoans() để kiểm tra nếu tài liệu này
        // đang có phiếu ở trạng thái "BORROWED" thì ném LibraryException chặn xóa; nếu an toàn mới gọi repo.deleteDocument(docId).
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

    // ==================== VÙNG 2: NGHIỆP VỤ ĐỘC GIẢ (TV3) ====================

    public List<Member> getAllMembers() throws LibraryException {
        // TODO: Gọi và trả về danh sách toàn bộ độc giả từ repo.findAllMembers().
        return repo.findAllMembers();
    }

    public List<Member> searchMembers(String keyword) throws LibraryException {
        // TODO: Nếu keyword rỗng hoặc null thì trả về toàn bộ độc giả; ngược lại gọi repo.searchMembers(keyword).
        if (keyword == null || keyword.trim().isEmpty()) {
            return repo.findAllMembers();
        }
        return repo.searchMembers(keyword.trim());
    }

    public void addMember(Member member) throws LibraryException {
        // TODO: Kiểm tra mã độc giả và họ tên không rỗng, mã chưa tồn tại trong repo.
        // Nếu vi phạm ném LibraryException; nếu hợp lệ gọi repo.saveMember(member).
        if (member.getId() == null || member.getId().trim().isEmpty()) {
            throw new LibraryException("Mã độc giả không được để trống");
        }
        if (member.getFullName() == null || member.getFullName().trim().isEmpty()) {
            throw new LibraryException("Họ tên độc giả không được để trống");
        }
        if (repo.findMemberById(member.getId()) != null) {
            throw new LibraryException("Mã độc giả '" + member.getId() + "' đã tồn tại!");
        }
        repo.saveMember(member);
    }

    public void updateMember(Member member) throws LibraryException {
        // TODO: Kiểm tra độc giả có tồn tại trong repo không; nếu có thì gọi repo.updateMember(member).
        if (repo.findMemberById(member.getId()) == null) {
            throw new LibraryException("Không tìm thấy độc giả có mã '" + member.getId() + "' để cập nhật!");
        }
        repo.updateMember(member);
    }

    public void deleteMember(String memberId) throws LibraryException {
        // TODO: Kiểm tra độc giả tồn tại, sau đó duyệt repo.findAllLoans() để chặn xóa (ném LibraryException)
        // nếu độc giả này đang có phiếu mượn ở trạng thái "BORROWED"; nếu không có mới gọi repo.deleteMember(memberId).
        if (repo.findMemberById(memberId) == null) {
            throw new LibraryException("Không tìm thấy độc giả có mã '" + memberId );
        }
        List<LoanRecord> allLoans = repo.findAllLoans();
        for (LoanRecord loan : allLoans) {
            if (loan.getBorrower() != null
                    && loan.getBorrower().getId().equalsIgnoreCase(memberId)
                    && LoanRecord.STATUS_BORROWED.equalsIgnoreCase(loan.getStatus())) {
                throw new LibraryException("Không thể xóa độc giả vì vẫn đang mượn sách chưa trả!");
            }
        }
        repo.deleteMember(memberId);
    }

    // ==================== VÙNG 3: MƯỢN / TRẢ & THỐNG KÊ (TV2 & TV5) ====================

    public List<LoanRecord> getAllLoans() throws LibraryException {
        // TODO: Gọi và trả về danh sách toàn bộ phiếu mượn từ repo.findAllLoans().
        return repo.findAllLoans();
    }

    public LoanRecord borrowDocument(String memberId, String documentId) throws LibraryException {
        // TODO: Kiểm tra độc giả và tài liệu tồn tại, availableQty > 0, độc giả chưa vượt hạn mức maxBooks
        // và không giữ phiếu nào đang quá hạn. Tính dueDate = today.plusDays(doc.getMaxBorrowDays())
        // rồi gọi repo.saveLoanAndDecreaseStock(newLoan, doc.getAvailableQty() - 1).
        Member member = repo.findMemberById(memberId);
        Document doc = repo.findDocumentById(documentId);

        if (member == null && doc == null) {
            throw new LibraryException("Độc giả hoặc Tài liệu không tồn tại!");
        }

        if (doc.getAvailableQty() <= 0) {
            throw new LibraryException("Đã hết Tài liệu trong kho!");
        }

        int currentLoans = 0;
        for (LoanRecord loan: repo.findAllLoans())
        {
            if (loan.getBorrower().getId().equals(memberId)) {
                ++currentLoans;
                if (loan.isOverdue())
                    throw new LibraryException("Độc giả đã có Tài liệu quá hạn trả!");
            }
        }
        if (currentLoans >= member.getMaxBooks())
            throw new LibraryException("Độc giả đã đạt giới hạn mượn tối đa!");
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(doc.getMaxBorrowDays());
        LoanRecord newLoan = new LoanRecord(0, member, doc, today, dueDate, null, LoanRecord.STATUS_BORROWED);

        repo.saveLoanAndDecreaseStock(newLoan, doc.getAvailableQty() - 1);
        return newLoan;
    }

    public double returnDocument(int loanId) throws LibraryException {
        // TODO: Kiểm tra phiếu mượn tồn tại và đang ở trạng thái "BORROWED".
        // Gọi repo.markReturnedAndIncreaseStock(...) với ngày hiện tại và số lượng tồn kho + 1,
        // sau đó trả về số tiền phạt quá hạn loan.getFineAmount().
        LoanRecord loan = repo.findLoanById(loanId);
        if (loan == null) {
            throw new LibraryException("Phiếu mượn không tồn tại!");
        }
        if (!loan.getStatus().equals("BORROWED")) {
            throw new LibraryException("Phiếu mượn đã được hoàn trả!");
        }

        Document doc = repo.findDocumentById(loan.getDocument().getId());
        String docId = doc.getId();

        LocalDate returnDate = LocalDate.now();
        repo.markReturnedAndIncreaseStock(loanId, returnDate, docId, doc.getAvailableQty()+1);
        
        return loan.getFineAmount();

    }

    public List<LoanRecord> getOverdueLoans() throws LibraryException {
        // TODO: Duyệt danh sách repo.findAllLoans(), lọc và trả về ArrayList chứa các phiếu có isOverdue() == true.
        List<LoanRecord> overdueList = new ArrayList<>();
        List<LoanRecord> allLoans = repo.findAllLoans();

        if (allLoans != null) {
            for (LoanRecord loan : allLoans) {
                if (loan != null && loan.isOverdue()) {
                    overdueList.add(loan);
                }
            }
        }

        return overdueList;
    }

    public double calculateTotalFines() throws LibraryException {
        // TODO: Duyệt danh sách repo.findAllLoans(), cộng dồn và trả về tổng getFineAmount() của toàn bộ phiếu.
        double totalFines = 0.0;
        List<LoanRecord> allLoans = repo.findAllLoans();
        if (allLoans != null){
            for (LoanRecord loans : allLoans ) {
                if (loans != null && loans.isOverdue()) {
                    totalFines += loans.getFineAmount();
                }
            }
        }
        return totalFines;
    }

    public Map<String, Integer> getBorrowCountByDocument() throws LibraryException {
        // TODO: Sử dụng HashMap để đếm và trả về số lượt mượn của từng tài liệu trong repo.findAllLoans().
        Map<String, Integer> borrowCountMap = new HashMap<>();
        List<LoanRecord> allLoans = repo.findAllLoans();

        if (allLoans != null) {
            for (LoanRecord loan : allLoans) {
                if (loan != null && loan.getDocument() != null && loan.getDocument().getId() != null) {
                    String docId = loan.getDocument().getId();
                    int currentCount = borrowCountMap.getOrDefault(docId, 0);
                    borrowCountMap.put(docId, currentCount + 1);
                }
            }
        }

        return borrowCountMap;
    }
}