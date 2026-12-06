package live.asquirrelfish.mynest.service.impl;

import live.asquirrelfish.mynest.common.BizException;
import live.asquirrelfish.mynest.common.LoginSecurityProperties;
import live.asquirrelfish.mynest.common.RedisUtil;
import live.asquirrelfish.mynest.dto.ChangePasswordDTO;
import live.asquirrelfish.mynest.dto.LoginResultDTO;
import live.asquirrelfish.mynest.dto.UserLoginDTO;
import live.asquirrelfish.mynest.dto.UserRegisterDTO;
import live.asquirrelfish.mynest.dto.UserUpdateDTO;
import live.asquirrelfish.mynest.entity.User;
import live.asquirrelfish.mynest.entity.UserLoginLog;
import live.asquirrelfish.mynest.enums.VerifyScene;
import live.asquirrelfish.mynest.mapper.UserLoginLogMapper;
import live.asquirrelfish.mynest.mapper.UserMapper;
import live.asquirrelfish.mynest.service.UserService;
import live.asquirrelfish.mynest.service.VerifyCodeService;
import live.asquirrelfish.mynest.util.GlobalIdUtil;
import live.asquirrelfish.mynest.util.TokenUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 用户 Service 实现
 */
@Service
public class UserServiceImpl implements UserService {

    /** 密码最小长度 */
    private static final int PASSWORD_MIN_LENGTH = 6;

    /** 邮箱格式校验正则 */
    private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    /** 短期 token（uuzlToken）有效期：2 小时 */
    private static final int UUZL_TOKEN_EXPIRE_HOURS = 2;

    /** 长期 token（rememberToken）有效期：30 天 */
    private static final int REMEMBER_TOKEN_EXPIRE_DAYS = 30;

    /** 记住我标记值 */
    private static final int REMEMBER_ME_YES = 1;

    /** 登录失败计数 Redis key 前缀 */
    private static final String LOGIN_FAIL_KEY_PREFIX = "login:fail:";

    /** 登录方式：邮箱 */
    private static final int LOGIN_TYPE_EMAIL = 2;

    /** 登录结果：成功 */
    private static final int LOGIN_RESULT_SUCCESS = 1;

    /** 登录结果：失败 */
    private static final int LOGIN_RESULT_FAIL = 0;

    private final UserMapper userMapper;
    private final UserLoginLogMapper userLoginLogMapper;
    private final VerifyCodeService verifyCodeService;
    private final RedisUtil redisUtil;
    private final LoginSecurityProperties loginSecurityProperties;

    /** BCrypt 密码加密器（强度默认 10） */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(UserMapper userMapper,
                           UserLoginLogMapper userLoginLogMapper,
                           VerifyCodeService verifyCodeService,
                           RedisUtil redisUtil,
                           LoginSecurityProperties loginSecurityProperties) {
        this.userMapper = userMapper;
        this.userLoginLogMapper = userLoginLogMapper;
        this.verifyCodeService = verifyCodeService;
        this.redisUtil = redisUtil;
        this.loginSecurityProperties = loginSecurityProperties;
    }

    @Override
    public String register(UserRegisterDTO dto, String ip) {
        String username = trimToNull(dto.getUsername());
        String phone = trimToNull(dto.getPhone());
        String email = trimToNull(dto.getEmail());
        String password = dto.getPassword();

        // 1. 基础校验
        if (!StringUtils.hasText(username)) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (!StringUtils.hasText(email)) {
            throw new IllegalArgumentException("邮箱不能为空");
        }
        if (!StringUtils.hasText(password) || password.length() < PASSWORD_MIN_LENGTH) {
            throw new IllegalArgumentException("密码长度不能少于 " + PASSWORD_MIN_LENGTH + " 位");
        }
        if (StringUtils.hasText(email) && !email.matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("邮箱格式不正确");
        }

        // 2. 唯一性校验（只查未删除的账号，注销后 username/phone/email 可复用）
        if (userMapper.selectByUsername(username) != null) {
            throw new IllegalArgumentException("该用户名已注册");
        }
//        if (StringUtils.hasText(phone) && userMapper.selectByPhone(phone) != null) {
//            throw new IllegalArgumentException("该手机号已注册");
//        }
        if (StringUtils.hasText(email) && userMapper.selectByEmail(email) != null) {
            throw new IllegalArgumentException("该邮箱已被注册");
        }

        // 3. 邮箱验证码校验（填了邮箱时必填，校验通过后一次性作废）
        if (StringUtils.hasText(email)) {
            if (!StringUtils.hasText(dto.getCode())) {
                throw new IllegalArgumentException("邮箱验证码不能为空");
            }
            verifyCodeService.verifyCode(VerifyScene.REGISTER.getCode(), email, dto.getCode());
        }

        // 4. 组装用户并插入
        User user = new User();
        user.setGlobalId(GlobalIdUtil.generate(username));
        user.setUsername(username);
        user.setPhone(phone);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setUserLevel(3);   // 默认外部用户
        user.setStatus(1);      // 正常
        user.setRegisterIp(ip);
        user.setCreator(username);
        user.setPasswordUpdateTime(LocalDateTime.now());
        user.setCreateTime(LocalDateTime.now());
        user.setDeleted(0);

        userMapper.insert(user);
        return user.getGlobalId();
    }

    @Override
    @Transactional(noRollbackFor = {BizException.class, IllegalArgumentException.class})
    public LoginResultDTO login(UserLoginDTO dto, String ip) {
        String email = trimToNull(dto.getEmail());
        String password = dto.getPassword();

        if (!StringUtils.hasText(email)) {
            throw new IllegalArgumentException("邮箱不能为空");
        }
        if (!StringUtils.hasText(password)) {
            throw new IllegalArgumentException("密码不能为空");
        }

        User user = userMapper.selectByEmail(email);
        if (user == null) {
            insertLoginLog(null, email, LOGIN_RESULT_FAIL, "用户不存在", ip);
            throw new IllegalArgumentException("邮箱或密码错误");
        }

        // 锁定检查：仍在锁定期内则返回剩余解锁秒数
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
            long remainSeconds = Duration.between(LocalDateTime.now(), user.getLockUntil()).getSeconds();
            insertLoginLog(user.getId(), email, LOGIN_RESULT_FAIL, "账号已锁定", ip);
            throw new BizException(423, "账号已锁定", remainSeconds);
        }
        // 锁定到期自动解锁（状态=锁定 且已过锁定截止时间）
        if (user.getStatus() != null && user.getStatus() == 2) {
            userMapper.updateUnlock(user.getGlobalId());
            user.setStatus(1);
            user.setLockUntil(null);
        }
        // 账号状态检查
        if (user.getStatus() == null || user.getStatus() != 1) {
            insertLoginLog(user.getId(), email, LOGIN_RESULT_FAIL, "账号已禁用", ip);
            throw new IllegalArgumentException("账号已被禁用或锁定");
        }

        // 密码校验
        if (!passwordEncoder.matches(password, user.getPassword())) {
            insertLoginLog(user.getId(), email, LOGIN_RESULT_FAIL, "密码错误", ip);
            handleLoginFail(user.getGlobalId(), email);
            throw new IllegalArgumentException("邮箱或密码错误");
        }

        // 登录成功：清锁定、更新最后登录时间/IP、记日志
        handleLoginSuccess(user.getGlobalId(), ip);
        insertLoginLog(user.getId(), email, LOGIN_RESULT_SUCCESS, null, ip);

        String globalId = user.getGlobalId();
        String uuzlToken = TokenUtil.generateToken();
        redisUtil.set(TokenUtil.uuzlKey(globalId), TokenUtil.sha256Hex(uuzlToken), UUZL_TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);

        LoginResultDTO result = new LoginResultDTO();
        result.setGlobalId(globalId);
        result.setUuzlToken(uuzlToken);

        boolean remember = dto.getRememberMe() != null && dto.getRememberMe() == REMEMBER_ME_YES;
        if (remember) {
            String rememberToken = TokenUtil.generateToken();
            redisUtil.set(TokenUtil.rememberKey(globalId), TokenUtil.sha256Hex(rememberToken), REMEMBER_TOKEN_EXPIRE_DAYS, TimeUnit.DAYS);
            result.setRememberToken(rememberToken);
        }
        return result;
    }

    @Override
    public String refresh(String globalId, String rememberToken) {
        if (!StringUtils.hasText(globalId) || !StringUtils.hasText(rememberToken)) {
            throw new BizException(401, "登录已过期，请重新登录");
        }
        String cachedHash = redisUtil.get(TokenUtil.rememberKey(globalId));
        if (cachedHash == null || !cachedHash.equals(TokenUtil.sha256Hex(rememberToken))) {
            throw new BizException(401, "登录已过期，请重新登录");
        }
        // 只换发短期 token，长期 token 保持原 30 天倒计时，不续期
        String newUuzlToken = TokenUtil.generateToken();
        redisUtil.set(TokenUtil.uuzlKey(globalId), TokenUtil.sha256Hex(newUuzlToken), UUZL_TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        return newUuzlToken;
    }

    @Override
    public void logout(String globalId) {
        if (StringUtils.hasText(globalId)) {
            redisUtil.delete(TokenUtil.uuzlKey(globalId));
            redisUtil.delete(TokenUtil.rememberKey(globalId));
        }
    }

    @Override
    public void update(UserUpdateDTO dto, String globalId) {
        String username = trimToNull(dto.getUsername());
        String email = trimToNull(dto.getEmail());
        String phone = trimToNull(dto.getPhone());

        if (!StringUtils.hasText(username) && !StringUtils.hasText(email) && !StringUtils.hasText(phone)) {
            throw new IllegalArgumentException("没有要更新的内容");
        }
        if (!StringUtils.hasText(globalId)) {
            throw new BizException(401, "未登录");
        }

        User current = userMapper.selectByGlobalId(globalId);
        if (current == null) {
            throw new BizException(401, "用户不存在");
        }

        User update = new User();
        update.setGlobalId(globalId);

        if (StringUtils.hasText(username)) {
            if (!username.equals(current.getUsername()) && userMapper.selectByUsername(username) != null) {
                throw new IllegalArgumentException("该用户名已注册");
            }
            update.setUsername(username);
        }
        if (StringUtils.hasText(email)) {
            if (!email.matches(EMAIL_REGEX)) {
                throw new IllegalArgumentException("邮箱格式不正确");
            }
            if (!email.equals(current.getEmail())) {
                // 更换邮箱需要新邮箱的验证码
                if (!StringUtils.hasText(dto.getCode())) {
                    throw new IllegalArgumentException("邮箱验证码不能为空");
                }
                if (userMapper.selectByEmail(email) != null) {
                    throw new IllegalArgumentException("该邮箱已被注册");
                }
                verifyCodeService.verifyCode(VerifyScene.CHANGE_EMAIL.getCode(), email, dto.getCode());
            }
            update.setEmail(email);
        }
        if (StringUtils.hasText(phone)) {
            if (!phone.equals(current.getPhone()) && userMapper.selectByPhone(phone) != null) {
                throw new IllegalArgumentException("该手机号已注册");
            }
            update.setPhone(phone);
        }

        userMapper.updateUser(update);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordDTO dto) {
        String email = trimToNull(dto.getEmail());
        String code = dto.getCode();
        String newPassword = dto.getNewPassword();

        if (!StringUtils.hasText(email)) {
            throw new IllegalArgumentException("邮箱不能为空");
        }
        if (!StringUtils.hasText(code)) {
            throw new IllegalArgumentException("验证码不能为空");
        }
        if (!StringUtils.hasText(newPassword) || newPassword.length() < PASSWORD_MIN_LENGTH) {
            throw new IllegalArgumentException("密码长度不能少于 " + PASSWORD_MIN_LENGTH + " 位");
        }

        User user = userMapper.selectByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("该邮箱未注册");
        }

        // 新密码不能与当前密码相同
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("新密码不能与旧密码相同");
        }

        // 校验验证码（reset_password 场景），通过后一次性作废
        verifyCodeService.verifyCode(VerifyScene.RESET_PASSWORD.getCode(), email, code);

        // 若账号被锁定，重置密码后解除锁定
        if (user.getStatus() != null && user.getStatus() == 2) {
            userMapper.updateUnlock(user.getGlobalId());
        }

        userMapper.updatePassword(user.getGlobalId(), passwordEncoder.encode(newPassword), LocalDateTime.now());
    }

    /** 登录失败：Redis 计数（窗口可配），达到上限则锁定账号 */
    private void handleLoginFail(String globalId, String email) {
        String key = LOGIN_FAIL_KEY_PREFIX + email;
        Long count = redisUtil.increment(key);
        if (count != null && count == 1L) {
            // 首次失败才设置计数窗口，后续失败沿用原窗口
            redisUtil.expire(key, loginSecurityProperties.getFailWindowSeconds(), TimeUnit.SECONDS);
        }
        if (count != null && count >= loginSecurityProperties.getFailMax()) {
            LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(loginSecurityProperties.getLockMinutes());
            userMapper.updateLock(globalId, lockUntil);
            throw new BizException(423, "账号已锁定", loginSecurityProperties.getLockMinutes() * 60);
        }
    }

    /** 登录成功：清锁定，更新最后登录时间与 IP */
    private void handleLoginSuccess(String globalId, String ip) {
        userMapper.updateLoginSuccess(globalId, LocalDateTime.now(), ip);
    }

    /** 记录登录日志 */
    private void insertLoginLog(Long userId, String account, Integer result, String failReason, String ip) {
        UserLoginLog log = new UserLoginLog();
        log.setId(UUID.randomUUID().toString());
        log.setUserId(userId);
        log.setAccount(account);
        log.setLoginType(LOGIN_TYPE_EMAIL);
        log.setResult(result);
        log.setFailReason(failReason);
        log.setIp(ip);
        log.setCreateTime(LocalDateTime.now());
        userLoginLogMapper.insert(log);
    }

    /** 去空：null 或纯空白都归为 null */
    private String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
