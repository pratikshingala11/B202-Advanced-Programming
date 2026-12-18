package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {

    private String loanId;
    private String bookId;
    private String memberId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(String loanId, String bookId, String memberId,
                LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate) {
        this.loanId = loanId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public String getLoanId() { return loanId; }
    public String getBookId() { return bookId; }
    public String getMemberId() { return memberId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public boolean isActive() {
        return returnDate == null;
    }

    public boolean isOverdue(LocalDate asOf) {
        return isActive() && asOf.isAfter(dueDate);
    }

    public long calculateOverdueDays(LocalDate asOf) {
        if (!isActive()) {
            long days = ChronoUnit.DAYS.between(dueDate, returnDate);
            return Math.max(0, days);
        }
        long days = ChronoUnit.DAYS.between(dueDate, asOf);
        return Math.max(0, days);
    }

    public double calculateFine(double dailyFineRate, LocalDate asOf) {
        return calculateOverdueDays(asOf) * dailyFineRate;
    }

    public String getStatus() {
        return isActive() ? "ACTIVE" : "RETURNED";
    }

    @Override
    public String toString() {
        return String.format("Loan[ID=%s, Book=%s, Member=%s, Borrow=%s, Due=%s, Return=%s, Status=%s]",
                loanId, bookId, memberId, borrowDate, dueDate,
                returnDate != null ? returnDate : "N/A", getStatus());
    }
}
