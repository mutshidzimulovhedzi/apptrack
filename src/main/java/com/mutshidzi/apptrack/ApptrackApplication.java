package com.mutshidzi.apptrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // turns on the daily reminder job
public class ApptrackApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApptrackApplication.class, args);
	}

}
