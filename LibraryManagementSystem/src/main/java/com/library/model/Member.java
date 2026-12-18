package com.library.model;

public abstract class Member {

    private String memberId;
    private String name;
    private String email;

    public Member(String memberId, String name, String email) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }

    public abstract int getBorrowingLimit();
    public abstract int getLoanPeriodDays();
    public abstract double getDailyFineRate();
    public abstract String getMemberType();

    @Override
    public String toString() {
        return String.format("Member[ID=%s, Name=%s, Email=%s, Type=%s]",
                memberId, name, email, getMemberType());
    }
}
