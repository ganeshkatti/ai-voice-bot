package com.ganesh.ai_voice_bot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiVoiceBotApplication {

	public static void main(String[] args) {

		SpringApplication.run(
				AiVoiceBotApplication.class,
				args
		);

		System.out.println(
				"AI VOICE BOT STARTED SUCCESSFULLY"
		);
	}
}
