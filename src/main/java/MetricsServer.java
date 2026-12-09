import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

import com.sun.net.httpserver.HttpServer;

import io.micrometer.prometheus.PrometheusMeterRegistry;

public class MetricsServer {
    private final HttpServer server;

    public MetricsServer(PrometheusMeterRegistry registry) throws IOException {
        // Создаем сервер на порту 8081
        server = HttpServer.create(new InetSocketAddress(8081), 0);

        // По адресу /metrics будем отдавать метрики
        server.createContext("/metrics", exchange -> {
            String response = registry.scrape();
            
            exchange.getResponseHeaders().set(
                    "Content-Type", 
                    "text/plain; version=0.0.4; charset=utf-8");
            
            exchange.sendResponseHeaders(200, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        server.setExecutor(null);
    }

    public void start() {
        server.start();
        System.out.println("Сервер метрик запущен: http://localhost:8081/metrics");
    }
}