package library.model;

import java.time.LocalDate;
import java.util.Objects;

public class Loan {
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private final Member member;
    private final Copy copy;

    private Loan(Member member, Copy copy, LocalDate loanDate) {
        this.member = Objects.requireNonNull(member, "member");
        this.copy = Objects.requireNonNull(copy, "copy");
        this.loanDate = Objects.requireNonNull(loanDate, "loanDate");
        this.dueDate = loanDate.plusDays(14);
    }

    // Only Member.borrow(...) is intended to invoke this package-level factory.
    static Loan create(Member member, Copy copy, LocalDate loanDate) {
        return new Loan(member, copy, loanDate);
    }

    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public Member getMember() { return member; }
    public Copy getCopy() { return copy; }

    public boolean isClosed() {
        return returnDate != null;
    }

    public boolean isLate(LocalDate today) {
        Objects.requireNonNull(today, "today");
        return today.isAfter(dueDate);
    }

    public void close(LocalDate date) {
        Objects.requireNonNull(date, "date");
        if (isClosed()) {
            throw new IllegalStateException("Loan is already closed");
        }
        if (date.isBefore(loanDate)) {
            throw new IllegalArgumentException("Return date cannot be before loan date");
        }
        returnDate = date;
        copy.makeAvailable();
    }
}
