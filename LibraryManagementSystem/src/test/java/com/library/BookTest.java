package com.library;

import com.library.exception.LibraryException;
import com.library.model.Book;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void validBookCreation() {
        Book book = new Book("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        assertEquals("B001", book.getBookId());
        assertEquals("Clean Code", book.getTitle());
        assertEquals("Robert Martin", book.getAuthor());
        assertEquals("Programming", book.getCategory());
        assertEquals(2008, book.getPublicationYear());
    }

    @Test
    void bookToStringContainsKeyInfo() {
        Book book = new Book("B001", "Clean Code", "Robert Martin", "Programming", 2008);
        String s = book.toString();
        assertTrue(s.contains("B001"));
        assertTrue(s.contains("Clean Code"));
    }

    @Test
    void bookSettersWork() {
        Book book = new Book("B002", "Old Title", "Old Author", "Fiction", 2000);
        book.setTitle("New Title");
        book.setAuthor("New Author");
        book.setCategory("Science");
        book.setPublicationYear(2020);
        assertEquals("New Title", book.getTitle());
        assertEquals("New Author", book.getAuthor());
        assertEquals("Science", book.getCategory());
        assertEquals(2020, book.getPublicationYear());
    }
}
