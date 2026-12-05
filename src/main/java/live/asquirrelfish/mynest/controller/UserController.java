package live.asquirrelfish.mynest.controller;

import jakarta.servlet.http.HttpServletRequest;
import live.asquirrelfish.mynest.annotation.AuthCheck;
import live.asquirrelfish.mynest.annotation.SkipAuth;
import live.asquirrelfish.mynest.common.Result;
import live.asquirrelfish.mynest.dto.ChangePasswordDTO;
import live.asquirrelfish.mynest.dto.LoginResultDTO;
import live.asquirrelfish.mynest.dto.UserLoginDTO;
import live.asquirrelfish.mynest.dto.UserRegisterDTO;
import live.asquirrelfish.mynest.dto.UserUpdateDTO;
import live.asquirrelfish.mynest.dto.VerifyCodeDTO;
import live.asquirrelfish.mynest.service.UserService;
import live.asquirrelfish.mynest.service.VerifyCodeService;
import live.asquirrelfish.mynest.util.GidResolver;
import live.asquirrelfish.mynest.util.IpUtil;
import live.asquirrelfish.mynest.util.TokenResolver;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户 Controller
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final VerifyCodeService verifyCodeService;

    public UserController(UserService userService, VerifyCodeService verifyCodeService) {
        this.userService = userService;
        this.verifyCodeService = verifyCodeService;
    }

    @SkipAuth
    @PostMapping(path = "/register", consumes = "application/json")
    public Result<String> register(@RequestBody UserRegisterDTO dto, HttpServletRequest request) {
        String ip = IpUtil.resolve(request);
        String globalId = userService.register(dto, ip);
        return Result.success(globalId);
    }

    @SkipAuth
    @PostMapping(path = "/verify-code", consumes = "application/json")
    public Result<Void> sendVerifyCode(@RequestBody VerifyCodeDTO dto) {
        verifyCodeService.sendCode(dto.getScene(), dto.getEmail());
        return Result.success();
    }

    @SkipAuth
    @PostMapping(path = "/login", consumes = "application/json")
    public Result<LoginResultDTO> login(@RequestBody UserLoginDTO dto, HttpServletRequest request) {
        String ip = IpUtil.resolve(request);
        return Result.success(userService.login(dto, ip));
    }

    @SkipAuth
    @PostMapping(path = "/refresh")
    public Result<String> refresh(HttpServletRequest request) {
        String globalId = GidResolver.resolve(request);
        String rememberToken = TokenResolver.resolveRememberToken(request);
        return Result.success(userService.refresh(globalId, rememberToken));
    }

    @PostMapping(path = "/logout")
    public Result<Void> logout(HttpServletRequest request) {
        userService.logout(GidResolver.resolve(request));
        return Result.success();
    }

    @AuthCheck
    @PostMapping(path = "/update", consumes = "application/json")
    public Result<Void> update(@RequestBody UserUpdateDTO dto, HttpServletRequest request) {
        String globalId = GidResolver.resolve(request);
        userService.update(dto, globalId);
        return Result.success();
    }

    @SkipAuth
    @PostMapping(path = "/forgot-password", consumes = "application/json")
    public Result<Void> forgotPassword(@RequestBody ChangePasswordDTO dto) {
        userService.changePassword(dto);
        return Result.success();
    }
}
