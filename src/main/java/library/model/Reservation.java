package library.model;
import java.time.LocalDate;
import java.util.Objects;
public class Reservation {
    private final LocalDate date;
    private final Member member;
    private final Book book;
    private ReservationStatus status = ReservationStatus.WAITING;
    private Reservation(Member member, Book book, LocalDate date) {
        this.member = Objects.requireNonNull(member, "member");
        this.book = Objects.requireNonNull(book, "book");
        this.date = Objects.requireNonNull(date, "date");
    }
    static Reservation create(Member member, Book book, LocalDate date) {
        return new Reservation(member, book, date);
    }
    public LocalDate getDate() { return date; }
    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public ReservationStatus getStatus() { return status; }
    public void copyReturned() {
        if (status == ReservationStatus.WAITING) status = ReservationStatus.AVAILABLE;
    }
    public void cancel() {
        if (isOpen()) status = ReservationStatus.CANCELLED;
    }
    public boolean isOpen() {
        return status == ReservationStatus.WAITING || status == ReservationStatus.AVAILABLE;
    }
    void fulfill() {
        if (status == ReservationStatus.AVAILABLE) status = ReservationStatus.FULFILLED;
    }
}
