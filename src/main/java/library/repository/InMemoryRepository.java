package library.repository;

import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.service.LibraryException;
import library.model.Book;
import library.model.Thesis;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InMemoryRepository implements LibraryRepository {
    private final List<Document> documents = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<LoanRecord> loans = new ArrayList<>();
    private int nextLoanId = 1;

    public InMemoryRepository() {
        seedData();
    }

    private void seedData() {
        LocalDate today = LocalDate.now();

        Book book1 = new Book(
                "B001", "Clean Code", "Robert C. Martin",
                "9780132350884", "Prentice Hall", 5, 4
        );

        Book book2 = new Book(
                "B002", "Effective Java", "Joshua Bloch",
                "9780134685991", "Addison-Wesley", 4, 4
        );

        // Sửa tham số thứ 5 thành int (năm bảo vệ, ví dụ: 2025)
        Thesis thesis1 = new Thesis(
                "T001", "Ung dung hoc may trong phan loai anh",
                "Nguyen Van An", "TS. Le Van A",
                2025, 2, 1
        );

        documents.add(book1);
        documents.add(book2);
        documents.add(thesis1);

        Member member1 = new Member(
                "M001", "SV001", "Nguyen Van An",
                "0912345678", "an@example.com", 3
        );

        Member member2 = new Member(
                "M002", "SV002", "Tran Thi Binh",
                "0987654321", "binh@example.com", 3
        );

        members.add(member1);
        members.add(member2);

        // Truyền thẳng đối tượng member1, book1, thesis1 và dùng Constant của LoanRecord
        LoanRecord loan1 = new LoanRecord(
                nextLoanId++, member1, book1,
                today.minusDays(5),
                today.plusDays(9),
                null, LoanRecord.STATUS_BORROWED
        );

        LoanRecord loan2 = new LoanRecord(
                nextLoanId++, member2, thesis1,
                today.minusDays(3),
                today.plusDays(11),
                null, LoanRecord.STATUS_BORROWED
        );

        loans.add(loan1);
        loans.add(loan2);
    }

    @Override
    public List<Document> findAllDocuments() {
        return new ArrayList<>(documents);
    }

    @Override
    public Document findDocumentById(String id) {
        if (id == null) {
            return null;
        }
        for (int i = 0; i < documents.size(); i++) {
            Document doc = documents.get(i);
            if (doc != null && doc.getId() != null && doc.getId().equalsIgnoreCase(id)) {
                return doc;
            }
        }
        return null;
    }

    @Override
    public List<Document> searchDocuments(String keyword) {
        List<Document> result = new ArrayList<>();
        String key = keyword == null ? "" : keyword.trim().toLowerCase();

        for (int i = 0; i < documents.size(); i++) {
            Document doc = documents.get(i);
            if (doc == null) continue;

            String title = doc.getTitle() == null ? "" : doc.getTitle().toLowerCase();
            String author = doc.getAuthor() == null ? "" : doc.getAuthor().toLowerCase();

            if (title.contains(key) || author.contains(key)) {
                result.add(doc);
            }
        }
        return result;
    }

    @Override
    public void saveDocument(Document doc) {
        if (doc != null) {
            documents.add(doc);
        }
    }

    @Override
    public void updateDocument(Document doc) {
        if (doc == null || doc.getId() == null) {
            return;
        }
        for (int i = 0; i < documents.size(); i++) {
            Document existing = documents.get(i);
            if (existing != null && existing.getId() != null && existing.getId().equalsIgnoreCase(doc.getId())) {
                documents.set(i, doc);
                return;
            }
        }
    }

    @Override
    public void deleteDocument(String id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < documents.size(); i++) {
            Document doc = documents.get(i);
            if (doc != null && doc.getId() != null && doc.getId().equalsIgnoreCase(id)) {
                documents.remove(i);
                return;
            }
        }
    }

    @Override
    public List<Member> findAllMembers() {
        return new ArrayList<>(members);
    }

    @Override
    public Member findMemberById(String id) {
        if (id == null) {
            return null;
        }
        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);
            if (member != null && member.getId() != null && member.getId().equals(id)) {
                return member;
            }
        }
        return null;
    }

    @Override
    public List<Member> searchMembers(String keyword) {
        List<Member> result = new ArrayList<>();
        String key = keyword == null ? "" : keyword.trim().toLowerCase();

        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);
            if (member == null) continue;

            String fullName = member.getFullName() == null ? "" : member.getFullName().toLowerCase();
            String studentCode = member.getStudentCode() == null ? "" : member.getStudentCode().toLowerCase();

            if (fullName.contains(key) || studentCode.contains(key)) {
                result.add(member);
            }
        }
        return result;
    }

    @Override
    public void saveMember(Member member) {
        if (member != null) {
            members.add(member);
        }
    }

    @Override
    public void updateMember(Member member) {
        if (member == null || member.getId() == null) {
            return;
        }
        for (int i = 0; i < members.size(); i++) {
            Member existing = members.get(i);
            if (existing != null && existing.getId() != null && existing.getId().equals(member.getId())) {
                members.set(i, member);
                return;
            }
        }
    }

    @Override
    public void deleteMember(String id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);
            if (member != null && member.getId() != null && member.getId().equals(id)) {
                members.remove(i);
                return;
            }
        }
    }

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
        if (loan == null || loan.getDocument() == null) {
            throw new LibraryException("Phiếu mượn không hợp lệ.");
        }

        // Lấy ID thông qua đối tượng Document
        Document doc = findDocumentById(loan.getDocument().getId());
        if (doc == null) {
            throw new LibraryException("Không tìm thấy tài liệu để cập nhật kho.");
        }

        doc.setAvailableQty(newAvailableQty);
        loan.setLoanId(nextLoanId++);
        loans.add(loan);
    }

    @Override
    public void markReturnedAndIncreaseStock(int loanId, LocalDate returnDate, String documentId, int newAvailableQty) throws LibraryException {
        LoanRecord loan = findLoanById(loanId);
        if (loan == null) {
            throw new LibraryException("Không tìm thấy phiếu mượn.");
        }

        Document doc = findDocumentById(documentId);
        if (doc == null) {
            throw new LibraryException("Không tìm thấy tài liệu cần trả.");
        }

        loan.setReturnDate(returnDate);
        loan.setStatus(LoanRecord.STATUS_RETURNED);
        doc.setAvailableQty(newAvailableQty);
    }

    @Override
    public void updateLoanDates(int loanId, LocalDate newBorrowDate, LocalDate newDueDate) throws LibraryException {
        LoanRecord loan = findLoanById(loanId);
        if (loan == null) {
            throw new LibraryException("Không tìm thấy phiếu mượn #" + loanId + "!");
        }
        loan.setBorrowDate(newBorrowDate);
        loan.setDueDate(newDueDate);
    }
}