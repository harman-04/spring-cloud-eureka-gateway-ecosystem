package com.springcloud.demo_microservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/demo")
public class DemoController {

    @GetMapping("/welcome")
    public ResponseEntity<String> getAnonymous(){
        return ResponseEntity.ok("Welcome to the demo application call through gateway with eureka server");
    }
}
