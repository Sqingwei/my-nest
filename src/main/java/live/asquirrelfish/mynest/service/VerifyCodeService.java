package live.asquirrelfish.mynest.service;

/**
 * 邮箱验证码服务：负责验证码的发送与校验。
 */
public interface VerifyCodeService {

    /**
     * 生成验证码、写入 Redis（带有效期）并发送到指定邮箱。
     *
     * @param scene 场景（register / login / reset_password 等），为空时默认 register
     * @param email 收件人邮箱
     */
    void sendCode(String scene, String email);

    /**
     * 校验验证码：与 Redis 中存储的验证码比对，一致则校验通过并一次性作废；否则抛异常。
     *
     * @param scene 场景
     * @param email 邮箱
     * @param code  用户输入的验证码
     */
    void verifyCode(String scene, String email, String code);
}
