package com.clipoteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ClipotecaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClipotecaApplication.class, args);
	}

}
