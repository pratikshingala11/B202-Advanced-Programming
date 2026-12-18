package com.library.model;

public class StudentMember extends Member {

    private static final int BORROWING_LIMIT = 3;
    private static final int LOAN_PERIOD_DAYS = 14;
    private static final double DAILY_FINE_RATE = 1.00;

    public StudentMember(String memberId, String name, String email) {
        super(memberId, name, email);
    }

    @Override
    public int getBorrowingLimit() { return BORROWING_LIMIT; }

    @Override
    public int getLoanPeriodDays() { return LOAN_PERIOD_DAYS; }

    @Override
    public double getDailyFineRate() { return DAILY_FINE_RATE; }

    @Override
    public String getMemberType() { return "STUDENT"; }
}
