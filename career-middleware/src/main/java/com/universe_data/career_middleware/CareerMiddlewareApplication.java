package com.universe_data.career_middleware;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CareerMiddlewareApplication {

	public static void main(String[] args) {
		SpringApplication.run(CareerMiddlewareApplication.class, args);
	}

}
