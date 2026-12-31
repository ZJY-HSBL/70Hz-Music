package com.example.musicserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.musicserver.mapper")
public class MusicserverApplication {

    public static void main(String[] args) {

        SpringApplication.run(MusicserverApplication.class, args);
    }
}
