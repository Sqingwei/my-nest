package live.asquirrelfish.mynest.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * 客户端 IP 解析工具
 */
public final class IpUtil {

    private IpUtil() {
    }

    /**
     * 解析访问 IP：X-Forwarded-For → X-Real-IP → getRemoteAddr
     */
    public static String resolve(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            int idx = ip.indexOf(',');
            return normalize(idx > 0 ? ip.substring(0, idx).trim() : ip.trim());
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return normalize(ip.trim());
        }
        return normalize(request.getRemoteAddr());
    }

    /** 将 IPv6 回环地址归一化为 127.0.0.1 */
    private static String normalize(String ip) {
        if (ip == null || ip.isEmpty()) {
            return ip;
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }
}
