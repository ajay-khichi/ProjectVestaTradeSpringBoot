package com.ignishers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ProjectVestaTradeSpringBootApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProjectVestaTradeSpringBootApplication.class, args);
	}

}
