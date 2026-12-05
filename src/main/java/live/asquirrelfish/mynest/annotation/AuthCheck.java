package live.asquirrelfish.mynest.annotation;

import live.asquirrelfish.mynest.enums.AuthLevel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口权限校验注解：标注在 Controller 方法上，声明该接口所需的最低用户等级。
 * 默认 ALL（全部登录用户）。
 *
 * 用法：
 *   @AuthCheck                       // 全部登录用户
 *   @AuthCheck(AuthLevel.FRIEND)     // 亲密 + 朋友
 *   @AuthCheck(AuthLevel.INTIMATE)   // 仅亲密用户
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthCheck {

    AuthLevel value() default AuthLevel.ALL;
}
