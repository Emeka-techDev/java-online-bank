package com.emeka.java_online_bank;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
@OpenAPIDefinition(
		info = @Info(
				title = "The Java Academy Bank pApp",
				description = "Backend Rest APIs for Java Online Bank",
				version = "v1.0", 
				contact = @Contact(
						name = "Genye Emeka Gilbert",
						email = "gilbertgenye4@gmail.com",
						url = "https://github.com/Emeka-techDev/java-online-bank"
				),
				license = @License(
						name = "The Online Bank ",
						url = "https://github.com/Emeka-techDev/java-online-bank"
				)

		),
		externalDocs =  @ExternalDocumentation(
				description = "The Online Java Bank App",
				url = "https://github.com/Emeka-techDev/java-online-bank"
		)
)
public class JavaOnlineBankApplication {

	public static void main(String[] args) {
		SpringApplication.run(JavaOnlineBankApplication.class, args);
	}

}
