package live.asquirrelfish.mynest.controller;

import jakarta.servlet.http.HttpServletRequest;
import live.asquirrelfish.mynest.annotation.SkipAuth;
import live.asquirrelfish.mynest.common.Result;
import live.asquirrelfish.mynest.dto.FrontendAccessLogDTO;
import live.asquirrelfish.mynest.service.FrontendAccessLogService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前端用户访问记录 Controller
 */
@RestController
@RequestMapping("/frontend")
public class FrontendAccessLogController {

    private final FrontendAccessLogService frontendAccessLogService;

    public FrontendAccessLogController(FrontendAccessLogService frontendAccessLogService) {
        this.frontendAccessLogService = frontendAccessLogService;
    }

    /**
     * 记录前端访问日志。
     * 前端只需传 content（字符串，存入 request_params），
     * ip、user_agent、browser、os、device、operation_url 等由服务端自动获取/推导。
     *
     * 请求示例（POST JSON）：
     * {
     *   "content": "xxx",
     *   "operationType": "访问",
     *   "operationPage": "/home",
     *   "recordImageUrl": "https://xxx.png",
     *   "costTime": 120,
     *   "remark": "备注",
     *   "creator": "张三"
     * }
     */
    @SkipAuth
    @PostMapping(path = "/access-log", consumes = "application/json")
    public Result<String> record(@RequestBody FrontendAccessLogDTO dto, HttpServletRequest request) {
        String ip = resolveIp(request);
        String userAgent = request.getHeader("User-Agent");

        // 前端未传操作页面时，用请求地址兜底
        if (!StringUtils.hasText(dto.getOperationPage())) {
            dto.setOperationPage(buildOperationUrl(request));
        }

        String id = frontendAccessLogService.record(dto, ip, userAgent);

        return Result.success(id);
    }

    /**
     * 请求地址 = URI + 查询串
     */
    private String buildOperationUrl(HttpServletRequest request) {
        String url = request.getRequestURI();
        String query = request.getQueryString();
        return StringUtils.hasText(query) ? url + "?" + query : url;
    }

    /**
     * 解析访问 IP：优先取 X-Forwarded-For，其次 X-Real-IP，最后 getRemoteAddr
     */
    private String resolveIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            int idx = ip.indexOf(',');
            return normalizeIp(idx > 0 ? ip.substring(0, idx).trim() : ip.trim());
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return normalizeIp(ip.trim());
        }
        return normalizeIp(request.getRemoteAddr());
    }

    /**
     * 将 IPv6 回环地址（0:0:0:0:0:0:0:1 / ::1）归一化为 127.0.0.1，其余原样返回
     */
    private String normalizeIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return ip;
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }
}
