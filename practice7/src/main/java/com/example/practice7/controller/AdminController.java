package com.example.practice7.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping
    public Map<String, String> admin() {
        return Map.of(
                "message", "Welcome, Admin!"
        );
    }
}