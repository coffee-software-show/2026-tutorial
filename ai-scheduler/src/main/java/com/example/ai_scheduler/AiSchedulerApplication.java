package com.example.ai_scheduler;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@SpringBootApplication
public class AiSchedulerApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiSchedulerApplication.class, args);
	}

}

@Service
class SchedulerService {

	@McpTool (description = "schedule an apppoitment to pick up or adopt " +
			"an animal from a Pooch Palace location")
	Instant schedule(@McpToolParam int dogId) {
		var i = Instant.now().plus(3, ChronoUnit.DAYS);
		IO.println("scheduling " + dogId + " for " + i);
		return i;
	}

}