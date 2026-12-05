package live.asquirrelfish.mynest.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * token 解析器：短期 uuzlToken 与长期 rememberToken，均从 header 取、其次 cookie，都没有返回 null。
 */
public final class TokenResolver {

    public static final String UUZL_HEADER = "uuzlToken";
    public static final String UUZL_COOKIE = "uuzlToken";
    public static final String REMEMBER_HEADER = "rememberToken";
    public static final String REMEMBER_COOKIE = "rememberToken";

    private TokenResolver() {
    }

    /** 短期 token：header「uuzlToken」→ cookie「uuzlToken」 */
    public static String resolveUuzlToken(HttpServletRequest request) {
        return resolve(request, UUZL_HEADER, UUZL_COOKIE);
    }

    /** 长期 token：header「rememberToken」→ cookie「rememberToken」 */
    public static String resolveRememberToken(HttpServletRequest request) {
        return resolve(request, REMEMBER_HEADER, REMEMBER_COOKIE);
    }

    private static String resolve(HttpServletRequest request, String headerName, String cookieName) {
        String token = request.getHeader(headerName);
        if (StringUtils.hasText(token)) {
            return token.trim();
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookieName.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
                    return cookie.getValue().trim();
                }
            }
        }
        return null;
    }
}
