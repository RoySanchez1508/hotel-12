package com.rojasu.huesped;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.rojasu.huesped", "com.rojasu.commons"})
public class HuespedApplication {

	public static void main(String[] args) {
		SpringApplication.run(HuespedApplication.class, args);
	}

}
