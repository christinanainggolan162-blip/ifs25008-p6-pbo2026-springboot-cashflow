package org.delcom.ifs25008springbootcashflow.framework.auth;

import org.delcom.ifs25008springbootcashflow.domain.entity.User;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.repository.IUserRepository;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Sesi login: id user disimpan di VaadinSession + HTTP session, dan cookie bertanda tangan (cashflow_uid)
 * agar sesi dipulihkan setelah refresh. LOGGED_OUT_KEY mencegah auto-login setelah logout.
 */
public final class AuthSession {
    public static final String USER_ID_KEY = "cashflow.user.id";
    public static final String LOGGED_OUT_KEY = "cashflow.logged.out";
    public static final String COOKIE_NAME = "cashflow_uid";
    private static final int COOKIE_MAX_AGE = 8 * 60 * 60;
    private static final byte[] SECRET = secret();

    private AuthSession() {
    }

    private static byte[] secret() {
        String env = System.getProperty("SESSION_SECRET", System.getenv("SESSION_SECRET"));
        if (env != null && !env.isBlank()) {
            return env.getBytes(StandardCharsets.UTF_8);
        }
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        return random;
    }

    public static void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return;
        }
        session.setAttribute(LOGGED_OUT_KEY, null);
        session.setAttribute(USER_ID_KEY, user.id());
        if (session.getSession() != null) {
            session.getSession().setAttribute(USER_ID_KEY, user.id());
        }
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response != null) {
            response.addCookie(cookie(sign(user.id()), COOKIE_MAX_AGE));
        }
    }

    /** User yang sedang login atau null. Memulihkan sesi dari cookie bila perlu. */
    public static User currentUser(IUserRepository repository) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null || Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return null;
        }
        Object id = session.getAttribute(USER_ID_KEY);
        if (id == null) {
            id = idFromCookie();
        }
        if (!(id instanceof Integer userId)) {
            return null;
        }
        try {
            User user = repository.findById(userId).orElse(null);
            if (user != null && session.getAttribute(USER_ID_KEY) == null) {
                session.setAttribute(USER_ID_KEY, userId);
            }
            return user;
        } catch (DomainException e) {
            return null;
        }
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(USER_ID_KEY, null);
            session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
            if (session.getSession() != null) {
                session.getSession().removeAttribute(USER_ID_KEY);
            }
        }
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response != null) {
            response.addCookie(cookie("", 0));
        }
    }

    private static Cookie cookie(String value, int maxAge) {
        Cookie cookie = new Cookie(COOKIE_NAME, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(maxAge);
        return cookie;
    }

    private static Integer idFromCookie() {
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (request == null || request.getCookies() == null) {
            return null;
        }
        for (Cookie c : request.getCookies()) {
            if (COOKIE_NAME.equals(c.getName())) {
                return verify(c.getValue());
            }
        }
        return null;
    }

    static String sign(int userId) {
        return userId + "." + hmac(String.valueOf(userId));
    }

    static Integer verify(String value) {
        if (value == null) {
            return null;
        }
        int dot = value.indexOf('.');
        if (dot <= 0) {
            return null;
        }
        String idText = value.substring(0, dot);
        String expected = hmac(idText);
        boolean same = MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                value.substring(dot + 1).getBytes(StandardCharsets.UTF_8));
        if (!same) {
            return null;
        }
        try {
            return Integer.valueOf(idText);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String hmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HMAC gagal", e);
        }
    }
}
