package com.campus.im;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 服务器端启动类
 * <p>
 * Spring Boot 应用入口，负责启动 HTTP 服务（端口 8081）和 Netty WebSocket 服务（端口 8080）。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@SpringBootApplication
@MapperScan("com.campus.im.mapper")
public class ServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }
}
