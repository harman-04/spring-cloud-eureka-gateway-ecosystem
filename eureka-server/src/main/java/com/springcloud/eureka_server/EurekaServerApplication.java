package com.springcloud.eureka_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * The Eureka Server acts as a Service Registry where all microservices
 * (like your Demo and Gateway services) will register themselves at startup.
 */
@SpringBootApplication
@EnableEurekaServer // This annotation transforms this standard Spring Boot app into a Eureka Service Registry
public class EurekaServerApplication {

    /**
     * The main method serves as the entry point for the application.
     * When this runs, the Eureka dashboard becomes available (usually at port 8761),
     * allowing you to monitor the status and instances of all connected microservices.
     */
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);

        System.out.println("----------------------------------------------------------");
        System.out.println(" Eureka Server is running! ");
        System.out.println(" Access the dashboard at: http://localhost:8761 ");
        System.out.println("----------------------------------------------------------");
    }

}