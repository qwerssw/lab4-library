import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import config.ApplicationConfig;
import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import model.Book;
import model.Reader;
import repository.BookRepository;
import repository.InMemoryBookRepository;
import service.Library;

public class LibraryServiceTest {

    private Library library;
    private Book book;

    @BeforeEach
    public void setUp() {
        BookRepository repository = new InMemoryBookRepository();
        ApplicationConfig config = ApplicationConfig.of("test", 2, 14);
        PrometheusMeterRegistry registry =
                new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
        library = new Library(repository, config, registry);

        book = new Book(1, "Война и мир", "Л. Н. Толстой");
        library.addBook(book);
    }

    @Test
    public void testIssueBookSuccess() {
        Reader reader = new Reader(1, "Иван");
        library.issueBook(1, reader);
        assertTrue(book.isTaken());
    }

    @Test
    public void testCannotIssueAlreadyTakenBook() {
        Reader reader = new Reader(1, "Иван");
        library.issueBook(1, reader);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> library.issueBook(1, reader));
        assertEquals("Книга уже на руках: Война и мир",
                exception.getMessage());
    }

    @Test
    public void testAnotherReaderCannotTakeTakenBook() {
        Reader reader1 = new Reader(1, "Иван");
        Reader reader2 = new Reader(2, "Пётр");
        library.issueBook(1, reader1);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> library.issueBook(1, reader2));

        assertEquals("Книга уже на руках: Война и мир",
                exception.getMessage());
    }

    @Test
    public void testReturnBookSuccess() {
        Reader reader = new Reader(1, "Полина");
        library.issueBook(1, reader);
        library.returnBook(1);
        assertFalse(book.isTaken());
    }

    @Test
    public void testMaxBooksPerReaderLimit() {
        Book book2 = new Book(2, "Анна Каренина", "Л. Толстой");
        Book book3 = new Book(3, "Преступление и наказание",
                "Ф. Достоевский");
        library.addBook(book2);
        library.addBook(book3);

        Reader reader = new Reader(1, "Иван");
        library.issueBook(1, reader);
        library.issueBook(2, reader);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> library.issueBook(3, reader));
        assertEquals("Превышен лимит книг на читателя: 2",
                exception.getMessage());
    }
}