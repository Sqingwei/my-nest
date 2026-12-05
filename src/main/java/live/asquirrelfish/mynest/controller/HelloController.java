package live.asquirrelfish.mynest.controller;

import live.asquirrelfish.mynest.annotation.AuthCheck;
import live.asquirrelfish.mynest.annotation.SkipAuth;
import live.asquirrelfish.mynest.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试用 Hello 接口
 */
@RestController
public class HelloController {

    @AuthCheck
    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("hello");
    }
}
