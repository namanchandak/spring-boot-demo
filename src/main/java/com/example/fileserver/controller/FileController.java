package com.example.fileserver.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    @GetMapping("/health")
    public void checkHealth()
    {
        System.out.println("Server Health is fine");
    }
}
