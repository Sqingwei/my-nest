package live.asquirrelfish.mynest.common.feign;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * 腾讯云 API 3.0 签名工具（TC3-HMAC-SHA256）
 */
public final class TencentApiSigner {

    private static final String ALGORITHM = "TC3-HMAC-SHA256";
    private static final String CONTENT_TYPE = "application/json; charset=utf-8";

    private TencentApiSigner() {
    }

    /**
     * 计算 Authorization 请求头
     *
     * @param secretId  密钥 ID
     * @param secretKey 密钥 Key
     * @param service   服务名，如 ses
     * @param host      请求域名，如 ses.tencentcloudapi.com
     * @param payload   请求体（JSON 字符串）
     * @param timestamp 时间戳（秒）
     */
    public static String sign(String secretId, String secretKey, String service, String host,
                              String payload, long timestamp) {
        try {
            String canonicalHeaders = "content-type:" + CONTENT_TYPE + "\nhost:" + host + "\n";
            String signedHeaders = "content-type;host";
            String canonicalRequest = "POST\n/\n\n"
                    + canonicalHeaders + "\n"
                    + signedHeaders + "\n"
                    + sha256Hex(payload);

            String date = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    .withZone(ZoneOffset.UTC)
                    .format(Instant.ofEpochSecond(timestamp));
            String credentialScope = date + "/" + service + "/tc3_request";
            String stringToSign = ALGORITHM + "\n" + timestamp + "\n"
                    + credentialScope + "\n"
                    + sha256Hex(canonicalRequest);

            byte[] secretDate = hmacSha256(("TC3" + secretKey).getBytes(StandardCharsets.UTF_8), date);
            byte[] secretService = hmacSha256(secretDate, service);
            byte[] secretSigning = hmacSha256(secretService, "tc3_request");
            byte[] signature = hmacSha256(secretSigning, stringToSign);

            return ALGORITHM + " Credential=" + secretId + "/" + credentialScope
                    + ", SignedHeaders=" + signedHeaders
                    + ", Signature=" + hex(signature);
        } catch (Exception e) {
            throw new RuntimeException("腾讯云签名失败", e);
        }
    }

    private static String sha256Hex(String data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return hex(md.digest(data.getBytes(StandardCharsets.UTF_8)));
    }

    private static byte[] hmacSha256(byte[] key, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
