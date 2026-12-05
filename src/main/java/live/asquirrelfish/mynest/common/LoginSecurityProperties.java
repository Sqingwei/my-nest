package live.asquirrelfish.mynest.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 登录安全配置（防爆破参数），对应 application.yml 的 login.security
 */
@Data
@Component
@ConfigurationProperties(prefix = "login.security")
public class LoginSecurityProperties {

    /** 失败计数窗口内允许的最大失败次数 */
    private int failMax = 5;

    /** 失败计数窗口（秒） */
    private long failWindowSeconds = 60;

    /** 达到失败上限后的锁定时长（分钟） */
    private long lockMinutes = 30;
}
