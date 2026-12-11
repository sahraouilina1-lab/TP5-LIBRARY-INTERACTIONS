package library.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
public class Book {
    private final String isbn;
    private final String title;
    private final int year;
    private final List<Author> authors = new ArrayList<>();
    private final List<Copy> copies = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    public Book(String isbn, String title, int year, Author firstAuthor) {
        this.isbn = Objects.requireNonNull(isbn, "isbn");
        this.title = Objects.requireNonNull(title, "title");
        if (firstAuthor == null) throw new IllegalArgumentException("A book must have at least one author");
        this.year = year; addAuthor(firstAuthor);
    }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public List<Author> getAuthors() { return Collections.unmodifiableList(authors); }
    public List<Copy> getCopies() { return Collections.unmodifiableList(copies); }
    public List<Reservation> getReservations() { return Collections.unmodifiableList(reservations); }
    void addAuthor(Author author) {
        Objects.requireNonNull(author, "author");
        if (!authors.contains(author)) { authors.add(author); author.addBook(this); }
    }
    void registerCopy(Copy copy) { if (!copies.contains(copy)) copies.add(Objects.requireNonNull(copy)); }
    void registerReservation(Reservation reservation) { reservations.add(Objects.requireNonNull(reservation)); }
    public int availableCopies() { return (int) copies.stream().filter(Copy::isAvailable).count(); }
    public Reservation firstReservation() {
        return reservations.stream().filter(r -> r.getStatus() == ReservationStatus.WAITING).findFirst().orElse(null);
    }
}
