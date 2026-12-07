package ua.library.api;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.repository.DuplicateIdentityException;

import java.io.IOException;
import java.util.List;

public class ErrorHandlingFilter implements Filter {
    private static final Logger log =
            LoggerFactory.getLogger(ErrorHandlingFilter.class);

    private final JsonSupport json;

    public ErrorHandlingFilter(JsonSupport json) {
        this.json = json;
    }

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        ErrorCaptureResponse wrapped =
                new ErrorCaptureResponse(httpResponse);

        try {
            chain.doFilter(request, wrapped);
        } catch (ApiException exception) {
            writeError(
                    httpResponse,
                    exception.getStatus(),
                    exception.getMessage(),
                    exception.getDetails()
            );
            return;
        } catch (DuplicateIdentityException exception) {
            writeError(
                    httpResponse,
                    HttpServletResponse.SC_CONFLICT,
                    exception.getMessage(),
                    List.of()
            );
            return;
        } catch (IllegalArgumentException exception) {
            writeError(
                    httpResponse,
                    HttpServletResponse.SC_BAD_REQUEST,
                    exception.getMessage(),
                    List.of()
            );
            return;
        } catch (Exception exception) {
            log.error("Unhandled API exception", exception);
            writeError(
                    httpResponse,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Internal server error",
                    List.of()
            );
            return;
        }

        if (wrapped.errorStatus >= 400) {
            writeError(
                    httpResponse,
                    wrapped.errorStatus,
                    wrapped.errorMessage,
                    List.of()
            );
        }
    }

    private void writeError(
            HttpServletResponse response,
            int status,
            String message,
            List<String> details
    ) throws IOException {
        if (response.isCommitted()) {
            return;
        }

        response.resetBuffer();
        response.setStatus(status);
        json.write(response, new ApiError(status, message, details));
    }

    @Override
    public void destroy() {
    }

    private static final class ErrorCaptureResponse
            extends HttpServletResponseWrapper {
        private int errorStatus;
        private String errorMessage;

        private ErrorCaptureResponse(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void sendError(int status) {
            errorStatus = status;
            errorMessage = defaultMessage(status);
            setStatus(status);
        }

        @Override
        public void sendError(int status, String message) {
            errorStatus = status;
            errorMessage = message;
            setStatus(status);
        }

        private static String defaultMessage(int status) {
            if (status == HttpServletResponse.SC_METHOD_NOT_ALLOWED) {
                return "Method not allowed";
            }
            if (status == HttpServletResponse.SC_NOT_FOUND) {
                return "Resource not found";
            }
            return "Request failed";
        }
    }
}