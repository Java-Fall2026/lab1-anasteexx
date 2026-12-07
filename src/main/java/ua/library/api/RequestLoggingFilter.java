package ua.library.api;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class RequestLoggingFilter implements Filter {
    private static final Logger log =
            LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        long startedAt = System.nanoTime();

        try {
            chain.doFilter(request, response);
        } finally {
            long durationMs =
                    (System.nanoTime() - startedAt) / 1_000_000;
            int status = httpResponse.getStatus();
            String method = httpRequest.getMethod();
            String path = httpRequest.getRequestURI();

            if (status >= 500) {
                log.error(
                        "{} {} -> {} in {} ms",
                        method, path, status, durationMs
                );
            } else if (status >= 400) {
                log.warn(
                        "{} {} -> {} in {} ms",
                        method, path, status, durationMs
                );
            } else {
                log.info(
                        "{} {} -> {} in {} ms",
                        method, path, status, durationMs
                );
            }
        }
    }

    @Override
    public void destroy() {
    }
}