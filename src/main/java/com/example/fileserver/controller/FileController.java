package com.example.fileserver.controller;


import com.example.fileserver.repository.FileRepository;
import com.example.fileserver.service.StorageService;
import com.example.fileserver.service.impl.LocalFileSystemStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    private final StorageService storageService;

    public FileController(StorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/health")
    public void checkHealth()
    {
        System.out.println("Server Health is fine");
    }

    @PostMapping("/")
    public void UploadFile(@RequestParam("file") MultipartFile file)
    {
        storageService.store(file);

        System.out.println("File Uploaded Successfully");

    }
}
