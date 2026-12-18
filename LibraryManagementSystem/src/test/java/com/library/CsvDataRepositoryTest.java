package com.library;

import com.library.model.*;
import com.library.repository.CsvDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvDataRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvDataRepository repository;

    @BeforeEach
    void setUp() {
        repository = new CsvDataRepository(tempDir.toString());
    }

    @Test
    void createsMissingFiles() {
        List<Book> books = repository.loadBooks();
        List<Member> members = repository.loadMembers();
        List<Loan> loans = repository.loadLoans();
        assertNotNull(books);
        assertNotNull(members);
        assertNotNull(loans);
    }

    @Test
    void loadValidBooksFromEmpty() {
        List<Book> books = repository.loadBooks();
        assertTrue(books.isEmpty());
    }

    @Test
    void saveAndReloadBooks() {
        List<Book> books = List.of(new Book("B001", "Clean Code", "Robert Martin", "Programming", 2008));
        repository.saveBooks(books);
        List<Book> loaded = repository.loadBooks();
        assertEquals(1, loaded.size());
        assertEquals("B001", loaded.get(0).getBookId());
        assertEquals("Clean Code", loaded.get(0).getTitle());
    }

    @Test
    void saveAndReloadMembers() {
        List<Member> members = List.of(
                new StudentMember("M001", "Alice", "alice@example.com"),
                new StaffMember("M002", "Bob", "bob@example.com")
        );
        repository.saveMembers(members);
        List<Member> loaded = repository.loadMembers();
        assertEquals(2, loaded.size());
        assertInstanceOf(StudentMember.class, loaded.get(0));
        assertInstanceOf(StaffMember.class, loaded.get(1));
    }

    @Test
    void preserveMemberSubclasses() {
        List<Member> members = List.of(
                new StudentMember("M001", "Alice", "alice@example.com"),
                new StaffMember("M002", "Bob", "bob@example.com")
        );
        repository.saveMembers(members);
        List<Member> loaded = repository.loadMembers();
        assertEquals("STUDENT", loaded.get(0).getMemberType());
        assertEquals("STAFF", loaded.get(1).getMemberType());
        assertEquals(3, loaded.get(0).getBorrowingLimit());
        assertEquals(5, loaded.get(1).getBorrowingLimit());
    }

    @Test
    void saveAndReloadLoans() {
        LocalDate borrow = LocalDate.of(2026, 11, 1);
        LocalDate due = LocalDate.of(2026, 11, 15);
        List<Loan> loans = List.of(new Loan("L001", "B001", "M001", borrow, due, null));
        repository.saveLoans(loans);
        List<Loan> loaded = repository.loadLoans();
        assertEquals(1, loaded.size());
        assertEquals("L001", loaded.get(0).getLoanId());
        assertNull(loaded.get(0).getReturnDate());
        assertTrue(loaded.get(0).isActive());
    }

    @Test
    void handleEmptyFiles() {
        List<Book> books = repository.loadBooks();
        assertTrue(books.isEmpty());
        List<Member> members = repository.loadMembers();
        assertTrue(members.isEmpty());
        List<Loan> loans = repository.loadLoans();
        assertTrue(loans.isEmpty());
    }

    @Test
    void handleSpecialCharactersInCsvValues() {
        List<Book> books = List.of(
                new Book("B001", "Title, with comma", "Author \"Quoted\"", "Category", 2020)
        );
        repository.saveBooks(books);
        List<Book> loaded = repository.loadBooks();
        assertEquals(1, loaded.size());
        assertEquals("Title, with comma", loaded.get(0).getTitle());
        assertEquals("Author \"Quoted\"", loaded.get(0).getAuthor());
    }

    @Test
    void parseCsvLineBasic() {
        String[] result = repository.parseCsvLine("a,b,c");
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    @Test
    void parseCsvLineWithQuotes() {
        String[] result = repository.parseCsvLine("\"hello, world\",normal,\"quoted\"");
        assertEquals("hello, world", result[0]);
        assertEquals("normal", result[1]);
        assertEquals("quoted", result[2]);
    }

    @Test
    void parseCsvLineWithEscapedQuotes() {
        String[] result = repository.parseCsvLine("\"say \"\"hello\"\"\",world");
        assertEquals("say \"hello\"", result[0]);
        assertEquals("world", result[1]);
    }
}
