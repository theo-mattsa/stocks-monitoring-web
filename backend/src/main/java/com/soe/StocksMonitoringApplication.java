package com.soe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StocksMonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(StocksMonitoringApplication.class, args);
    }
}
