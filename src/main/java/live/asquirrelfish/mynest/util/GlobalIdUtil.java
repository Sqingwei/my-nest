package live.asquirrelfish.mynest.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * 全局用户ID（global_id，简称 gid）生成工具。
 *
 * 规则：UUID 去掉横线的 32 位小写 + 用户名 MD5 十六进制摘要前 6 位。
 * 例：用户名「张三」→ MD5 → 取前 6 位（结果仅 [0-9a-f]）。
 */
public final class GlobalIdUtil {

    private GlobalIdUtil() {
    }

    /**
     * 生成 global_id
     *
     * @param usernameSource 用于加密编码的“用户名”来源
     */
    public static String generate(String usernameSource) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid + md5Prefix(usernameSource);
    }

    /** 用户名 MD5 十六进制摘要，取前 6 位 */
    private static String md5Prefix(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.substring(0, 6);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 算法不可用", e);
        }
    }
}
