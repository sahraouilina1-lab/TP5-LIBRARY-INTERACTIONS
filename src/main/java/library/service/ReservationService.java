package library.service;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import library.model.Book;
import library.model.Member;
import library.model.Reservation;
public class ReservationService {
    private final Catalog catalog;
    private final Mailer mailer;
    private final Clock clock;
    public ReservationService(Catalog catalog, Mailer mailer, Clock clock) {
        this.catalog = Objects.requireNonNull(catalog);
        this.mailer = Objects.requireNonNull(mailer);
        this.clock = Objects.requireNonNull(clock);
    }
    public Optional<Reservation> reserve(Member member, String isbn) {
        Objects.requireNonNull(member, "member");
        Book book = catalog.findBook(isbn);
        if (book.availableCopies() > 0) return Optional.empty();
        Reservation reservation = member.reserve(book, LocalDate.now(clock));
        mailer.sendConfirmation(member, book);
        return Optional.of(reservation);
    }
}
