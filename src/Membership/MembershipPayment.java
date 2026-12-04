package Membership;

import java.time.LocalDate;

public class MembershipPayment {
    private int memberNumber;
    private int year;
    private int amount;
    private boolean paid;
    private LocalDate dueDate;

    public MembershipPayment(int memberNumber, int year, int amount, boolean paid, LocalDate dueDate) {
        this.memberNumber = memberNumber;
        this.year = year;
        this.amount = amount;
        this.paid = paid;
        this.dueDate = dueDate;
    }

    public int getMemberNumber() {
        return memberNumber;
    }

    public int getYear() {
        return year;
    }

    public int getAmount() {
        return amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }
}