package com.eqwl.pv;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 光伏模块单体应用入口（路线 A：单个 Spring Boot 应用承载光伏模块全部后端能力）。
 * <p>依据：《光伏模块开发实施方案 V1.0》5.1 / 5.2。</p>
 */
@SpringBootApplication
@MapperScan("com.eqwl.pv.mapper")
public class PvApplication {

    public static void main(String[] args) {
        SpringApplication.run(PvApplication.class, args);
    }
}