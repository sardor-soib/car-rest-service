package ua.foxminded.car_rest_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.ConfigurableEnvironment;

@SpringBootApplication
public class CarRestServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(CarRestServiceApplication.class);

    public static void main(String[] args) {
        log.info("Car Rest Service application is starting...");
        var context = SpringApplication.run(CarRestServiceApplication.class, args);
        ConfigurableEnvironment env = context.getEnvironment();
        log.info("Active profiles: {}", (Object) env.getActiveProfiles());
    }

}
