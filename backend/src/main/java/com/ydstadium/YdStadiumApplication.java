package com.ydstadium;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.ydstadium.mapper")
public class YdStadiumApplication {

    public static void main(String[] args) {
        SpringApplication.run(YdStadiumApplication.class, args);
    }
}
