package live.asquirrelfish.mynest.common;

import live.asquirrelfish.mynest.common.feign.TencentSesClient;
import lombok.Data;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 腾讯云邮件推送（SES）公共方法，基于 Feign 调用。
 * 文档：https://cloud.tencent.com/document/api/1288/63481
 */
@Component
public class TencentMailSender {

    private static final String ACTION_CREATE_TEMPLATE = "CreateEmailTemplate";
    private static final String ACTION_BATCH_SEND = "BatchSendEmail";
    private static final String ACTION_SEND_EMAIL = "SendEmail";

    private final TencentMailProperties properties;
    private final TencentSesClient tencentSesClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TencentMailSender(TencentMailProperties properties, TencentSesClient tencentSesClient) {
        this.properties = properties;
        this.tencentSesClient = tencentSesClient;
    }

    /**
     * 创建邮件模板（HTML 或文本，内容会 base64 编码）。
     * 模板创建一次、审核通过后一直复用，发信时传返回的 templateId 即可，无需每次重建。
     *
     * @param request 模板名称 + 内容（html / text 至少一个）
     * @return 模板 ID（TemplateID）
     */
    public int createTemplate(CreateTemplateRequest request) {
        validateConfig();
        if (request == null || isBlank(request.getTemplateName())) {
            throw new IllegalArgumentException("templateName（模板名称）不能为空");
        }
        if (isBlank(request.getHtml()) && isBlank(request.getText())) {
            throw new IllegalArgumentException("html 和 text 至少填一个");
        }

        Map<String, Object> content = new TreeMap<>();
        if (!isBlank(request.getHtml())) {
            content.put("Html", base64(request.getHtml()));
        }
        if (!isBlank(request.getText())) {
            content.put("Text", base64(request.getText()));
        }

        Map<String, Object> body = new TreeMap<>();
        body.put("TemplateName", request.getTemplateName());
        body.put("TemplateContent", content);

        JsonNode response = parseResponse(call(ACTION_CREATE_TEMPLATE, body));
        return response.path("TemplateID").asInt();
    }

    /**
     * 批量发送邮件（基于收件人列表 + 模板）
     *
     * @param request 发送参数
     * @return 发送任务 ID（TaskId）
     */
    public long batchSendEmail(BatchSendEmailRequest request) {
        validateConfig();
        validateBatchSendRequest(request);

        Map<String, Object> body = new TreeMap<>();
        body.put("FromEmailAddress", buildFromAddress());
        body.put("ReceiverId", request.getReceiverId());
        body.put("Subject", request.getSubject());
        body.put("TaskType", request.getTaskType());
        if (!isBlank(request.getReplyToAddresses())) {
            body.put("ReplyToAddresses", request.getReplyToAddresses());
        }
        Map<String, Object> template = new TreeMap<>();
        template.put("TemplateID", request.getTemplateId());
        if (!isBlank(request.getTemplateData())) {
            template.put("TemplateData", request.getTemplateData());
        }
        body.put("Template", template);
        if (request.getAdLocation() != null) {
            body.put("ADLocation", request.getAdLocation());
        }

        JsonNode response = parseResponse(call(ACTION_BATCH_SEND, body));
        return response.path("TaskId").asLong();
    }

    /**
     * 发送验证码邮件（使用配置的验证码模板，默认主题「验证码」）
     *
     * @param to   收件人邮箱
     * @param code 验证码
     * @return 消息 ID（MessageId）
     */
    public String sendVerifyCode(String to, String code) {
        return sendVerifyCode(to, "验证码", code);
    }

    /**
     * 发送验证码邮件（使用配置的验证码模板，可自定义主题）
     *
     * @param to      收件人邮箱
     * @param subject 邮件主题
     * @param code    验证码
     * @return 消息 ID（MessageId）
     */
    public String sendVerifyCode(String to, String subject, String code) {
        validateConfig();
        if (isBlank(to)) {
            throw new IllegalArgumentException("收件人邮箱不能为空");
        }
        if (isBlank(code)) {
            throw new IllegalArgumentException("验证码不能为空");
        }
        if (properties.getVerifyCodeTemplateId() == null) {
            throw new IllegalStateException("请先在配置文件中填写 tencent.mail.verify-code-template-id");
        }

        try {
            Map<String, Object> data = new TreeMap<>();
            data.put("code", code);
            String templateData = objectMapper.writeValueAsString(data);

            Map<String, Object> template = new TreeMap<>();
            template.put("TemplateID", properties.getVerifyCodeTemplateId());
            template.put("TemplateData", templateData);

            Map<String, Object> body = new TreeMap<>();
            body.put("FromEmailAddress", buildFromAddress());
            body.put("Destination", List.of(to));
            body.put("Subject", isBlank(subject) ? "验证码" : subject);
            body.put("TriggerType", 1);
            body.put("Template", template);

            JsonNode response = parseResponse(call(ACTION_SEND_EMAIL, body));
            return response.path("MessageId").asText();
        } catch (Exception e) {
            throw new RuntimeException("发送验证码邮件失败：" + e.getMessage(), e);
        }
    }

    private String call(String action, Map<String, Object> body) {
        try {
            return tencentSesClient.call(objectMapper.writeValueAsString(body), action);
        } catch (Exception e) {
            throw new RuntimeException("调用腾讯云接口 " + action + " 失败：" + e.getMessage(), e);
        }
    }

    private JsonNode parseResponse(String resp) {
        JsonNode root;
        try {
            root = objectMapper.readTree(resp);
        } catch (Exception e) {
            throw new RuntimeException("解析腾讯云响应失败：" + e.getMessage(), e);
        }
        JsonNode response = root.get("Response");
        if (response == null) {
            throw new RuntimeException("响应格式异常：" + resp);
        }
        JsonNode error = response.get("Error");
        if (error != null) {
            throw new RuntimeException("腾讯云返回错误 ["
                    + error.path("Code").asText() + "] "
                    + error.path("Message").asText());
        }
        return response;
    }

    private void validateConfig() {
        if (isBlank(properties.getSecretId()) || isBlank(properties.getSecretKey())) {
            throw new IllegalStateException("请先在配置文件中填写 tencent.mail.secret-id / secret-key");
        }
        if (isBlank(properties.getFromAddress())) {
            throw new IllegalStateException("请先在配置文件中填写 tencent.mail.from-address");
        }
    }

    private void validateBatchSendRequest(BatchSendEmailRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("发送参数不能为空");
        }
        if (request.getReceiverId() == null) {
            throw new IllegalArgumentException("receiverId（收件人列表ID）不能为空");
        }
        if (isBlank(request.getSubject())) {
            throw new IllegalArgumentException("subject（邮件主题）不能为空");
        }
        if (request.getTaskType() == null) {
            throw new IllegalArgumentException("taskType（任务类型）不能为空");
        }
        if (request.getTemplateId() == null) {
            throw new IllegalArgumentException("templateId（模板ID）不能为空");
        }
    }

    /** 发件人 = 名称 <地址>，如「宋鼠桂鱼 <songshu@mail.asquirrelfish.live>」 */
    private String buildFromAddress() {
        if (isBlank(properties.getFromName())) {
            return properties.getFromAddress();
        }
        return properties.getFromName() + " <" + properties.getFromAddress() + ">";
    }

    private static String base64(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /** 创建模板请求参数 */
    @Data
    public static class CreateTemplateRequest {
        /** 模板名称（必填） */
        private String templateName;
        /** HTML 内容（原始，内部会 base64 编码；与 text 二选一） */
        private String html;
        /** 文本内容（原始，内部会 base64 编码；与 html 二选一） */
        private String text;
    }

    /** 批量发送请求参数 */
    @Data
    public static class BatchSendEmailRequest {
        /** 收件人列表 ID（必填，先通过 CreateReceiver 创建） */
        private Integer receiverId;
        /** 邮件主题（必填） */
        private String subject;
        /** 任务类型：1立即发送 2定时发送 3周期发送（必填） */
        private Integer taskType;
        /** 模板 ID（必填，通过 createTemplate 或控制台创建得到） */
        private Integer templateId;
        /** 模板变量（JSON 字符串，可选） */
        private String templateData;
        /** 回复地址（可选） */
        private String replyToAddresses;
        /** 广告标识：0不加 1主题前 2主题后（可选） */
        private Integer adLocation;
    }
}
