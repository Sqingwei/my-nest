package live.asquirrelfish.mynest.common.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import live.asquirrelfish.mynest.common.TencentMailProperties;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * 腾讯云 API 签名拦截器：为每次 Feign 请求动态添加签名等公共头
 */
public class TencentApiRequestInterceptor implements RequestInterceptor {

    private static final String HOST = "ses.tencentcloudapi.com";
    private static final String SERVICE = "ses";
    private static final String VERSION = "2020-10-02";
    private static final String CONTENT_TYPE = "application/json; charset=utf-8";

    private final TencentMailProperties properties;

    public TencentApiRequestInterceptor(TencentMailProperties properties) {
        this.properties = properties;
    }

    @Override
    public void apply(RequestTemplate template) {
        byte[] body = template.body();
        String payload = body == null ? "" : new String(body, StandardCharsets.UTF_8);
        long timestamp = Instant.now().getEpochSecond();

        String authorization = TencentApiSigner.sign(
                properties.getSecretId(), properties.getSecretKey(), SERVICE, HOST, payload, timestamp);

        // Content-Type 必须与签名里保持一致
        template.removeHeader("Content-Type");
        template.header("Content-Type", CONTENT_TYPE);
        template.header("X-TC-Version", VERSION);
        template.header("X-TC-Timestamp", String.valueOf(timestamp));
        template.header("X-TC-Region", properties.getRegion());
        template.header("Authorization", authorization);
    }
}
