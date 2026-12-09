package service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.micrometer.core.instrument.Counter;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import model.Book;
import model.Reader;
import repository.BookRepository;

public class Library {

    private static final Logger logger = LoggerFactory.getLogger(Library.class);
    private final BookRepository repository;

    // Счетчики (Метрики)аспм итьббльотирпмасвчыявчаспмриолдбльотрпавычвсамитьлдогрнпавчысапмрито
    private final Counter issuedTotal;
    private final Counter returnedTotal;
    private final Counter errorsTotal;

    public Library(BookRepository repository, PrometheusMeterRegistry registry) {
        this.repository = repository;
        
        // Инициализация метрик 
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
//asdftghjkjhgfdszdcfghjkjuyhtgfrdcvbnjmkiuytrfdcvbnjmkloiuytrfghjp'ihlyfyrdshrzafvghnijkoijup87tdxcvbmpok'pjui;ugftchgv
    public void issueBook(int bookId, Reader reader) {
        Book book = repository.findById(bookId);

        if (book == null) {
            logger.error("Ошибка: Книга с ID {} не найдена", bookId);
            errorsTotal.increment(); 
            throw new IllegalArgumentException("Книга не найдена: " + bookId);
        }

        if (book.isTaken()) {
            logger.warn("Предупреждение: Попытка выдать книгу \"{}\", "
                    + "но она уже на руках", book.getTitle());
            errorsTotal.increment(); 
            throw new IllegalStateException("Книга уже на руках: " + book.getTitle());
        }

        book.setTaken(true);
        repository.save(book);
        logger.info("Успех: Книга \"{}\" выдана читателю {}", book.getTitle(), reader.getName());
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
            logger.warn("Предупреждение: Попытка вернуть книгу \"{}\", "
                    + "которая и так в библиотеке", book.getTitle());
            errorsTotal.increment(); 
            throw new IllegalStateException("Книга и так в библиотеке");
        }
        
        book.setTaken(false);
        repository.save(book);
        logger.info("Успех: Книга \"{}\" возвращена в библиотеку", book.getTitle());
        returnedTotal.increment(); 
    }
}
