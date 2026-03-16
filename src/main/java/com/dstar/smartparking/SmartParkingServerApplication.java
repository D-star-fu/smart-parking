package com.dstar.smartparking;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.dstar.smartparking.mapper")
public class SmartParkingServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartParkingServerApplication.class, args);
    }
}