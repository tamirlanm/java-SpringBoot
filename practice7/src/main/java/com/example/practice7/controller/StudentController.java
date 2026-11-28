package com.example.practice7.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    @GetMapping
    public Map<String, String> student() {
        return Map.of("message", "Welcome, Student!");
    }
}