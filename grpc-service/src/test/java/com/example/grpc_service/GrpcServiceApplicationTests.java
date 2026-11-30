package com.example.grpc_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.grpc.server.port=0")
class GrpcServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
