package com.admin.backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan
// 意思是：这是启动类，Spring Boot 从这里开始扫描整个项目
@SpringBootApplication
// 告诉 MyBatis-Plus 去哪里找 Mapper 接口
@MapperScan("com.admin.backend.mapper")
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
