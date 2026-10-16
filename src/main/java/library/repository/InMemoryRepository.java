// Mức: Vừa — Chương: 7, 9 — Phụ thuộc: LibraryRepository.java, Document.java, Book.java, Thesis.java, Member.java, LoanRecord.java, LibraryException.java
package library.repository;

import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.service.LibraryException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InMemoryRepository implements LibraryRepository {
    private final List<Document> documents = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<LoanRecord> loans = new ArrayList<>();
    private int nextLoanId = 1;

    public InMemoryRepository() {
        // TODO: Gọi hàm seedData() để nạp dữ liệu mẫu trên bộ nhớ RAM khi khởi tạo.
        throw new UnsupportedOperationException("TODO");
    }

    private void seedData() {
        // TODO: Khởi tạo sẵn 2-3 Book, 1 Thesis, 2 Member và 2 LoanRecord mẫu đưa vào các ArrayList.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Document> findAllDocuments() {
        // TODO: Trả về bản sao danh sách toàn bộ tài liệu (new ArrayList<>(documents)).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Document findDocumentById(String id) {
        // TODO: Duyệt danh sách documents, trả về tài liệu có mã trùng với id (không phân biệt hoa thường).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Document> searchDocuments(String keyword) {
        // TODO: Duyệt documents và lọc ra các tài liệu có title hoặc author chứa keyword.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void saveDocument(Document doc) {
        // TODO: Thêm đối tượng doc vào danh sách documents.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void updateDocument(Document doc) {
        // TODO: Tìm vị trí tài liệu có cùng id trong documents và thay thế bằng đối tượng doc mới.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void deleteDocument(String id) {
        // TODO: Xóa phần tử có mã trùng với id khỏi danh sách documents.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Member> findAllMembers() {
        // TODO: Trả về bản sao danh sách toàn bộ độc giả (new ArrayList<>(members)).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Member findMemberById(String id) {
        // TODO: Duyệt danh sách members, trả về độc giả có mã trùng với id.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Member> searchMembers(String keyword) {
        // TODO: Duyệt members và lọc ra các độc giả có fullName hoặc studentCode chứa keyword.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void saveMember(Member member) {
        // TODO: Thêm đối tượng member vào danh sách members.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void updateMember(Member member) {
        // TODO: Tìm vị trí độc giả có cùng id trong members và cập nhật bằng đối tượng member mới.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void deleteMember(String id) {
        // TODO: Xóa độc giả có mã trùng với id khỏi danh sách members.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<LoanRecord> findAllLoans() {
        // TODO: Trả về bản sao danh sách toàn bộ phiếu mượn (new ArrayList<>(loans)).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public LoanRecord findLoanById(int loanId) {
        // TODO: Duyệt danh sách loans, trả về phiếu mượn có mã bằng loanId.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void saveLoanAndDecreaseStock(LoanRecord loan, int newAvailableQty) throws LibraryException {
        // TODO: Tìm tài liệu trong RAM, cập nhật availableQty = newAvailableQty,
        // gán mã tự tăng nextLoanId++ cho loan và thêm loan vào danh sách loans.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void markReturnedAndIncreaseStock(int loanId, LocalDate returnDate,
                                             String documentId, int newAvailableQty) throws LibraryException {
        // TODO: Tìm phiếu mượn và tài liệu trên RAM, cập nhật returnDate, đổi status thành "RETURNED"
        // và cập nhật availableQty = newAvailableQty cho tài liệu.
        throw new UnsupportedOperationException("TODO");
    }
}