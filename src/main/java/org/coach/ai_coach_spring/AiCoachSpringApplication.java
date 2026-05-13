package org.coach.ai_coach_spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class AiCoachSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiCoachSpringApplication.class, args);
    }

}
