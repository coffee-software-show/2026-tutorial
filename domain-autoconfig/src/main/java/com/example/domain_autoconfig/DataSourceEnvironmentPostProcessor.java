package com.example.domain_autoconfig;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

/**
 * registers the standard properties for my local datasource
 */
class DataSourceEnvironmentPostProcessor implements EnvironmentPostProcessor {

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {

		var map = Map.<String, Object>of("spring.datasource.connection-fetch", "lazy", "spring.elasticsearch.uris",
				"http://localhost:9200", "spring.threads.virtual.enabled", "true", "spring.datasource.url",
				"jdbc:postgresql://localhost/mydatabase", "spring.datasource.username", "myuser",
				"spring.datasource.password", "secret");

		var tutorial = new MapPropertySource("tutorial", map);
		environment.getPropertySources().addLast(tutorial);

	}

}
