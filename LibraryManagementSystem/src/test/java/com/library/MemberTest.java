package com.library;

import com.library.model.StaffMember;
import com.library.model.StudentMember;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    @Test
    void studentMemberCreation() {
        StudentMember s = new StudentMember("M001", "Alice", "alice@example.com");
        assertEquals("M001", s.getMemberId());
        assertEquals("Alice", s.getName());
        assertEquals("alice@example.com", s.getEmail());
        assertEquals("STUDENT", s.getMemberType());
    }

    @Test
    void staffMemberCreation() {
        StaffMember st = new StaffMember("M002", "Bob", "bob@example.com");
        assertEquals("M002", st.getMemberId());
        assertEquals("Bob", st.getName());
        assertEquals("STAFF", st.getMemberType());
    }

    @Test
    void studentBorrowingLimit() {
        StudentMember s = new StudentMember("M001", "Alice", "alice@example.com");
        assertEquals(3, s.getBorrowingLimit());
    }

    @Test
    void staffBorrowingLimit() {
        StaffMember st = new StaffMember("M002", "Bob", "bob@example.com");
        assertEquals(5, st.getBorrowingLimit());
    }

    @Test
    void studentLoanDuration() {
        StudentMember s = new StudentMember("M001", "Alice", "alice@example.com");
        assertEquals(14, s.getLoanPeriodDays());
    }

    @Test
    void staffLoanDuration() {
        StaffMember st = new StaffMember("M002", "Bob", "bob@example.com");
        assertEquals(30, st.getLoanPeriodDays());
    }

    @Test
    void studentDailyFineRate() {
        StudentMember s = new StudentMember("M001", "Alice", "alice@example.com");
        assertEquals(1.00, s.getDailyFineRate(), 0.001);
    }

    @Test
    void staffDailyFineRate() {
        StaffMember st = new StaffMember("M002", "Bob", "bob@example.com");
        assertEquals(0.50, st.getDailyFineRate(), 0.001);
    }

    @Test
    void memberPolicyPolymorphism() {
        com.library.model.Member student = new StudentMember("M001", "Alice", "alice@example.com");
        com.library.model.Member staff = new StaffMember("M002", "Bob", "bob@example.com");
        assertNotEquals(student.getBorrowingLimit(), staff.getBorrowingLimit());
        assertNotEquals(student.getLoanPeriodDays(), staff.getLoanPeriodDays());
        assertNotEquals(student.getDailyFineRate(), staff.getDailyFineRate());
    }
}
