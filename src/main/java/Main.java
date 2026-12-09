import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import model.Book;
import model.Reader;
import repository.BookRepository;
import repository.InMemoryBookRepository;
import service.Library;

public class Main {
    public static void main(String[] args) throws Exception {
        // 1. Создаем реестр метрик
        PrometheusMeterRegistry registry = 
                new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

        // 2. Запускаем веб-сервер для Prometheus
        MetricsServer server = new MetricsServer(registry);
        server.start();

        // 3. Инициализируем приложение
        BookRepository repository = new InMemoryBookRepository();
        Library library = new Library(repository, registry);

        Book book = new Book(1, "Война и мир", "Л. Толстой");
        library.addBook(book);
        Reader reader = new Reader(1, "Иван");

        // 4. Выполняем операции (чтобы метрики изменились)
        library.issueBook(1, reader); // Успешная выдача (issuedTotal +1)
        

        try {
            library.issueBook(1, reader); // Ошибка: книга занята (errorsTotal +1)
        } catch (Exception e) {
            System.out.println("Ожидаемая ошибка: " + e.getMessage());
        }
// Добавь это перед Thread.sleep(600000):
Book book2 = new Book(2, "Анна Каренина", "Л. Толстой");
library.addBook(book2);
library.issueBook(2, reader); // Выдаем вторую книгу
library.returnBook(2);        // Возвращаем её
        library.returnBook(1); 
        // Успешный возврат (returnedTotal +1)
        Thread.sleep(600000); // Держим программу запущенной 10 минут
    }
}