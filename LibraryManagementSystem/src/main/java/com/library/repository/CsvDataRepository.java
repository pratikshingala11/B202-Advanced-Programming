package com.library.repository;

import com.library.exception.LibraryException;
import com.library.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CsvDataRepository implements DataRepository {

    private static final String BOOKS_HEADER = "bookId,title,author,category,publicationYear";
    private static final String MEMBERS_HEADER = "memberId,name,email,memberType";
    private static final String LOANS_HEADER = "loanId,bookId,memberId,borrowDate,dueDate,returnDate";

    private final Path dataDirectory;
    private final Path booksFile;
    private final Path membersFile;
    private final Path loansFile;

    public CsvDataRepository(String dataDirectoryPath) {
        this.dataDirectory = Paths.get(dataDirectoryPath);
        this.booksFile = dataDirectory.resolve("books.csv");
        this.membersFile = dataDirectory.resolve("members.csv");
        this.loansFile = dataDirectory.resolve("loans.csv");
        initializeDataDirectory();
    }

    private void initializeDataDirectory() {
        try {
            Files.createDirectories(dataDirectory);
            ensureFileExists(booksFile, BOOKS_HEADER);
            ensureFileExists(membersFile, MEMBERS_HEADER);
            ensureFileExists(loansFile, LOANS_HEADER);
        } catch (IOException e) {
            throw new LibraryException("Failed to initialize data directory: " + e.getMessage(), e);
        }
    }

    private void ensureFileExists(Path file, String header) throws IOException {
        if (!Files.exists(file)) {
            Files.writeString(file, header + System.lineSeparator(), StandardCharsets.UTF_8);
        }
    }

    @Override
    public List<Book> loadBooks() {
        List<Book> books = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(booksFile, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                try {
                    String[] parts = parseCsvLine(line);
                    if (parts.length < 5) continue;
                    int year = Integer.parseInt(parts[4].trim());
                    books.add(new Book(parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim(), year));
                } catch (Exception e) {
                    System.err.println("Skipping malformed book record: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read books file: " + e.getMessage());
        }
        return books;
    }

    @Override
    public List<Member> loadMembers() {
        List<Member> members = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(membersFile, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                try {
                    String[] parts = parseCsvLine(line);
                    if (parts.length < 4) continue;
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String email = parts[2].trim();
                    String type = parts[3].trim();
                    Member member = switch (type.toUpperCase()) {
                        case "STUDENT" -> new StudentMember(id, name, email);
                        case "STAFF" -> new StaffMember(id, name, email);
                        default -> throw new IllegalArgumentException("Unknown member type: " + type);
                    };
                    members.add(member);
                } catch (Exception e) {
                    System.err.println("Skipping malformed member record: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read members file: " + e.getMessage());
        }
        return members;
    }

    @Override
    public List<Loan> loadLoans() {
        List<Loan> loans = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(loansFile, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                try {
                    String[] parts = parseCsvLine(line);
                    if (parts.length < 5) continue;
                    LocalDate borrowDate = LocalDate.parse(parts[3].trim());
                    LocalDate dueDate = LocalDate.parse(parts[4].trim());
                    LocalDate returnDate = null;
                    if (parts.length >= 6 && !parts[5].trim().isEmpty()) {
                        returnDate = LocalDate.parse(parts[5].trim());
                    }
                    loans.add(new Loan(parts[0].trim(), parts[1].trim(), parts[2].trim(),
                            borrowDate, dueDate, returnDate));
                } catch (Exception e) {
                    System.err.println("Skipping malformed loan record: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read loans file: " + e.getMessage());
        }
        return loans;
    }

    @Override
    public void saveBooks(List<Book> books) {
        List<String> lines = new ArrayList<>();
        lines.add(BOOKS_HEADER);
        for (Book b : books) {
            lines.add(String.join(",",
                    escapeCsv(b.getBookId()),
                    escapeCsv(b.getTitle()),
                    escapeCsv(b.getAuthor()),
                    escapeCsv(b.getCategory()),
                    String.valueOf(b.getPublicationYear())));
        }
        writeFileAtomically(booksFile, lines);
    }

    @Override
    public void saveMembers(List<Member> members) {
        List<String> lines = new ArrayList<>();
        lines.add(MEMBERS_HEADER);
        for (Member m : members) {
            lines.add(String.join(",",
                    escapeCsv(m.getMemberId()),
                    escapeCsv(m.getName()),
                    escapeCsv(m.getEmail()),
                    escapeCsv(m.getMemberType())));
        }
        writeFileAtomically(membersFile, lines);
    }

    @Override
    public void saveLoans(List<Loan> loans) {
        List<String> lines = new ArrayList<>();
        lines.add(LOANS_HEADER);
        for (Loan l : loans) {
            lines.add(String.join(",",
                    escapeCsv(l.getLoanId()),
                    escapeCsv(l.getBookId()),
                    escapeCsv(l.getMemberId()),
                    l.getBorrowDate().toString(),
                    l.getDueDate().toString(),
                    l.getReturnDate() != null ? l.getReturnDate().toString() : ""));
        }
        writeFileAtomically(loansFile, lines);
    }

    private void writeFileAtomically(Path target, List<String> lines) {
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new LibraryException("Failed to save file: " + target.getFileName(), ex);
            }
        } catch (IOException e) {
            throw new LibraryException("Failed to save file: " + target.getFileName(), e);
        } finally {
            try { Files.deleteIfExists(temp); } catch (IOException ignored) {}
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString());
                    current = new StringBuilder();
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
