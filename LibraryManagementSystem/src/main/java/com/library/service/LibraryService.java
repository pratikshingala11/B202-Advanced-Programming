package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.*;
import com.library.repository.DataRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class LibraryService {

    private final DataRepository repository;
    private final List<Book> books;
    private final List<Member> members;
    private final List<Loan> loans;
    private final Map<String, Book> bookIndex;
    private final Map<String, Member> memberIndex;
    private final Map<String, Loan> loanIndex;

    public LibraryService(DataRepository repository) {
        this.repository = repository;
        this.books = new ArrayList<>(repository.loadBooks());
        this.members = new ArrayList<>(repository.loadMembers());
        this.loans = new ArrayList<>(repository.loadLoans());
        this.bookIndex = new HashMap<>();
        this.memberIndex = new HashMap<>();
        this.loanIndex = new HashMap<>();
        books.forEach(b -> bookIndex.put(b.getBookId(), b));
        members.forEach(m -> memberIndex.put(m.getMemberId(), m));
        loans.forEach(l -> loanIndex.put(l.getLoanId(), l));
    }

    // ─── Book Operations ──────────────────────────────────────────────────────

    public Book addBook(String bookId, String title, String author, String category, int publicationYear) {
        if (bookId == null || bookId.isBlank()) throw new LibraryException("Book ID cannot be empty.");
        if (title == null || title.isBlank()) throw new LibraryException("Title cannot be empty.");
        if (author == null || author.isBlank()) throw new LibraryException("Author cannot be empty.");
        if (category == null || category.isBlank()) throw new LibraryException("Category cannot be empty.");
        if (publicationYear < 1 || publicationYear > LocalDate.now().getYear() + 1)
            throw new LibraryException("Publication year is invalid.");
        if (bookIndex.containsKey(bookId))
            throw new LibraryException("A book with ID '" + bookId + "' already exists.");

        Book book = new Book(bookId.trim(), title.trim(), author.trim(), category.trim(), publicationYear);
        books.add(book);
        bookIndex.put(book.getBookId(), book);
        repository.saveBooks(books);
        return book;
    }

    public Book updateBook(String bookId, String title, String author, String category, int publicationYear) {
        Book book = findBookById(bookId);
        if (title != null && !title.isBlank()) book.setTitle(title.trim());
        if (author != null && !author.isBlank()) book.setAuthor(author.trim());
        if (category != null && !category.isBlank()) book.setCategory(category.trim());
        if (publicationYear > 0) book.setPublicationYear(publicationYear);
        repository.saveBooks(books);
        return book;
    }

    public void deleteBook(String bookId) {
        Book book = findBookById(bookId);
        boolean hasActiveLoan = loans.stream()
                .anyMatch(l -> l.getBookId().equals(bookId) && l.isActive());
        if (hasActiveLoan)
            throw new LibraryException("Cannot delete book '" + bookId + "': it has an active loan.");
        books.remove(book);
        bookIndex.remove(bookId);
        repository.saveBooks(books);
    }

    public Book findBookById(String bookId) {
        Book book = bookIndex.get(bookId);
        if (book == null) throw new LibraryException("Book not found with ID: " + bookId);
        return book;
    }

    public List<Book> searchBooksByTitle(String titleQuery) {
        String query = titleQuery.toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    public List<Book> searchBooksByAuthor(String authorQuery) {
        String query = authorQuery.toLowerCase();
        return books.stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    public boolean isBookAvailable(String bookId) {
        return loans.stream().noneMatch(l -> l.getBookId().equals(bookId) && l.isActive());
    }

    // ─── Member Operations ────────────────────────────────────────────────────

    public Member registerMember(String memberId, String name, String email, String memberType) {
        if (memberId == null || memberId.isBlank()) throw new LibraryException("Member ID cannot be empty.");
        if (name == null || name.isBlank()) throw new LibraryException("Name cannot be empty.");
        if (email == null || email.isBlank()) throw new LibraryException("Email cannot be empty.");
        if (memberIndex.containsKey(memberId))
            throw new LibraryException("A member with ID '" + memberId + "' already exists.");
        boolean emailTaken = members.stream()
                .anyMatch(m -> m.getEmail().equalsIgnoreCase(email.trim()));
        if (emailTaken)
            throw new LibraryException("Email '" + email + "' is already registered.");

        Member member = switch (memberType.toUpperCase()) {
            case "STUDENT" -> new StudentMember(memberId.trim(), name.trim(), email.trim());
            case "STAFF" -> new StaffMember(memberId.trim(), name.trim(), email.trim());
            default -> throw new LibraryException("Invalid member type. Use STUDENT or STAFF.");
        };
        members.add(member);
        memberIndex.put(member.getMemberId(), member);
        repository.saveMembers(members);
        return member;
    }

    public Member updateMember(String memberId, String name, String email) {
        Member member = findMemberById(memberId);
        if (name != null && !name.isBlank()) member.setName(name.trim());
        if (email != null && !email.isBlank()) {
            boolean emailTaken = members.stream()
                    .filter(m -> !m.getMemberId().equals(memberId))
                    .anyMatch(m -> m.getEmail().equalsIgnoreCase(email.trim()));
            if (emailTaken)
                throw new LibraryException("Email '" + email + "' is already in use by another member.");
            member.setEmail(email.trim());
        }
        repository.saveMembers(members);
        return member;
    }

    public void removeMember(String memberId) {
        Member member = findMemberById(memberId);
        boolean hasActiveLoan = loans.stream()
                .anyMatch(l -> l.getMemberId().equals(memberId) && l.isActive());
        if (hasActiveLoan)
            throw new LibraryException("Cannot remove member '" + memberId + "': they have active loans.");
        members.remove(member);
        memberIndex.remove(memberId);
        repository.saveMembers(members);
    }

    public Member findMemberById(String memberId) {
        Member member = memberIndex.get(memberId);
        if (member == null) throw new LibraryException("Member not found with ID: " + memberId);
        return member;
    }

    public List<Member> searchMembersByName(String nameQuery) {
        String query = nameQuery.toLowerCase();
        return members.stream()
                .filter(m -> m.getName().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    public List<Member> getAllMembers() {
        return Collections.unmodifiableList(members);
    }

    // ─── Borrowing Operations ─────────────────────────────────────────────────

    public Loan borrowBook(String memberId, String bookId) {
        Member member = findMemberById(memberId);
        findBookById(bookId);

        validateBorrowingEligibility(member, bookId);

        String loanId = generateLoanId();
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(member.getLoanPeriodDays());

        Loan loan = new Loan(loanId, bookId, memberId, borrowDate, dueDate, null);
        loans.add(loan);
        loanIndex.put(loanId, loan);
        repository.saveLoans(loans);
        return loan;
    }

    public void validateBorrowingEligibility(Member member, String bookId) {
        if (!isBookAvailable(bookId))
            throw new LibraryException("Book '" + bookId + "' is not available for borrowing.");

        long activeLoansCount = loans.stream()
                .filter(l -> l.getMemberId().equals(member.getMemberId()) && l.isActive())
                .count();
        if (activeLoansCount >= member.getBorrowingLimit())
            throw new LibraryException("Member '" + member.getMemberId() + "' has reached their borrowing limit of "
                    + member.getBorrowingLimit() + " books.");

        boolean alreadyBorrowedByMember = loans.stream()
                .anyMatch(l -> l.getMemberId().equals(member.getMemberId())
                        && l.getBookId().equals(bookId)
                        && l.isActive());
        if (alreadyBorrowedByMember)
            throw new LibraryException("Member '" + member.getMemberId()
                    + "' already has an active loan for book '" + bookId + "'.");
    }

    public List<Loan> getActiveLoans() {
        return loans.stream().filter(Loan::isActive).collect(Collectors.toList());
    }

    // ─── Return Operations ────────────────────────────────────────────────────

    public Loan returnBook(String loanId) {
        Loan loan = findLoanById(loanId);
        if (!loan.isActive())
            throw new LibraryException("Loan '" + loanId + "' has already been returned.");

        loan.setReturnDate(LocalDate.now());
        repository.saveLoans(loans);
        return loan;
    }

    public double calculateFine(String loanId) {
        Loan loan = findLoanById(loanId);
        Member member = findMemberById(loan.getMemberId());
        return loan.calculateFine(member.getDailyFineRate(), LocalDate.now());
    }

    private Loan findLoanById(String loanId) {
        Loan loan = loanIndex.get(loanId);
        if (loan == null) throw new LibraryException("Loan not found with ID: " + loanId);
        return loan;
    }

    // ─── Transaction Operations ───────────────────────────────────────────────

    public List<Loan> getTransactionHistory() {
        return Collections.unmodifiableList(loans);
    }

    public List<Loan> getTransactionsByMember(String memberId) {
        return loans.stream()
                .filter(l -> l.getMemberId().equals(memberId))
                .collect(Collectors.toList());
    }

    public List<Loan> getTransactionsByBook(String bookId) {
        return loans.stream()
                .filter(l -> l.getBookId().equals(bookId))
                .collect(Collectors.toList());
    }

    public List<Loan> getOverdueLoans() {
        LocalDate today = LocalDate.now();
        return loans.stream()
                .filter(l -> l.isOverdue(today))
                .collect(Collectors.toList());
    }

    public double getOutstandingFines() {
        LocalDate today = LocalDate.now();
        return loans.stream()
                .filter(Loan::isActive)
                .mapToDouble(loan -> {
                    try {
                        Member member = memberIndex.get(loan.getMemberId());
                        if (member == null) return 0;
                        return loan.calculateFine(member.getDailyFineRate(), today);
                    } catch (Exception e) {
                        return 0;
                    }
                })
                .sum();
    }

    private String generateLoanId() {
        int max = loans.stream()
                .map(Loan::getLoanId)
                .filter(id -> id.startsWith("L"))
                .mapToInt(id -> {
                    try { return Integer.parseInt(id.substring(1)); } catch (NumberFormatException e) { return 0; }
                })
                .max().orElse(0);
        return String.format("L%03d", max + 1);
    }
}
