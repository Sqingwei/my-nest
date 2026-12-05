package live.asquirrelfish.mynest.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * 全局用户 ID（gid / globalId）解析器。
 * 取数顺序：header「globalid」→ cookie「globalid」，都没有返回 null。
 */
public final class GidResolver {

    public static final String HEADER_NAME = "globalId";
    public static final String COOKIE_NAME = "globalId";

    private GidResolver() {
    }

    public static String resolve(HttpServletRequest request) {
        String gid = request.getHeader(HEADER_NAME);
        if (StringUtils.hasText(gid)) {
            return gid.trim();
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NAME.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
                    return cookie.getValue().trim();
                }
            }
        }
        return null;
    }
}
