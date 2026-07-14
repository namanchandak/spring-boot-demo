package com.example.fileserver.controller;

import com.example.fileserver.repository.File;
import com.example.fileserver.service.StorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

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

    @GetMapping("/{fileId}/metadata")
    public ResponseEntity<File> getFileByID(@PathVariable String fileId)
    {
        File file = storageService.fileMetaData(fileId);

        if (file == null)
            return ResponseEntity.notFound().build();

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\""  + "\"").body(file);
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<Resource> downloadFileById(@PathVariable String fileId)
    {
        Resource file = storageService.loadAsResource(fileId);

        if (file == null)
            return ResponseEntity.notFound().build();

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + file.getFilename() + "\"").body(file);

    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Map<String, String>> deleteFile(@PathVariable String fileId)
    {
        storageService.deleteById(fileId);

        Map<String, String> response = Collections.singletonMap("message", "item with id" + fileId + " deleted successfully");

        return  ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + "\"").body(response);

    }

}
