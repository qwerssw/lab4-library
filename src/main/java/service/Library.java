package service;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import config.ApplicationConfig;
import io.micrometer.core.instrument.Counter;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import model.Book;
import model.Reader;
import repository.BookRepository;

public class Library {
    private static final Logger logger =
            LoggerFactory.getLogger(Library.class);

    private final BookRepository repository;
    private final ApplicationConfig config;
    private final Counter issuedTotal;
    private final Counter returnedTotal;
    private final Counter errorsTotal;
    private final Map<Integer, Integer> readerLoanCount = new HashMap<>();
    private final Map<Integer, Integer> bookToReader = new HashMap<>();

    public Library(BookRepository repository,
                   ApplicationConfig config,
                   PrometheusMeterRegistry registry) {
        this.repository = repository;
        this.config = config;
        this.issuedTotal = Counter.builder("library_books_issued_total")
                .description("Общее количество выданных книг")
                .register(registry);
        this.returnedTotal = Counter.builder("library_books_returned_total")
                .description("Общее количество возвращенных книг")
                .register(registry);
        this.errorsTotal = Counter.builder("library_operations_errors_total")
                .description("Количество ошибочных операций")
                .register(registry);
    }

    public void addBook(Book book) {
        repository.save(book);
    }

    public void issueBook(int bookId, Reader reader) {
        Book book = repository.findById(bookId);
        if (book == null) {
            logger.error("Ошибка: Книга с ID {} не найдена", bookId);
            errorsTotal.increment();
            throw new IllegalArgumentException("Книга не найдена: " + bookId);
        }
        if (book.isTaken()) {
            logger.warn("Попытка выдать книгу \"{}\", но она уже на руках",
                    book.getTitle());
            errorsTotal.increment();
            throw new IllegalStateException(
                    "Книга уже на руках: " + book.getTitle());
        }
        int current = readerLoanCount.getOrDefault(reader.getId(), 0);
        if (current >= config.getMaxBooksPerReader()) {
            logger.warn("Читатель {} превысил лимит книг ({})",
                    reader.getName(), config.getMaxBooksPerReader());
            errorsTotal.increment();
            throw new IllegalStateException(
                    "Превышен лимит книг на читателя: "
                            + config.getMaxBooksPerReader());
        }
        book.setTaken(true);
        repository.save(book);
        readerLoanCount.put(reader.getId(), current + 1);
        bookToReader.put(bookId, reader.getId());
        logger.info("Книга \"{}\" выдана на {} дней читателю {}",
                book.getTitle(), config.getLoanDurationDays(),
                reader.getName());
        issuedTotal.increment();
    }

    public void returnBook(int bookId) {
        Book book = repository.findById(bookId);
        if (book == null) {
            logger.error("Ошибка: Книга с ID {} не найдена", bookId);
            errorsTotal.increment();
            throw new IllegalArgumentException("Книга не найдена: " + bookId);
        }
        if (!book.isTaken()) {
            logger.warn("Попытка вернуть книгу \"{}\", она и так в библиотеке",
                    book.getTitle());
            errorsTotal.increment();
            throw new IllegalStateException("Книга и так в библиотеке");
        }
        book.setTaken(false);
        repository.save(book);
        Integer readerId = bookToReader.remove(bookId);
        if (readerId != null) {
            int count = readerLoanCount.getOrDefault(readerId, 0);
            readerLoanCount.put(readerId, Math.max(0, count - 1));
        }
        logger.info("Книга \"{}\" возвращена в библиотеку", book.getTitle());
        returnedTotal.increment();
    }

    public void renewLoan(int bookId, Reader reader, String secretKey) {
        validateSecret(secretKey, System.getenv("RENEWAL_SECRET"));
        logger.info("Срок выдачи книги ID {} продлён на {} дней",
                bookId, config.getLoanDurationDays());
    }

    static void validateSecret(String provided, String expected) {
        if (expected == null || expected.isEmpty()) {
            throw new IllegalStateException(
                    "Секрет продления не настроен в окружении");
        }
        if (provided == null || !expected.equals(provided)) {
            throw new SecurityException("Неверный ключ продления");
        }
    }

    public int getReaderLoanCount(int readerId) {
        return readerLoanCount.getOrDefault(readerId, 0);
    }
}