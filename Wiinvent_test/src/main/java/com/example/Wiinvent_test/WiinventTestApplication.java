package com.example.Wiinvent_test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WiinventTestApplication {

	public static void main(String[] args) {
		SpringApplication.run(WiinventTestApplication.class, args);
	}

}
