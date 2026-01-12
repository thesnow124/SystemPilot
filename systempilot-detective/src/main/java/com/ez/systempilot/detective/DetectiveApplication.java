package com.ez.systempilot.detective;

import com.ez.systempilot.config.AiClientConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
@Import(AiClientConfig.class)
public class DetectiveApplication {

    public static void main(String[] args) {
        SpringApplication.run(DetectiveApplication.class, args);
    }
}
