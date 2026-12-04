package library.service;

import library.model.Book;
import library.model.Document;
import library.model.LoanRecord;
import library.model.Member;
import library.model.Thesis;
import library.repository.InMemoryRepository;
import library.repository.LibraryRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Bo kiem thu chap nhan LibraryService (Chặng 1)")
public class LibraryServiceTest {

    private LibraryRepository repository;
    private LibraryService service;

    @BeforeEach
    void setUp() {
        // Mỗi bài test đều khởi tạo một InMemoryRepository mới chứa seedData chuẩn
        repository = new InMemoryRepository();
        service = new LibraryService(repository);
    }

    // =========================================================================
    // VÙNG 1: QUẢN LÝ TÀI LIỆU (BOOK & THESIS)
    // =========================================================================
    @Nested
    @DisplayName("Nghiep vu Vung 1: Quan ly Tai lieu")
    class DocumentTests {

        @Test
        @DisplayName("Them tai lieu hop le: Luu thanh cong vao kho")
        void addDocument_Success() throws LibraryException {
            Document newBook = new Book("B999", "Design Patterns", "GoF", "9780201633610", "Software", 5);
            service.addDocument(newBook);

            Document found = repository.findDocumentById("B999");
            assertNotNull(found);
            assertEquals("Design Patterns", found.getTitle());
            assertEquals(5, found.getAvailableQty());
        }

        @Test
        @DisplayName("Them tai lieu loi: Tong so luong (totalQty) <= 0 thi phai nem ngoai le")
        void addDocument_InvalidQty_ThrowsException() {
            Document invalidBook = new Book("B_INV", "Loi So Luong", "Tac Gia", "ISBN001", "IT", 0);

            LibraryException ex = assertThrows(LibraryException.class, () -> {
                service.addDocument(invalidBook);
            });
            assertTrue(ex.getMessage().contains("lớn hơn 0"));
        }

        @Test
        @DisplayName("Them tai lieu loi: Trung ma tai lieu da co thi phai nem ngoai le")
        void addDocument_DuplicateId_ThrowsException() {
            // B001 da co san trong seedData ("Clean Code")
            Document duplicateBook = new Book("B001", "Clean Code Ban Sao", "Robert C. Martin", "9780132350884", "IT", 2);

            LibraryException ex = assertThrows(LibraryException.class, () -> {
                service.addDocument(duplicateBook);
            });
            assertTrue(ex.getMessage().contains("đã tồn tại"));
        }

        @Test
        @DisplayName("Xoa tai lieu hop le: Khong co nguoi muon thi xoa khoi kho")
        void deleteDocument_Success() throws LibraryException {
            // B002 (Effective Java) trong seedData khong co ai muon
            assertNotNull(repository.findDocumentById("B002"));

            service.deleteDocument("B002");

            assertNull(repository.findDocumentById("B002"));
        }

        @Test
        @DisplayName("Xoa tai lieu loi: Tai lieu dang co nguoi muon (BORROWED) thi phai chan")
        void deleteDocument_HasActiveLoan_ThrowsException() throws Exception{
            // B001 trong seedData dang duoc muon boi M001 (Loan #1)
            LibraryException ex = assertThrows(LibraryException.class, () -> {
                service.deleteDocument("B001");
            });
            assertTrue(ex.getMessage().contains("đang có độc giả mượn chưa trả"));
            assertNotNull(repository.findDocumentById("B001"), "Tai lieu khong duoc phep bi xoa");
        }
    }

    // =========================================================================
    // VÙNG 2: QUẢN LÝ ĐỘC GIẢ (MEMBER)
    // =========================================================================
    @Nested
    @DisplayName("Nghiep vu Vung 2: Quan ly Doc gia")
    class MemberTests {

        @Test
        @DisplayName("Them doc gia hop le: Luu thanh cong vao he thong")
        void addMember_Success() throws LibraryException {
            Member newMember = new Member("M999", "20239999", "Hoang Van Lead", "0901234567", "lead@hust.edu.vn");
            service.addMember(newMember);

            Member found = repository.findMemberById("M999");
            assertNotNull(found);
            assertEquals("Hoang Van Lead", found.getFullName());
        }

        @Test
        @DisplayName("Them doc gia loi: Trung ma doc gia da co thi phai nem ngoai le")
        void addMember_DuplicateId_ThrowsException() {
            // M001 da co san trong seedData ("Nguyen Van An")
            Member duplicateMember = new Member("M001", "20230002", "Nguoi Khac", "0999888777", "other@example.com");

            LibraryException ex = assertThrows(LibraryException.class, () -> {
                service.addMember(duplicateMember);
            });
            assertTrue(ex.getMessage().contains("đã tồn tại"));
        }

        @Test
        @DisplayName("Xoa doc gia hop le: Khong co phieu muon thi xoa thanh cong")
        void deleteMember_NoActiveLoan_Success() throws LibraryException {
            Member cleanMember = new Member("M90", "20259000", "Nguyen Van Sach", "0911223344", "clean@hust.edu.vn");
            repository.saveMember(cleanMember);

            service.deleteMember("M90");

            assertNull(repository.findMemberById("M90"), "Doc gia phai bi xoa khoi repo");
        }

        @Test
        @DisplayName("Xoa doc gia loi: Doc gia dang muon sach (BORROWED) thi phai chan")
        void deleteMember_HasActiveLoan_ThrowsException() throws Exception{
            // M001 trong seedData dang muon B001
            LibraryException ex = assertThrows(LibraryException.class, () -> {
                service.deleteMember("M001");
            });
            assertTrue(ex.getMessage().contains("đang mượn sách chưa trả"));
            assertNotNull(repository.findMemberById("M001"), "Doc gia khong duoc phep bi xoa");
        }
    }

    // =========================================================================
    // VÙNG 3: MƯỢN / TRẢ & TÍNH PHẠT (LOAN)
    // =========================================================================
    @Nested
    @DisplayName("Nghiep vu Vung 3: Muon / Tra & Tinh tien phat")
    class LoanTests {

        @Test
        @DisplayName("Muon tai lieu thanh cong: Giam availableQty va tao LoanRecord")
        void borrowDocument_Success() throws LibraryException {
            // Su dung B002 (Effective Java: total 4, avail 4) va M002 (con han muc muon)
            Document docBefore = repository.findDocumentById("B002");
            int initQty = docBefore.getAvailableQty();

            LoanRecord loan = service.borrowDocument("M002", "B002");

            assertNotNull(loan);
            assertEquals(LoanRecord.STATUS_BORROWED, loan.getStatus());
            assertEquals(initQty - 1, docBefore.getAvailableQty());
            assertEquals("M002", loan.getBorrower().getId());
            assertEquals("B002", loan.getDocument().getId());
        }

        @Test
        @DisplayName("Muon tai lieu loi: Tai lieu da het (availableQty == 0) thi nem ngoai le")
        void borrowDocument_OutOfStock_ThrowsException() throws LibraryException {
            Document doc = repository.findDocumentById("B002");
            doc.setAvailableQty(0); // Ep so luong ve 0

            LibraryException ex = assertThrows(LibraryException.class, () -> {
                service.borrowDocument("M002", "B002");
            });
            assertTrue(ex.getMessage().contains("Đã hết"));
        }

        @Test
        @DisplayName("Tra tai lieu dung han: Tang availableQty va tien phat = 0")
        void returnDocument_OnTime_NoFine() throws LibraryException {
            // Loan #1 trong seedData muon B001 (avail: 4), han tra con 9 ngay nua (dung han)
            Document doc = repository.findDocumentById("B001");
            int availBefore = doc.getAvailableQty();

            double fine = service.returnDocument(1);

            assertEquals(0.0, fine, 0.001);
            LoanRecord loan = repository.findLoanById(1);
            assertEquals(LoanRecord.STATUS_RETURNED, loan.getStatus());
            assertEquals(availBefore + 1, doc.getAvailableQty());
        }

        @Test
        @DisplayName("Tra tai lieu qua han: Tinh dung tien phat da hinh theo loai tai lieu (Sach: 3k/ngay)")
        void returnDocument_Overdue_CalculatesCorrectFine() throws LibraryException {
            LoanRecord loan = repository.findLoanById(1); // Sach B001
            // Gia lap qua han 3 ngay so voi ngay hien tai
            loan.setDueDate(LocalDate.now().minusDays(3));

            double fine = service.returnDocument(1);

            // 3 ngay * 3.000d/ngay = 9.000d
            assertEquals(9000.0, fine, 0.001);
            assertEquals(LoanRecord.STATUS_RETURNED, loan.getStatus());
        }
    }

    // Test tính năng tv1
    @Test
    void testSimulateTimeTravelTriggersOverdue() throws LibraryException {
        LibraryService svc = new LibraryService(new InMemoryRepository());
        svc.addMember(new Member("TEST_M1", "20259999", "Test User", "0900", "t@hust.edu.vn", 5));
        svc.addDocument(new Book("TEST_B1", "Clean Code", "Robert Martin", "ISBN-1", "IT", 3, 3));

        svc.borrowDocument("TEST_M1", "TEST_B1");
        assertEquals(0, svc.getOverdueLoans().size()); // Mới mượn chưa quá hạn

        // Tua thời gian +15 ngày (Sách hạn 14 ngày -> phải quá hạn 1 ngày)
        int updated = svc.simulateTimeTravel(15);
        assertTrue(updated >= 1);
        assertTrue(svc.getOverdueLoans().size() >= 1);
        assertTrue(svc.calculateTotalFines() > 0);
    }

    @Test
    void testReputationDropsBelow80BlocksThesis() throws LibraryException {
        LibraryService svc = new LibraryService(new InMemoryRepository());
        svc.addMember(new Member("TEST_M2", "20258888", "Bad User", "0900", "b@hust.edu.vn", 5));
        svc.addDocument(new Book("TEST_B2", "Book 1", "Author", "ISBN-2", "IT", 5, 5));
        svc.addDocument(new Thesis("TEST_T1", "AI Thesis", "Student", "Prof A", 2026, 2, 2));

        // Mượn 1 cuốn, tua +15 ngày rồi trả muộn (-15 điểm -> còn 85)
        LoanRecord l1 = svc.borrowDocument("TEST_M2", "TEST_B2");
        svc.simulateTimeTravel(15);
        svc.returnDocument(l1.getLoanId());
        assertEquals(85, svc.calculateReputationScore("TEST_M2"));

        // Mượn tiếp, tua +15 ngày rồi trả muộn lần 2 (-15 điểm -> còn 70 < 80: Cảnh cáo)
        LoanRecord l2 = svc.borrowDocument("TEST_M2", "TEST_B2");
        svc.simulateTimeTravel(15);
        svc.returnDocument(l2.getLoanId());
        assertEquals(70, svc.calculateReputationScore("TEST_M2"));
        assertEquals("Cảnh cáo", svc.getReputationRank(70));

        // Bị cấm mượn Luận văn (Thesis)
        assertThrows(LibraryException.class, () -> svc.borrowDocument("TEST_M2", "TEST_T1"));
    }
}