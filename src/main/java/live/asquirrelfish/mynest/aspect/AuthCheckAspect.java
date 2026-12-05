package live.asquirrelfish.mynest.aspect;

import jakarta.servlet.http.HttpServletRequest;
import live.asquirrelfish.mynest.annotation.AuthCheck;
import live.asquirrelfish.mynest.common.BizException;
import live.asquirrelfish.mynest.entity.User;
import live.asquirrelfish.mynest.mapper.UserMapper;
import live.asquirrelfish.mynest.util.GidResolver;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 权限校验切面：读取方法上的 @AuthCheck，按 globalid 查库取用户等级并比对。
 * gid 从 header「globalid」取，没有则从 cookie「globalid」取，通过则放行。
 * 顺序在 SysAspect（token 校验）之后。
 */
@Aspect
@Order(2)
@Component
public class AuthCheckAspect {

    private final UserMapper userMapper;

    public AuthCheckAspect(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Around("@annotation(authCheck)")
    public Object check(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BizException(401, "未登录");
        }
        HttpServletRequest request = attributes.getRequest();

        String globalId = GidResolver.resolve(request);
        if (!StringUtils.hasText(globalId)) {
            throw new BizException(401, "未登录");
        }

        User user = userMapper.selectByGlobalId(globalId);
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(403, "账号已被禁用或锁定");
        }
        if (user.getUserLevel() == null || user.getUserLevel() > authCheck.value().getMinLevel()) {
            throw new BizException(403, "无权限访问");
        }

        return joinPoint.proceed();
    }
}
