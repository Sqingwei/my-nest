package live.asquirrelfish.mynest.aspect;

import jakarta.servlet.http.HttpServletRequest;
import live.asquirrelfish.mynest.common.BizException;
import live.asquirrelfish.mynest.common.RedisUtil;
import live.asquirrelfish.mynest.util.GidResolver;
import live.asquirrelfish.mynest.util.TokenResolver;
import live.asquirrelfish.mynest.util.TokenUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 认证切面：校验短期 uuzlToken 是否有效（未过期）。
 * 范围：所有 Controller，排除标注 @SkipAuth 的公开接口。
 * gid 从 header「globalId」/cookie「globalId」取；token 从 header「uuzlToken」/cookie「uuzlToken」取。
 */
@Aspect
@Order(1)
@Component
public class SysAspect {

    private final RedisUtil redisUtil;

    public SysAspect(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }

    @Around(
        "execution(* live.asquirrelfish.mynest.controller..*.*(..)) "
        + "&& !@annotation(live.asquirrelfish.mynest.annotation.SkipAuth)"
    )
    public Object validateToken(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BizException(401, "未登录");
        }
        HttpServletRequest request = attributes.getRequest();

        String globalId = GidResolver.resolve(request);
        String uuzlToken = TokenResolver.resolveUuzlToken(request);
        if (!StringUtils.hasText(globalId) || !StringUtils.hasText(uuzlToken)) {
            throw new BizException(401, "未登录");
        }

        String cachedHash = redisUtil.get(TokenUtil.uuzlKey(globalId));
        if (cachedHash == null) {
            throw new BizException(401, "登录已过期，请重新登录");
        }
        if (!cachedHash.equals(TokenUtil.sha256Hex(uuzlToken))) {
            throw new BizException(401, "登录已过期，请重新登录");
        }
        return joinPoint.proceed();
    }
}
