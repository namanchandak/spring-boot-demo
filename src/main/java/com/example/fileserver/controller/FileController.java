package com.example.fileserver.controller;

import com.example.fileserver.dto.DeleteResponse;
import com.example.fileserver.dto.FileMetadataResponse;
import com.example.fileserver.dto.FileUploadResponse;
import com.example.fileserver.repository.File;
import com.example.fileserver.service.StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    private final StorageService storageService;

    public FileController(StorageService storageService) {
        this.storageService = storageService;
    }

    @Operation(summary = "Health check.",
            description = "Returns 200 if the server is up.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Server is healthy! Shoot")
    })
    @GetMapping("/health")
    public ResponseEntity<Void> checkHealth() {
        int x = 10;
        System.out.println(x);
        return ResponseEntity.ok().build();


    }

    @Operation(summary = "Upload File",
            description = "Returns 200 if File uploaded Success",
            responses = {
                    @ApiResponse(responseCode = "200", description = "File uploaded")
            })
    @PostMapping("/")
    public ResponseEntity<FileUploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        File saved = storageService.store(file);
        FileUploadResponse response = new FileUploadResponse(
                saved.getId(),
                saved.getFileName(),
                saved.getBytes(),
                saved.getCreatedAt()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{fileId}/metadata")
    public ResponseEntity<FileMetadataResponse> getFileById(@PathVariable String fileId) {
        File file = storageService.fileMetaData(fileId);
        FileMetadataResponse response = new FileMetadataResponse(
                file.getId(),
                file.getFileName(),
                file.getBytes(),
                file.getCreatedAt()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<Resource> downloadFileById(@PathVariable String fileId) {
        Resource resource = storageService.loadAsResource(fileId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<DeleteResponse> deleteFile(@PathVariable String fileId) {
        storageService.deleteById(fileId);
        return ResponseEntity.ok(new DeleteResponse(fileId, "File deleted successfully."));
    }
}
