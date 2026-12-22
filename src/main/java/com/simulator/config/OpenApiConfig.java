package com.simulator.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI marketSimulatorOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Market Simulator Service API")
                        .description("Owner/Admin Market Simulator microservice that generates live stock prices and publishes them to Kafka (stock-price-updates).")
                        .version("1.0.0"));
    }
}
