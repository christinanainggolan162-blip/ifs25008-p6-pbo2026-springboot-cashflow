package org.delcom.ifs25008springbootcashflow.framework.view;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Memberi cache lifetime panjang pada aset statis yang namanya sudah berversi/hash
 * (Lighthouse: "Serve static assets with an efficient cache policy").
 * Hanya berlaku untuk GET ke /VAADIN/build, /VAADIN/static, serta /lumo, /styles.css, /icons
 * yang membawa parameter versi (?v-c=...).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class StaticCacheFilter implements Filter {
    static final String CACHE_VALUE = "public, max-age=31536000, immutable";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        if (req instanceof HttpServletRequest request
                && res instanceof HttpServletResponse response
                && cacheable(request)) {
            chain.doFilter(req, new FixedCacheResponse(response));
            return;
        }
        chain.doFilter(req, res);
    }

    static boolean cacheable(HttpServletRequest request) {
        if (!"GET".equals(request.getMethod())) {
            return false;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/VAADIN/build/") || path.startsWith("/VAADIN/static/")) {
            return true;
        }
        String query = request.getQueryString();
        boolean versioned = query != null && (query.contains("v-c=") || query.contains("v="));
        return versioned && (path.startsWith("/lumo/") || path.startsWith("/icons/") || path.equals("/styles.css"));
    }

    /** Memaksa Cache-Control tetap panjang walau komponen lain mencoba menimpanya. */
    private static final class FixedCacheResponse extends HttpServletResponseWrapper {
        FixedCacheResponse(HttpServletResponse response) {
            super(response);
            super.setHeader("Cache-Control", CACHE_VALUE);
        }

        private static boolean locked(String name) {
            return "Cache-Control".equalsIgnoreCase(name)
                    || "Pragma".equalsIgnoreCase(name)
                    || "Expires".equalsIgnoreCase(name);
        }

        @Override
        public void setHeader(String name, String value) {
            if (!locked(name)) {
                super.setHeader(name, value);
            }
        }

        @Override
        public void addHeader(String name, String value) {
            if (!locked(name)) {
                super.addHeader(name, value);
            }
        }

        @Override
        public void setDateHeader(String name, long date) {
            if (!locked(name)) {
                super.setDateHeader(name, date);
            }
        }

        @Override
        public void addDateHeader(String name, long date) {
            if (!locked(name)) {
                super.addDateHeader(name, date);
            }
        }
    }
}