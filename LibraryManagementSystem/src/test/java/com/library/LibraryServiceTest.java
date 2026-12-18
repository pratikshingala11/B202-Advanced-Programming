package com.library;

import com.library.exception.LibraryException;
import com.library.model.*;
import com.library.repository.DataRepository;
import com.library.service.LibraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {

    private LibraryService service;

    @BeforeEach
    void setUp() {
        DataRepository repo = new InMemoryRepository();
        service = new LibraryService(repo);
    }

    // ─── Book Tests ───────────────────────────────────────────────────────────

    @Test
    void successfulBookRegistration() {
        Book book = service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        assertNotNull(book);
        assertEquals("B001", book.getBookId());
    }

    @Test
    void duplicateBookIdRejection() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        assertThrows(LibraryException.class,
                () -> service.addBook("B001", "Another Book", "Author", "Fiction", 2010));
    }

    @Test
    void bookSearch() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        Book found = service.findBookById("B001");
        assertEquals("Clean Code", found.getTitle());
    }

    @Test
    void bookNotFoundThrows() {
        assertThrows(LibraryException.class, () -> service.findBookById("INVALID"));
    }

    @Test
    void bookDeletionWithActiveLoanFails() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        service.borrowBook("M001", "B001");
        assertThrows(LibraryException.class, () -> service.deleteBook("B001"));
    }

    @Test
    void bookDeletionSucceedsAfterReturn() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        Loan loan = service.borrowBook("M001", "B001");
        service.returnBook(loan.getLoanId());
        assertDoesNotThrow(() -> service.deleteBook("B001"));
    }

    // ─── Member Tests ─────────────────────────────────────────────────────────

    @Test
    void successfulMemberRegistration() {
        Member m = service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        assertNotNull(m);
        assertInstanceOf(StudentMember.class, m);
    }

    @Test
    void staffMemberRegistration() {
        Member m = service.registerMember("M002", "Bob", "bob@example.com", "STAFF");
        assertInstanceOf(StaffMember.class, m);
    }

    @Test
    void duplicateMemberRejection() {
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        assertThrows(LibraryException.class,
                () -> service.registerMember("M001", "Alice2", "alice2@example.com", "STUDENT"));
    }

    @Test
    void memberDeletionWithActiveLoanFails() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        service.borrowBook("M001", "B001");
        assertThrows(LibraryException.class, () -> service.removeMember("M001"));
    }

    @Test
    void memberDeletionSucceedsWhenNoActiveLoans() {
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        assertDoesNotThrow(() -> service.removeMember("M001"));
    }

    // ─── Borrowing Tests ──────────────────────────────────────────────────────

    @Test
    void successfulBorrowing() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        Loan loan = service.borrowBook("M001", "B001");
        assertNotNull(loan);
        assertTrue(loan.isActive());
        assertFalse(service.isBookAvailable("B001"));
    }

    @Test
    void rejectionOfUnavailableBook() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        service.registerMember("M002", "Bob", "bob@example.com", "STUDENT");
        service.borrowBook("M001", "B001");
        assertThrows(LibraryException.class, () -> service.borrowBook("M002", "B001"));
    }

    @Test
    void rejectionOfUnknownMember() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        assertThrows(LibraryException.class, () -> service.borrowBook("INVALID", "B001"));
    }

    @Test
    void rejectionOfUnknownBook() {
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        assertThrows(LibraryException.class, () -> service.borrowBook("M001", "INVALID"));
    }

    @Test
    void borrowingLimitEnforcement() {
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        for (int i = 1; i <= 3; i++) {
            service.addBook("B00" + i, "Book " + i, "Author", "Cat", 2020);
            service.borrowBook("M001", "B00" + i);
        }
        service.addBook("B004", "Book 4", "Author", "Cat", 2020);
        assertThrows(LibraryException.class, () -> service.borrowBook("M001", "B004"));
    }

    @Test
    void successfulReturn() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        Loan loan = service.borrowBook("M001", "B001");
        Loan returned = service.returnBook(loan.getLoanId());
        assertFalse(returned.isActive());
        assertTrue(service.isBookAvailable("B001"));
    }

    @Test
    void duplicateReturnRejection() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        Loan loan = service.borrowBook("M001", "B001");
        service.returnBook(loan.getLoanId());
        assertThrows(LibraryException.class, () -> service.returnBook(loan.getLoanId()));
    }

    @Test
    void transactionHistoryPreservation() {
        service.addBook("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        service.registerMember("M001", "Alice", "alice@example.com", "STUDENT");
        Loan loan = service.borrowBook("M001", "B001");
        service.returnBook(loan.getLoanId());

        service.removeMember("M001");
        service.deleteBook("B001");

        List<Loan> history = service.getTransactionHistory();
        assertFalse(history.isEmpty());
        assertEquals(loan.getLoanId(), history.get(0).getLoanId());
    }

    // ─── Minimal in-memory repository ─────────────────────────────────────────

    static class InMemoryRepository implements DataRepository {
        private List<Book> books = new ArrayList<>();
        private List<Member> members = new ArrayList<>();
        private List<Loan> loans = new ArrayList<>();

        @Override public List<Book> loadBooks() { return new ArrayList<>(books); }
        @Override public List<Member> loadMembers() { return new ArrayList<>(members); }
        @Override public List<Loan> loadLoans() { return new ArrayList<>(loans); }
        @Override public void saveBooks(List<Book> b) { this.books = new ArrayList<>(b); }
        @Override public void saveMembers(List<Member> m) { this.members = new ArrayList<>(m); }
        @Override public void saveLoans(List<Loan> l) { this.loans = new ArrayList<>(l); }
    }
}
