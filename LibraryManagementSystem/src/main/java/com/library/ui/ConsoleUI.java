package com.library.ui;

import com.library.exception.LibraryException;
import com.library.model.*;
import com.library.service.LibraryService;
import com.library.util.InputValidator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private static final String SEPARATOR = "==================================================";
    private static final String THIN_SEP  = "--------------------------------------------------";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    private final LibraryService service;
    private final InputValidator validator;
    private final Scanner scanner;

    public ConsoleUI(LibraryService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
        this.validator = new InputValidator(scanner);
    }

    public void start() {
        printWelcome();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = validator.readMenuChoice("Enter your choice: ", 1, 9);
            switch (choice) {
                case 1 -> bookManagementMenu();
                case 2 -> memberManagementMenu();
                case 3 -> borrowBookMenu();
                case 4 -> returnBookMenu();
                case 5 -> searchBooksMenu();
                case 6 -> viewActiveLoans();
                case 7 -> viewTransactionHistory();
                case 8 -> viewOverdueFines();
                case 9 -> running = false;
            }
        }
        System.out.println("\nThank you for using the Library Management System. Goodbye!");
    }

    // ─── Menus ─────────────────────────────────────────────────────────────────

    private void printMainMenu() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("         LIBRARY MANAGEMENT SYSTEM");
        System.out.println(SEPARATOR);
        System.out.println("  1. Book Management");
        System.out.println("  2. Member Management");
        System.out.println("  3. Borrow a Book");
        System.out.println("  4. Return a Book");
        System.out.println("  5. Search Books");
        System.out.println("  6. View Active Loans");
        System.out.println("  7. View Transaction History");
        System.out.println("  8. View Overdue Fines");
        System.out.println("  9. Save and Exit");
        System.out.println(SEPARATOR);
    }

    private void bookManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + SEPARATOR);
            System.out.println("           BOOK MANAGEMENT");
            System.out.println(SEPARATOR);
            System.out.println("  1. Add Book");
            System.out.println("  2. Update Book");
            System.out.println("  3. Delete Book");
            System.out.println("  4. View All Books");
            System.out.println("  5. Search Book");
            System.out.println("  6. Back to Main Menu");
            System.out.println(SEPARATOR);
            int choice = validator.readMenuChoice("Enter your choice: ", 1, 6);
            switch (choice) {
                case 1 -> addBook();
                case 2 -> updateBook();
                case 3 -> deleteBook();
                case 4 -> viewAllBooks();
                case 5 -> searchBookMenu();
                case 6 -> back = true;
            }
        }
    }

    private void memberManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + SEPARATOR);
            System.out.println("         MEMBER MANAGEMENT");
            System.out.println(SEPARATOR);
            System.out.println("  1. Register Student Member");
            System.out.println("  2. Register Staff Member");
            System.out.println("  3. Update Member");
            System.out.println("  4. Remove Member");
            System.out.println("  5. View All Members");
            System.out.println("  6. Search Member");
            System.out.println("  7. Back to Main Menu");
            System.out.println(SEPARATOR);
            int choice = validator.readMenuChoice("Enter your choice: ", 1, 7);
            switch (choice) {
                case 1 -> registerMember("STUDENT");
                case 2 -> registerMember("STAFF");
                case 3 -> updateMember();
                case 4 -> removeMember();
                case 5 -> viewAllMembers();
                case 6 -> searchMemberMenu();
                case 7 -> back = true;
            }
        }
    }

    // ─── Book Operations ───────────────────────────────────────────────────────

    private void addBook() {
        System.out.println("\n--- Add New Book ---");
        String id = validator.readRequiredString("Book ID: ");
        String title = validator.readRequiredString("Title: ");
        String author = validator.readRequiredString("Author: ");
        String category = validator.readRequiredString("Category: ");
        int year = validator.readPublicationYear("Publication Year: ");
        try {
            Book book = service.addBook(id, title, author, category, year);
            System.out.println("\n  Book added successfully!");
            printBookDetails(book);
        } catch (LibraryException e) {
            System.out.println("\n  Error: " + e.getMessage());
        }
    }

    private void updateBook() {
        System.out.println("\n--- Update Book ---");
        String id = validator.readRequiredString("Book ID to update: ");
        try {
            Book existing = service.findBookById(id);
            System.out.println("  Current details: " + existing);
            System.out.println("  (Press Enter to keep current value)");
            String title = validator.readOptionalString("New Title [" + existing.getTitle() + "]: ");
            String author = validator.readOptionalString("New Author [" + existing.getAuthor() + "]: ");
            String category = validator.readOptionalString("New Category [" + existing.getCategory() + "]: ");
            String yearStr = validator.readOptionalString("New Publication Year [" + existing.getPublicationYear() + "]: ");
            int year = yearStr.isEmpty() ? 0 : Integer.parseInt(yearStr);
            Book updated = service.updateBook(id, title, author, category, year);
            System.out.println("\n  Book updated successfully!");
            printBookDetails(updated);
        } catch (LibraryException e) {
            System.out.println("\n  Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("\n  Error: Invalid year format.");
        }
    }

    private void deleteBook() {
        System.out.println("\n--- Delete Book ---");
        String id = validator.readRequiredString("Book ID to delete: ");
        try {
            service.findBookById(id);
            System.out.print("  Are you sure you want to delete book '" + id + "'? (yes/no): ");
            String confirm = validator.readLine();
            if ("yes".equalsIgnoreCase(confirm)) {
                service.deleteBook(id);
                System.out.println("  Book '" + id + "' deleted successfully.");
            } else {
                System.out.println("  Deletion cancelled.");
            }
        } catch (LibraryException e) {
            System.out.println("\n  Error: " + e.getMessage());
        }
    }

    private void viewAllBooks() {
        List<Book> books = service.getAllBooks();
        System.out.println("\n--- All Books (" + books.size() + ") ---");
        if (books.isEmpty()) {
            System.out.println("  No books registered.");
            return;
        }
        System.out.printf("  %-8s %-35s %-22s %-15s %-6s %-12s%n",
                "ID", "Title", "Author", "Category", "Year", "Available");
        System.out.println("  " + THIN_SEP + THIN_SEP.substring(0, 30));
        for (Book b : books) {
            System.out.printf("  %-8s %-35s %-22s %-15s %-6d %-12s%n",
                    b.getBookId(),
                    truncate(b.getTitle(), 34),
                    truncate(b.getAuthor(), 21),
                    truncate(b.getCategory(), 14),
                    b.getPublicationYear(),
                    service.isBookAvailable(b.getBookId()) ? "Yes" : "No");
        }
    }

    private void searchBookMenu() {
        System.out.println("\n--- Search Books ---");
        System.out.println("  1. Search by ID");
        System.out.println("  2. Search by Title");
        System.out.println("  3. Search by Author");
        int choice = validator.readMenuChoice("Enter choice: ", 1, 3);
        switch (choice) {
            case 1 -> {
                String id = validator.readRequiredString("Book ID: ");
                try {
                    Book book = service.findBookById(id);
                    printBookDetails(book);
                    System.out.println("  Available: " + (service.isBookAvailable(id) ? "Yes" : "No"));
                } catch (LibraryException e) {
                    System.out.println("  " + e.getMessage());
                }
            }
            case 2 -> {
                String query = validator.readRequiredString("Title contains: ");
                List<Book> results = service.searchBooksByTitle(query);
                printBookList(results, "title '" + query + "'");
            }
            case 3 -> {
                String query = validator.readRequiredString("Author contains: ");
                List<Book> results = service.searchBooksByAuthor(query);
                printBookList(results, "author '" + query + "'");
            }
        }
    }

    // ─── Member Operations ─────────────────────────────────────────────────────

    private void registerMember(String type) {
        System.out.println("\n--- Register " + type.charAt(0) + type.substring(1).toLowerCase() + " Member ---");
        String id = validator.readRequiredString("Member ID: ");
        String name = validator.readRequiredString("Full Name: ");
        String email = validator.readValidEmail("Email: ");
        try {
            Member member = service.registerMember(id, name, email, type);
            System.out.println("\n  Member registered successfully!");
            printMemberDetails(member);
        } catch (LibraryException e) {
            System.out.println("\n  Error: " + e.getMessage());
        }
    }

    private void updateMember() {
        System.out.println("\n--- Update Member ---");
        String id = validator.readRequiredString("Member ID to update: ");
        try {
            Member existing = service.findMemberById(id);
            System.out.println("  Current details: " + existing);
            System.out.println("  (Press Enter to keep current value)");
            String name = validator.readOptionalString("New Name [" + existing.getName() + "]: ");
            String email = validator.readOptionalString("New Email [" + existing.getEmail() + "]: ");
            if (!email.isEmpty() && !new com.library.util.InputValidator(scanner).isValidEmail(email)) {
                System.out.println("  Error: Invalid email format.");
                return;
            }
            Member updated = service.updateMember(id, name, email);
            System.out.println("\n  Member updated successfully!");
            printMemberDetails(updated);
        } catch (LibraryException e) {
            System.out.println("\n  Error: " + e.getMessage());
        }
    }

    private void removeMember() {
        System.out.println("\n--- Remove Member ---");
        String id = validator.readRequiredString("Member ID to remove: ");
        try {
            service.findMemberById(id);
            System.out.print("  Are you sure you want to remove member '" + id + "'? (yes/no): ");
            String confirm = validator.readLine();
            if ("yes".equalsIgnoreCase(confirm)) {
                service.removeMember(id);
                System.out.println("  Member '" + id + "' removed successfully.");
            } else {
                System.out.println("  Removal cancelled.");
            }
        } catch (LibraryException e) {
            System.out.println("\n  Error: " + e.getMessage());
        }
    }

    private void viewAllMembers() {
        List<Member> members = service.getAllMembers();
        System.out.println("\n--- All Members (" + members.size() + ") ---");
        if (members.isEmpty()) {
            System.out.println("  No members registered.");
            return;
        }
        System.out.printf("  %-8s %-25s %-30s %-10s %-6s %-6s%n",
                "ID", "Name", "Email", "Type", "Limit", "Period");
        System.out.println("  " + THIN_SEP + THIN_SEP.substring(0, 40));
        for (Member m : members) {
            System.out.printf("  %-8s %-25s %-30s %-10s %-6d %-6d days%n",
                    m.getMemberId(),
                    truncate(m.getName(), 24),
                    truncate(m.getEmail(), 29),
                    m.getMemberType(),
                    m.getBorrowingLimit(),
                    m.getLoanPeriodDays());
        }
    }

    private void searchMemberMenu() {
        System.out.println("\n--- Search Members ---");
        System.out.println("  1. Search by ID");
        System.out.println("  2. Search by Name");
        int choice = validator.readMenuChoice("Enter choice: ", 1, 2);
        switch (choice) {
            case 1 -> {
                String id = validator.readRequiredString("Member ID: ");
                try {
                    Member m = service.findMemberById(id);
                    printMemberDetails(m);
                } catch (LibraryException e) {
                    System.out.println("  " + e.getMessage());
                }
            }
            case 2 -> {
                String query = validator.readRequiredString("Name contains: ");
                List<Member> results = service.searchMembersByName(query);
                if (results.isEmpty()) {
                    System.out.println("  No members found matching '" + query + "'.");
                } else {
                    results.forEach(this::printMemberDetails);
                }
            }
        }
    }

    // ─── Borrow / Return ────────────────────────────────────────────────────────

    private void borrowBookMenu() {
        System.out.println("\n--- Borrow a Book ---");
        String memberId = validator.readRequiredString("Member ID: ");
        String bookId = validator.readRequiredString("Book ID: ");
        try {
            Loan loan = service.borrowBook(memberId, bookId);
            Member member = service.findMemberById(memberId);
            Book book = service.findBookById(bookId);
            System.out.println("\n  Book borrowed successfully!");
            System.out.println(THIN_SEP);
            System.out.printf("  Loan ID      : %s%n", loan.getLoanId());
            System.out.printf("  Book         : [%s] %s%n", book.getBookId(), book.getTitle());
            System.out.printf("  Member       : [%s] %s (%s)%n", member.getMemberId(), member.getName(), member.getMemberType());
            System.out.printf("  Borrow Date  : %s%n", loan.getBorrowDate().format(DATE_FMT));
            System.out.printf("  Due Date     : %s%n", loan.getDueDate().format(DATE_FMT));
            System.out.println(THIN_SEP);
        } catch (LibraryException e) {
            System.out.println("\n  Error: " + e.getMessage());
        }
    }

    private void returnBookMenu() {
        System.out.println("\n--- Return a Book ---");
        String loanId = validator.readRequiredString("Loan ID: ");
        try {
            Loan loan = service.returnBook(loanId);
            Member member = service.findMemberById(loan.getMemberId());
            Book book = service.findBookById(loan.getBookId());
            long overdueDays = loan.calculateOverdueDays(loan.getReturnDate());
            double fine = loan.calculateFine(member.getDailyFineRate(), loan.getReturnDate());

            System.out.println("\n  Book returned successfully!");
            System.out.println(THIN_SEP);
            System.out.printf("  Loan ID      : %s%n", loan.getLoanId());
            System.out.printf("  Book         : [%s] %s%n", book.getBookId(), book.getTitle());
            System.out.printf("  Member       : [%s] %s (%s)%n", member.getMemberId(), member.getName(), member.getMemberType());
            System.out.printf("  Borrow Date  : %s%n", loan.getBorrowDate().format(DATE_FMT));
            System.out.printf("  Due Date     : %s%n", loan.getDueDate().format(DATE_FMT));
            System.out.printf("  Return Date  : %s%n", loan.getReturnDate().format(DATE_FMT));
            System.out.printf("  Overdue Days : %d%n", overdueDays);
            System.out.printf("  Fine         : €%.2f%n", fine);
            if (fine == 0) {
                System.out.println("  No fine — returned on time.");
            }
            System.out.println(THIN_SEP);
        } catch (LibraryException e) {
            System.out.println("\n  Error: " + e.getMessage());
        }
    }

    // ─── Loans / Transactions / Fines ──────────────────────────────────────────

    private void viewActiveLoans() {
        List<Loan> activeLoans = service.getActiveLoans();
        System.out.println("\n--- Active Loans (" + activeLoans.size() + ") ---");
        if (activeLoans.isEmpty()) {
            System.out.println("  No active loans.");
            return;
        }
        System.out.printf("  %-8s %-8s %-8s %-14s %-14s %-10s%n",
                "Loan ID", "Book ID", "Member", "Borrow Date", "Due Date", "Status");
        System.out.println("  " + THIN_SEP + THIN_SEP.substring(0, 20));
        LocalDate today = LocalDate.now();
        for (Loan l : activeLoans) {
            String status = l.isOverdue(today) ? "OVERDUE" : "Active";
            System.out.printf("  %-8s %-8s %-8s %-14s %-14s %-10s%n",
                    l.getLoanId(), l.getBookId(), l.getMemberId(),
                    l.getBorrowDate().format(DATE_FMT),
                    l.getDueDate().format(DATE_FMT),
                    status);
        }
    }

    private void viewTransactionHistory() {
        System.out.println("\n--- Transaction History ---");
        System.out.println("  1. All Transactions");
        System.out.println("  2. By Book ID");
        System.out.println("  3. By Member ID");
        int choice = validator.readMenuChoice("Enter choice: ", 1, 3);
        List<Loan> results;
        switch (choice) {
            case 2 -> {
                String bookId = validator.readRequiredString("Book ID: ");
                results = service.getTransactionsByBook(bookId);
            }
            case 3 -> {
                String memberId = validator.readRequiredString("Member ID: ");
                results = service.getTransactionsByMember(memberId);
            }
            default -> results = service.getTransactionHistory();
        }
        printLoanTable(results);
    }

    private void viewOverdueFines() {
        List<Loan> overdueLoans = service.getOverdueLoans();
        System.out.println("\n--- Overdue Fines ---");
        if (overdueLoans.isEmpty()) {
            System.out.println("  No overdue loans.");
            return;
        }
        LocalDate today = LocalDate.now();
        System.out.printf("  %-8s %-8s %-8s %-14s %-10s %-12s%n",
                "Loan ID", "Book ID", "Member", "Due Date", "Overdue", "Fine (€)");
        System.out.println("  " + THIN_SEP + THIN_SEP.substring(0, 20));
        for (Loan l : overdueLoans) {
            try {
                Member member = service.findMemberById(l.getMemberId());
                long days = l.calculateOverdueDays(today);
                double fine = l.calculateFine(member.getDailyFineRate(), today);
                System.out.printf("  %-8s %-8s %-8s %-14s %-10d €%.2f%n",
                        l.getLoanId(), l.getBookId(), l.getMemberId(),
                        l.getDueDate().format(DATE_FMT), days, fine);
            } catch (LibraryException e) {
                System.out.printf("  %-8s %-8s %-8s %-14s %-10s %s%n",
                        l.getLoanId(), l.getBookId(), l.getMemberId(),
                        l.getDueDate().format(DATE_FMT), "?", "(member not found)");
            }
        }
        double total = service.getOutstandingFines();
        System.out.println("  " + THIN_SEP);
        System.out.printf("  Total Outstanding Fines: €%.2f%n", total);
    }

    private void searchBooksMenu() {
        searchBookMenu();
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private void printBookDetails(Book book) {
        System.out.println("  " + THIN_SEP);
        System.out.printf("  ID       : %s%n", book.getBookId());
        System.out.printf("  Title    : %s%n", book.getTitle());
        System.out.printf("  Author   : %s%n", book.getAuthor());
        System.out.printf("  Category : %s%n", book.getCategory());
        System.out.printf("  Year     : %d%n", book.getPublicationYear());
        System.out.println("  " + THIN_SEP);
    }

    private void printMemberDetails(Member m) {
        System.out.println("  " + THIN_SEP);
        System.out.printf("  ID             : %s%n", m.getMemberId());
        System.out.printf("  Name           : %s%n", m.getName());
        System.out.printf("  Email          : %s%n", m.getEmail());
        System.out.printf("  Type           : %s%n", m.getMemberType());
        System.out.printf("  Borrowing Limit: %d books%n", m.getBorrowingLimit());
        System.out.printf("  Loan Period    : %d days%n", m.getLoanPeriodDays());
        System.out.printf("  Daily Fine Rate: €%.2f%n", m.getDailyFineRate());
        System.out.println("  " + THIN_SEP);
    }

    private void printBookList(List<Book> books, String context) {
        if (books.isEmpty()) {
            System.out.println("  No books found matching " + context + ".");
            return;
        }
        System.out.println("  Found " + books.size() + " book(s) matching " + context + ":");
        books.forEach(this::printBookDetails);
    }

    private void printLoanTable(List<Loan> loans) {
        if (loans.isEmpty()) {
            System.out.println("  No transactions found.");
            return;
        }
        System.out.printf("%n  %-8s %-8s %-8s %-14s %-14s %-14s %-10s%n",
                "Loan ID", "Book", "Member", "Borrow Date", "Due Date", "Return Date", "Status");
        System.out.println("  " + THIN_SEP + THIN_SEP.substring(0, 30));
        for (Loan l : loans) {
            System.out.printf("  %-8s %-8s %-8s %-14s %-14s %-14s %-10s%n",
                    l.getLoanId(), l.getBookId(), l.getMemberId(),
                    l.getBorrowDate().format(DATE_FMT),
                    l.getDueDate().format(DATE_FMT),
                    l.getReturnDate() != null ? l.getReturnDate().format(DATE_FMT) : "---",
                    l.getStatus());
        }
    }

    private void printWelcome() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("    Welcome to the Library Management System");
        System.out.println(SEPARATOR);
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
