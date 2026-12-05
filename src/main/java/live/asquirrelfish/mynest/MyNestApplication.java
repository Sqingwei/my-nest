package live.asquirrelfish.mynest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MyNestApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyNestApplication.class, args);
    }

}
