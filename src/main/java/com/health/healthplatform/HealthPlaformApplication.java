package com.health.healthplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.health.healthplatform.mapper")
public class HealthPlaformApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthPlaformApplication.class, args);
    }

}
