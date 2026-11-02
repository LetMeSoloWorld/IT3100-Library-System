package library.service;

import library.model.Book;
import library.model.Member;
import library.repository.InMemoryRepository;
import library.repository.LibraryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
@org.junit.jupiter.api.Disabled("Tam khoa de cho thanh vien hoan thien Service")
public class LibraryServiceTest {

    private LibraryRepository repository;
    private LibraryService service;

    @BeforeEach
    void setUp() {
        // Su dung InMemoryRepository lam kho du lieu kiem thu doc lap
        repository = new InMemoryRepository();
        service = new LibraryService(repository);
    }

    @Nested
    @DisplayName("Nghiep vu Vung 1: Quan ly Tai lieu")
    class DocumentTests {

        @Test
        @DisplayName("Them tai lieu loi: Tong so luong (totalQty) <= 0 thi phai nem ngoai le")
        void addDocument_InvalidQty_ThrowsException() {
            Book invalidBook = new Book("B999", "Test Book", "Author", "ISBN", "CNTT", 0, 0);

            LibraryException ex = assertThrows(LibraryException.class, () -> {
                service.addDocument(invalidBook);
            });
            assertTrue(ex.getMessage().contains("phải lớn hơn 0"));
        }

        @Test
        @DisplayName("Them tai lieu loi: Trung ma tai lieu da co thi phai nem ngoai le")
        void addDocument_DuplicateId_ThrowsException() {
            // B01 da ton tai trong seedData cua InMemoryRepository
            Book duplicateBook = new Book("B01", "Lap trinh C", "Author", "ISBN", "CNTT", 5, 5);

            assertThrows(LibraryException.class, () -> {
                service.addDocument(duplicateBook);
            });
        }

        @Test
        @DisplayName("Xoa tai lieu loi: Tai lieu dang co nguoi muon (BORROWED) thi phai chan lai")
        void deleteDocument_HasActiveLoan_ThrowsException() {
            // B01 dang co phieu muon STATUS_BORROWED trong seedData
            LibraryException ex = assertThrows(LibraryException.class, () -> {
                service.deleteDocument("B01");
            });
            assertTrue(ex.getMessage().contains("đang có độc giả mượn"));
        }
    }

    @Nested
    @DisplayName("Nghiep vu Vung 2: Quan ly Doc gia")
    class MemberTests {

        @Test
        @DisplayName("Them doc gia thanh cong va tim thay dung ma")
        void addMember_Success() throws LibraryException {
            Member newMember = new Member("M99", "20259999", "Le Van C", "0933333333", "c@hust.edu.vn", 3);
            service.addMember(newMember);

            Member found = repository.findMemberById("M99");
            assertNotNull(found);
            assertEquals("Le Van C", found.getFullName());
        }

        @Test
        @DisplayName("Them doc gia loi: Trung ma doc gia thi phai nem ngoai le")
        void addMember_DuplicateId_ThrowsException() {
            // M01 da co trong seedData
            Member duplicateMember = new Member("M01", "20251111", "Trang", "0900000000", "t@hust.edu.vn", 3);

            assertThrows(LibraryException.class, () -> {
                service.addMember(duplicateMember);
            });
        }

        @Test
        @DisplayName("Xoa doc gia loi: Doc gia dang no sach thi chan khong cho xoa")
        void deleteMember_HasActiveLoan_ThrowsException() {
            // M01 dang no sach B01 trong seedData
            assertThrows(LibraryException.class, () -> {
                service.deleteMember("M01");
            });
        }

        @Test
        @DisplayName("Xoa doc gia thanh cong khi doc gia khong no sach")
        void deleteMember_NoActiveLoan_Success() throws LibraryException {
            // Tao mot doc gia moi chua he muon sach
            Member cleanMember = new Member("M90", "20259000", "Tran Clean", "0911111111", "clean@hust.edu.vn", 3);
            repository.saveMember(cleanMember);

            service.deleteMember("M90");
            assertNull(repository.findMemberById("M90"), "Doc gia phai bi xoa khoi he thong");
        }
    }
}