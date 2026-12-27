package com.example.DOSHIK;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // Разрешаем фоновые таймеры для Пинг-Понга
public class DoshikApplication {

    public static void main(String[] args) {
        SpringApplication.run(DoshikApplication.class, args);
    }
}