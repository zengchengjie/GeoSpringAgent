package com.geo.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class GeoAgentApplication {
    public static void main(String[] args) {
        SpringApplication.run(GeoAgentApplication.class, args);
    }
}
