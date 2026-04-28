package com.tilecraft;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TileCraftApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(TileCraftApplication.class, args);
        System.out.println("======================================");
        System.out.println("  TileCraft Backend 已启动!");
        System.out.println("  端口: 8080");
        System.out.println("======================================");
    }
}
