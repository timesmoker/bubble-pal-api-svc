package com.oinkvalley.bubble_pal_api;

import com.oinkvalley.bubble_pal_api.config.BubbleProperties;
import com.oinkvalley.bubble_pal_api.config.ServiceProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/** bubble-pal-api 진입점. */
@SpringBootApplication
@EnableConfigurationProperties({BubbleProperties.class, ServiceProperties.class})
public class BubblePalApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(BubblePalApiApplication.class, args);
	}
}
