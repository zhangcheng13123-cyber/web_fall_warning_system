package com.hzu.fallguard;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.hzu.fallguard.mapper")
public class FallGuardApplication {

    public static void main(String[] args) {
        SpringApplication.run(FallGuardApplication.class, args);
    }
}
