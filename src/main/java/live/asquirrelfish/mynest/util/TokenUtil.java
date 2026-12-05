package live.asquirrelfish.mynest.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 令牌工具：生成随机 token、SHA-256 哈希、拼装 Redis key。
 * 注：token 明文只发给前端，Redis 里只存 SHA-256 哈希，防 Redis 泄露后 token 被直接复用。
 */
public final class TokenUtil {

    /** 短期 token（uuzlToken）Redis key 模板 */
    private static final String KEY_UUZL = "auth:token:%s:uuzlToken";

    /** 长期 token（rememberToken）Redis key 模板 */
    private static final String KEY_REMEMBER = "auth:token:%s:rememberToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    private TokenUtil() {
    }

    /** 生成 32 位十六进制随机 token */
    public static String generateToken() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(32);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    /** SHA-256 哈希，返回小写十六进制 */
    public static String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }

    /** 短期 token 的 Redis key */
    public static String uuzlKey(String globalId) {
        return String.format(KEY_UUZL, globalId);
    }

    /** 长期 token 的 Redis key */
    public static String rememberKey(String globalId) {
        return String.format(KEY_REMEMBER, globalId);
    }
}
