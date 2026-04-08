package com.bookmark.manager;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.bookmark.manager.mapper")
public class BookmarkManagerApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookmarkManagerApplication.class, args);
    }
}
