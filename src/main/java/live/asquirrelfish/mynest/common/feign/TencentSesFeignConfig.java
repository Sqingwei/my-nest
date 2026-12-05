package live.asquirrelfish.mynest.common.feign;

import feign.RequestInterceptor;
import live.asquirrelfish.mynest.common.TencentMailProperties;
import org.springframework.context.annotation.Bean;

/**
 * 腾讯云 SES 的 Feign 配置（注册签名拦截器，仅对 TencentSesClient 生效）
 */
public class TencentSesFeignConfig {

    @Bean
    public RequestInterceptor tencentApiRequestInterceptor(TencentMailProperties properties) {
        return new TencentApiRequestInterceptor(properties);
    }
}
