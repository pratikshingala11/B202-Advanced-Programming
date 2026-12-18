package com.library.repository;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;

import java.util.List;

public interface DataRepository {

    List<Book> loadBooks();
    List<Member> loadMembers();
    List<Loan> loadLoans();

    void saveBooks(List<Book> books);
    void saveMembers(List<Member> members);
    void saveLoans(List<Loan> loans);
}
