package library.service;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import library.model.Book;
import library.model.Copy;
public class Catalog {
    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Copy> copies = new LinkedHashMap<>();
    public void addBook(Book book) {
        Objects.requireNonNull(book, "book");
        if (books.putIfAbsent(book.getIsbn(), book) != null)
            throw new IllegalArgumentException("Duplicate ISBN: " + book.getIsbn());
    }
    public void addCopy(Copy copy) {
        Objects.requireNonNull(copy, "copy");
        if (!books.containsKey(copy.getBook().getIsbn())) addBook(copy.getBook());
        if (copies.putIfAbsent(copy.getInventoryNumber(), copy) != null)
            throw new IllegalArgumentException("Duplicate inventory number: " + copy.getInventoryNumber());
    }
    public Book findBook(String isbn) {
        Book book = books.get(isbn);
        if (book == null) throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        return book;
    }
    public Copy findCopy(String inventoryNumber) {
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) throw new IllegalArgumentException("Unknown inventory number: " + inventoryNumber);
        return copy;
    }
}
