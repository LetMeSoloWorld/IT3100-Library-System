package library.repository;

import library.model.Book;
import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.model.Thesis;
import library.service.LibraryException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt LibraryRepository lưu trữ trực tiếp trên bộ nhớ RAM (ArrayList).
 * Phục vụ Demo Console cuối Tuần 7 và chế độ chạy dự phòng (--in-memory).
 * Chương áp dụng: Chương 7.4 (Thực thi Interface), Chương 9.2 (Collection ArrayList).
 * Phụ trách: TV4 & TV2
 */
public class InMemoryRepository implements LibraryRepository {
    private final List<Document> documents = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<LoanRecord> loans = new ArrayList<>();
    private int nextLoanId = 1;

    public InMemoryRepository() {
        seedData();
    }

    // Nạp sẵn dữ liệu mẫu trên RAM để chạy thử ngay lập tức
    private void seedData() {
        Book b1 = new Book("B01", "Lập trình Hướng đối tượng Java", "Trịnh Thành Trung", "978-604-1", "CNTT", 5, 4);
        Book b2 = new Book("B02", "Cấu trúc dữ liệu và Giải thuật", "Đỗ Trung Tuấn", "978-604-2", "CNTT", 3, 3);
        Thesis t1 = new Thesis("T01", "Nghiên cứu hệ thống gợi ý sách", "Nguyễn Minh Hiếu", "TS. Lê Văn A", 2025, 2, 1);
        documents.add(b1);
        documents.add(b2);
        documents.add(t1);

        Member m1 = new Member("M01", "20251001", "Nguyễn Văn An", "0912345678", "an.nv@sis.hust.edu.vn", 5);
        Member m2 = new Member("M02", "20251002", "Trần Thị Bình", "0923456789", "binh.tt@sis.hust.edu.vn", 5);
        members.add(m1);
        members.add(m2);

        // 1 phiếu mượn Sách đang quá hạn và 1 phiếu mượn Luận văn đang quá hạn để test Đa hình tính phạt
        loans.add(new LoanRecord(nextLoanId++, m1, b1,
                LocalDate.now().minusDays(20), LocalDate.now().minusDays(6), null, LoanRecord.STATUS_BORROWED));
        loans.add(new LoanRecord(nextLoanId++, m2, t1,
                LocalDate.now().minusDays(12), LocalDate.now().minusDays(5), null, LoanRecord.STATUS_BORROWED));
    }

    // --- 1. TÀI LIỆU ---
    @Override
    public List<Document> findAllDocuments() {
        return new ArrayList<>(documents);
    }

    @Override
    public Document findDocumentById(String id) {
        for (Document d : documents) {
            if (d.getId().equalsIgnoreCase(id)) return d;
        }
        return null;
    }

    @Override
    public List<Document> searchDocuments(String keyword) {
        List<Document> result = new ArrayList<>();
        String kw = keyword.toLowerCase();
        for (Document d : documents) {
            if (d.getTitle().toLowerCase().contains(kw) || d.getAuthor().toLowerCase().contains(kw)) {
                result.add(d);
            }
        }
        return result;
    }

    @Override
    public void saveDocument(Document doc) {
        documents.add(doc);
    }

    @Override
    public void updateDocument(Document doc) {
        for (int i = 0; i < documents.size(); i++) {
            if (documents.get(i).getId().equalsIgnoreCase(doc.getId())) {
                documents.set(i, doc);
                return;
            }
        }
    }

    @Override
    public void deleteDocument(String id) {
        documents.removeIf(d -> d.getId().equalsIgnoreCase(id));
    }

    // --- 2. ĐỘC GIẢ ---
    @Override
    public List<Member> findAllMembers() {
        return new ArrayList<>(members);
    }

    @Override
    public Member findMemberById(String id) {
        for (Member m : members) {
            if (m.getId().equalsIgnoreCase(id)) return m;
        }
        return null;
    }

    @Override
    public List<Member> searchMembers(String keyword) {
        List<Member> result = new ArrayList<>();
        String kw = keyword.toLowerCase();
        for (Member m : members) {
            if (m.getFullName().toLowerCase().contains(kw) || m.getStudentCode().toLowerCase().contains(kw)) {
                result.add(m);
            }
        }
        return result;
    }

    @Override
    public void saveMember(Member member) {
        members.add(member);
    }

    @Override
    public void updateMember(Member member) {
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getId().equalsIgnoreCase(member.getId())) {
                members.set(i, member);
                return;
            }
        }
    }

    @Override
    public void deleteMember(String id) {
        members.removeIf(m -> m.getId().equalsIgnoreCase(id));
    }

    // --- 3. PHIẾU MƯỢN ---
    @Override
    public List<LoanRecord> findAllLoans() {
        return new ArrayList<>(loans);
    }

    @Override
    public LoanRecord findLoanById(int loanId) {
        for (LoanRecord l : loans) {
            if (l.getLoanId() == loanId) return l;
        }
        return null;
    }

    @Override
    public void saveLoanAndDecreaseStock(LoanRecord loan, int newAvailableQty) throws LibraryException {
        Document doc = findDocumentById(loan.getDocument().getId());
        if (doc == null) {
            throw new LibraryException("Không tìm thấy tài liệu để cập nhật kho.");
        }
        doc.setAvailableQty(newAvailableQty);
        loan.setLoanId(nextLoanId++);
        loans.add(loan);
    }

    @Override
    public void markReturnedAndIncreaseStock(int loanId, LocalDate returnDate,
                                             String documentId, int newAvailableQty) throws LibraryException {
        LoanRecord loan = findLoanById(loanId);
        Document doc = findDocumentById(documentId);
        if (loan == null || doc == null) {
            throw new LibraryException("Không tìm thấy phiếu mượn hoặc tài liệu tương ứng.");
        }
        loan.setReturnDate(returnDate);
        loan.setStatus(LoanRecord.STATUS_RETURNED);
        doc.setAvailableQty(newAvailableQty);
    }
}