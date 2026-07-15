package com.api.pdfapi;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication(scanBasePackages = "com.api.pdfapi")
@EnableCaching
public class Application {

    public static void main(String[] args) {
        try {
            Dotenv dotenv = Dotenv.configure().load();
            dotenv.entries().forEach(entry ->
                System.setProperty(entry.getKey(), entry.getValue())
            );
        } catch (Exception e) {
        }

        SpringApplication.run(Application.class, args);
    }
}
