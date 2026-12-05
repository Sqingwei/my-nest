package live.asquirrelfish.mynest.common.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 腾讯云邮件推送（SES）API 客户端
 */
@FeignClient(name = "tencent-ses", url = "https://ses.tencentcloudapi.com", configuration = TencentSesFeignConfig.class)
public interface TencentSesClient {

    /**
     * 调用腾讯云 API（Action 通过 header 指定）
     *
     * @param body   请求体 JSON
     * @param action 接口 Action，如 CreateEmailTemplate / BatchSendEmail
     * @return 响应 JSON 字符串
     */
    @PostMapping(value = "/", consumes = "application/json")
    String call(@RequestBody String body, @RequestHeader("X-TC-Action") String action);
}
