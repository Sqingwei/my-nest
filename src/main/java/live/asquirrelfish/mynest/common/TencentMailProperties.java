package live.asquirrelfish.mynest.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 腾讯云邮件配置（对应 application.yml 的 tencent.mail）
 */
@Data
@Component
@ConfigurationProperties(prefix = "tencent.mail")
public class TencentMailProperties {

    /** 腾讯云密钥 SecretId */
    private String secretId;

    /** 腾讯云密钥 SecretKey */
    private String secretKey;

    /** 地域，默认 ap-guangzhou */
    private String region = "ap-guangzhou";

    /** 发件人名称 */
    private String fromName;

    /** 发件人地址 */
    private String fromAddress;

    /** 验证码邮件模板 ID */
    private Integer verifyCodeTemplateId;
}
