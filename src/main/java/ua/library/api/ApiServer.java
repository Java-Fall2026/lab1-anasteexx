package ua.library.api;

import jakarta.servlet.DispatcherType;
import org.eclipse.jetty.ee10.servlet.FilterHolder;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.repository.BookRepository;
import ua.library.repository.ReaderRepository;

import java.util.EnumSet;

public class ApiServer {
    private static final Logger log =
            LoggerFactory.getLogger(ApiServer.class);

    private final int requestedPort;
    private final ReaderRepository readers;
    private final BookRepository books;
    private final JsonSupport json;

    private Server server;
    private ServerConnector connector;

    public ApiServer(
            int port,
            ReaderRepository readers,
            BookRepository books,
            JsonSupport json
    ) {
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Port is outside the valid range");
        }

        this.requestedPort = port;
        this.readers = readers;
        this.books = books;
        this.json = json;
    }

    public void start() throws Exception {
        if (server != null && server.isRunning()) {
            return;
        }

        server = new Server();
        connector = new ServerConnector(server);
        connector.setPort(requestedPort);
        server.addConnector(connector);

        ServletContextHandler context = new ServletContextHandler();
        context.setContextPath("/");

        context.addFilter(
                new FilterHolder(new RequestLoggingFilter()),
                "/*",
                EnumSet.of(DispatcherType.REQUEST)
        );
        context.addFilter(
                new FilterHolder(new ErrorHandlingFilter(json)),
                "/*",
                EnumSet.of(DispatcherType.REQUEST)
        );

        context.addServlet(
                new ReaderServlet(readers, json),
                "/api/readers/*"
        );
        context.addServlet(
                new BookServlet(books, json),
                "/api/books/*"
        );

        server.setHandler(context);
        server.start();

        log.info("API server started on port {}", port());
    }

    public void stop() throws Exception {
        if (server != null && server.isRunning()) {
            server.stop();
            log.info("API server stopped");
        }
    }

    public int port() {
        if (connector == null) {
            return requestedPort;
        }

        int localPort = connector.getLocalPort();
        return localPort >= 0 ? localPort : requestedPort;
    }
}