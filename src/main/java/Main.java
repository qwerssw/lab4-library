import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import model.Book;
import model.Reader;
import repository.BookRepository;
import repository.InMemoryBookRepository;
import service.Library;

public class Main {
    public static void main(String[] args) throws Exception {
        // 1.  реестр метрик
        PrometheusMeterRegistry registry = 
                new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

        MetricsServer server = new MetricsServer(registry);
        server.start();

        BookRepository repository = new InMemoryBookRepository();
        Library library = new Library(repository, registry);

        Book book = new Book(1, "Война и мир", "Л. Толстой");
        library.addBook(book);
        Reader reader = new Reader(1, "Иван");

        
        library.issueBook(1, reader);  
        

        try {
            library.issueBook(1, reader); 
        } catch (Exception e) {
            System.out.println("Ожидаемая ошибка: " + e.getMessage());
        }

Book book2 = new Book(3, "Анна Каренина", "Л. Толстой");
library.addBook(book2);
library.issueBook(3, reader); 
library.returnBook(2);        
        library.returnBook(1); 
   
        Thread.sleep(600000);
    }
} //mvn compile exec:java -Dexec.mainClass="Main"