import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import model.Book;
import model.Reader;
import repository.BookRepository;
import repository.InMemoryBookRepository;
import service.Library;
//import java.util.Date;
public class Main {
    public static void main(String[] args) throws Exception {
        PrometheusMeterRegistry registry = 
                new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

        MetricsServer server = new MetricsServer(registry);
        server.start();

        BookRepository repository = new InMemoryBookRepository();
        Library library = new Library(repository, registry);

        Reader reader = new Reader(1, "Иван");

        Book book1 = new Book(1, "Война и мир", "Л. Толстой");
        library.addBook(book1);
        
        library.issueBook(1, reader);  
        
        try {
            library.issueBook(1, reader); 
        } catch (Exception e) {
            System.out.println("Ожидаемая ошибка: " + e.getMessage());
        }
        
        library.returnBook(1); 

        Book book2 = new Book(2, "Анна Каренина", "Л. Толстой");
        library.addBook(book2);
        
        library.issueBook(2, reader); 
        
        library.returnBook(2);        

        Thread.sleep(600000);
    }
}