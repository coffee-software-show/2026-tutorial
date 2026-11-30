package com.example.http_service;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GraphqlServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(GraphqlServiceApplication.class, args);
	}

}
