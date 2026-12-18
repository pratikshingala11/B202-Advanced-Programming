package com.library.model;

public class StaffMember extends Member {

    private static final int BORROWING_LIMIT = 5;
    private static final int LOAN_PERIOD_DAYS = 30;
    private static final double DAILY_FINE_RATE = 0.50;

    public StaffMember(String memberId, String name, String email) {
        super(memberId, name, email);
    }

    @Override
    public int getBorrowingLimit() { return BORROWING_LIMIT; }

    @Override
    public int getLoanPeriodDays() { return LOAN_PERIOD_DAYS; }

    @Override
    public double getDailyFineRate() { return DAILY_FINE_RATE; }

    @Override
    public String getMemberType() { return "STAFF"; }
}
