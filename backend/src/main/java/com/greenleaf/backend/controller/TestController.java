package com.greenleaf.backend.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @GetMapping("/ping")
    public String ping() {
        return "Pong! Backend is running at " + java.time.LocalDateTime.now();
    }
    
    @GetMapping("/hello")
    public String hello() {
        return "Hello from GreenLeaf Backend!";
    }
    
    @PostMapping("/echo")
    public String echo(@RequestBody String message) {
        return "Echo: " + message;
    }
}