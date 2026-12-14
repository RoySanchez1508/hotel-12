package com.rojasu.huesped;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.rojasu.huesped", "com.rojasu.commons"})
@EnableFeignClients(basePackages = "com.rojasu.huesped.client")
public class HuespedApplication {

	public static void main(String[] args) {
		SpringApplication.run(HuespedApplication.class, args);
	}

}
