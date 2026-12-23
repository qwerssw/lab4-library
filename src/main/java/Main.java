import config.ApplicationConfig;
import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import model.Book;
import model.Reader;
import repository.BookRepository;
import repository.InMemoryBookRepository;
import service.Library;

public class Main {
    public static void main(String[] args) throws Exception {
        String configPath = System.getProperty("app.config");
        if (configPath == null || configPath.trim().isEmpty()) {
            configPath = System.getenv("APP_CONFIG");
        }
        ApplicationConfig config = ApplicationConfig.load(configPath);

        System.out.println("=== Конфигурация ===");
        System.out.println("Окружение: " + config.getEnvironment());
        System.out.println("Лимит книг: " + config.getMaxBooksPerReader());
        System.out.println("Срок выдачи: " + config.getLoanDurationDays());

PrometheusMeterRegistry registry =
        new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

boolean skipSleep = "true".equals(System.getProperty("demo.skip.sleep"));
MetricsServer server = null;
if (!skipSleep) {
    server = new MetricsServer(registry);
    server.start();
}

        BookRepository repository = new InMemoryBookRepository();
        Library library = new Library(repository, config, registry);
        Reader reader = new Reader(1, "Иван");

        Book book1 = new Book(1, "Война и мир", "Л. Толстой");
        library.addBook(book1);
        Book book2 = new Book(2, "Анна Каренина", "Л. Толстой");
        library.addBook(book2);
        Book book3 = new Book(3, "Преступление и наказание", "Ф. Достоевский");
        library.addBook(book3);
Book book4 = new Book(4, "Преступление и наказание", "Ф. Достоевский");
        library.addBook(book4);
        try {
            library.issueBook(1, reader);
            library.issueBook(2, reader);
            library.issueBook(3, reader);
            library.issueBook(4, reader);
            System.out.println("Все 3 книги выданы успешно");
        } catch (Exception e) {
            System.out.println("Отказ: " + e.getMessage());
        }

        String secret = System.getenv("RENEWAL_SECRET");
        if (secret != null && !secret.isEmpty()) {
            library.renewLoan(1, reader, secret);
            try {
                library.renewLoan(1, reader, "wrong-secret");
                System.out.println("ОШИБКА: неверный секрет принят");
            } catch (SecurityException e) {
                System.out.println("Верно: неверный секрет отклонён");
            }
        } else {
            System.out.println("RENEWAL_SECRET не задан");
        }




if (skipSleep) {
    return;
}
if (server != null) {
    server.stop();
}
Thread.sleep(600000);
    }
}

//mvn compile exec:java -Dexec.mainClass="Main" -Dapp.config=config/dev.properties