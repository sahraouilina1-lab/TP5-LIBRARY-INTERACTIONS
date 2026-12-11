package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Author {
    private final String name;
    private final List<Book> books = new ArrayList<>();

    public Author(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public String getName() {
        return name;
    }

    public List<Book> getBooks() {
        return Collections.unmodifiableList(books);
    }

    // Package-private: Book controls synchronization of both association ends.
    void addBook(Book book) {
        Objects.requireNonNull(book, "book");
        if (!books.contains(book)) {
            books.add(book);
        }
    }
}
