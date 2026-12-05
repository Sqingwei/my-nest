package live.asquirrelfish.mynest.service.impl;

import live.asquirrelfish.mynest.common.RedisUtil;
import live.asquirrelfish.mynest.common.TencentMailSender;
import live.asquirrelfish.mynest.enums.VerifyScene;
import live.asquirrelfish.mynest.mapper.UserMapper;
import live.asquirrelfish.mynest.service.VerifyCodeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

/**
 * 邮箱验证码服务实现。
 * 验证码 6 位数字，有效期 5 分钟，校验通过后立即删除（一次性）。
 */
@Service
public class VerifyCodeServiceImpl implements VerifyCodeService {

    /** 验证码有效期（分钟） */
    private static final long CODE_EXPIRE_MINUTES = 5;

    /** Redis key 前缀，完整 key 形如 verify:code:register:zhangsan@example.com */
    private static final String KEY_PREFIX = "verify:code:";

    private final RedisUtil redisUtil;
    private final TencentMailSender tencentMailSender;
    private final UserMapper userMapper;
    private final SecureRandom secureRandom = new SecureRandom();

    public VerifyCodeServiceImpl(RedisUtil redisUtil, TencentMailSender tencentMailSender, UserMapper userMapper) {
        this.redisUtil = redisUtil;
        this.tencentMailSender = tencentMailSender;
        this.userMapper = userMapper;
    }

    @Override
    public void sendCode(String scene, String email) {
        if (!StringUtils.hasText(email)) {
            throw new IllegalArgumentException("邮箱不能为空");
        }
        VerifyScene verifyScene = resolve(scene);

        // 按场景校验邮箱状态，不满足则拒绝、不发邮件
        switch (verifyScene) {
            // 注册 / 更换邮箱：邮箱必须未被占用
            case REGISTER, CHANGE_EMAIL -> {
                if (userMapper.selectByEmail(email) != null) {
                    throw new IllegalArgumentException("该邮箱已被注册");
                }
            }
            // 登录 / 重置密码：邮箱必须已注册
            case LOGIN, RESET_PASSWORD -> {
                if (userMapper.selectByEmail(email) == null) {
                    throw new IllegalArgumentException("该邮箱未注册");
                }
            }
        }

        String code = generateCode();
        redisUtil.set(buildKey(verifyScene.getCode(), email), code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        tencentMailSender.sendVerifyCode(email, verifyScene.getLabel() + "验证码", code);
    }

    @Override
    public void verifyCode(String scene, String email, String code) {
        if (!StringUtils.hasText(code)) {
            throw new IllegalArgumentException("验证码不能为空");
        }
        VerifyScene verifyScene = resolve(scene);

        String cached = redisUtil.get(buildKey(verifyScene.getCode(), email));
        if (cached == null || !cached.equals(code)) {
            throw new IllegalArgumentException("验证码错误或已过期");
        }
        // 一次性使用：校验通过后立即删除
        redisUtil.delete(buildKey(verifyScene.getCode(), email));
    }

    /** 场景解析：为空或未匹配到时默认注册场景 */
    private VerifyScene resolve(String scene) {
        VerifyScene s = VerifyScene.fromCode(scene);
        return s != null ? s : VerifyScene.REGISTER;
    }

    /** 生成 6 位数字验证码（SecureRandom，避免 Math.random 可预测） */
    private String generateCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }

    private String buildKey(String scene, String email) {
        return KEY_PREFIX + scene + ":" + email;
    }
}
