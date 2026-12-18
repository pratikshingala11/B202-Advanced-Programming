package com.library;

import com.library.model.Loan;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    @Test
    void dueDateCalculation() {
        LocalDate borrow = LocalDate.of(2026, 11, 1);
        LocalDate due = borrow.plusDays(14);
        Loan loan = new Loan("L001", "B001", "M001", borrow, due, null);
        assertEquals(LocalDate.of(2026, 11, 15), loan.getDueDate());
    }

    @Test
    void activeLoanDetection() {
        Loan loan = new Loan("L001", "B001", "M001",
                LocalDate.now(), LocalDate.now().plusDays(14), null);
        assertTrue(loan.isActive());
    }

    @Test
    void returnedLoanDetection() {
        Loan loan = new Loan("L001", "B001", "M001",
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(4),
                LocalDate.now());
        assertFalse(loan.isActive());
    }

    @Test
    void overdueDayCalculationOnReturn() {
        LocalDate borrow = LocalDate.of(2026, 11, 1);
        LocalDate due = LocalDate.of(2026, 11, 15);
        LocalDate ret = LocalDate.of(2026, 11, 18);
        Loan loan = new Loan("L001", "B001", "M001", borrow, due, ret);
        assertEquals(3, loan.calculateOverdueDays(ret));
    }

    @Test
    void fineCalculationStudent() {
        LocalDate due = LocalDate.of(2026, 12, 14);
        LocalDate ret = LocalDate.of(2026, 12, 17);
        Loan loan = new Loan("L001", "B001", "M001",
                due.minusDays(14), due, ret);
        double fine = loan.calculateFine(1.00, ret);
        assertEquals(3.00, fine, 0.001);
    }

    @Test
    void fineCalculationStaff() {
        LocalDate due = LocalDate.of(2026, 12, 2);
        LocalDate ret = LocalDate.of(2026, 12, 5);
        Loan loan = new Loan("L001", "B001", "M002",
                due.minusDays(30), due, ret);
        double fine = loan.calculateFine(0.50, ret);
        assertEquals(1.50, fine, 0.001);
    }

    @Test
    void zeroFineWhenReturnedOnTime() {
        LocalDate due = LocalDate.now().plusDays(5);
        Loan loan = new Loan("L001", "B001", "M001",
                LocalDate.now().minusDays(9), due, due);
        assertEquals(0.0, loan.calculateFine(1.00, due), 0.001);
    }

    @Test
    void zeroFineWhenReturnedEarly() {
        LocalDate due = LocalDate.now().plusDays(5);
        LocalDate returnDate = due.minusDays(2);
        Loan loan = new Loan("L001", "B001", "M001",
                LocalDate.now().minusDays(7), due, returnDate);
        assertEquals(0.0, loan.calculateFine(1.00, returnDate), 0.001);
    }

    @Test
    void loanStatusActive() {
        Loan loan = new Loan("L001", "B001", "M001",
                LocalDate.now(), LocalDate.now().plusDays(14), null);
        assertEquals("ACTIVE", loan.getStatus());
    }

    @Test
    void loanStatusReturned() {
        Loan loan = new Loan("L001", "B001", "M001",
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(4),
                LocalDate.now());
        assertEquals("RETURNED", loan.getStatus());
    }
}
