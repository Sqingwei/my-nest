package live.asquirrelfish.mynest.util;

/**
 * 简单的 User-Agent 解析工具，用于识别浏览器、操作系统、设备类型。
 * 如需更精准的识别，可替换为 ua-parser 等成熟库。
 */
public final class UserAgentUtil {

    private UserAgentUtil() {
    }

    /**
     * 解析浏览器
     */
    public static String parseBrowser(String userAgent) {
        if (isBlank(userAgent)) {
            return null;
        }
        String ua = userAgent.toLowerCase();
        // 注意顺序：Edge 的 UA 里同时包含 chrome/safari，必须最先判断
        if (ua.contains("edg/") || ua.contains("edge/")) {
            return "Edge";
        }
        if (ua.contains("opr/") || ua.contains("opera")) {
            return "Opera";
        }
        if (ua.contains("firefox/")) {
            return "Firefox";
        }
        if (ua.contains("chrome/")) {
            return "Chrome";
        }
        if (ua.contains("safari/")) {
            return "Safari";
        }
        if (ua.contains("msie") || ua.contains("trident")) {
            return "IE";
        }
        return "Unknown";
    }

    /**
     * 解析操作系统
     */
    public static String parseOs(String userAgent) {
        if (isBlank(userAgent)) {
            return null;
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("windows")) {
            return "Windows";
        }
        if (ua.contains("mac os") || ua.contains("macintosh")) {
            return "macOS";
        }
        if (ua.contains("android")) {
            return "Android";
        }
        if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ios")) {
            return "iOS";
        }
        if (ua.contains("linux")) {
            return "Linux";
        }
        return "Unknown";
    }

    /**
     * 解析设备类型
     */
    public static String parseDevice(String userAgent) {
        if (isBlank(userAgent)) {
            return null;
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("ipad") || ua.contains("tablet")) {
            return "Tablet";
        }
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            return "Mobile";
        }
        return "PC";
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
