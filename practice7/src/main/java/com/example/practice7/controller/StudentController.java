package com.example.practice7.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @GetMapping
    public Map<String, String> student() {
        return Map.of("message", "Welcome, Student!");
    }
}