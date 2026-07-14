package com.example.fileserver.service.impl;

import com.example.fileserver.exception.StorageException;
import com.example.fileserver.repository.File;
import com.example.fileserver.repository.FileRepository;
import com.example.fileserver.service.StorageService;
import org.apache.tomcat.util.http.fileupload.FileItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Stream;


@Service
public class LocalFileSystemStorageService implements StorageService {

    @Autowired
    private FileRepository FileOps;

    private final Path rootLocation = Paths.get("files");

    @Override
    public void init() {

    }

    @Override
    public void store(MultipartFile file){



        if (file.isEmpty()) {
            throw new StorageException("Failed to store empty file.");
        }
        Path destinationFile = this.rootLocation.resolve(
                        Paths.get(file.getOriginalFilename()))
                .normalize().toAbsolutePath();

        if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())) {
            // This is a security check
            throw new StorageException(
                    "Cannot store file outside current directory.");
        }
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destinationFile,
                    StandardCopyOption.REPLACE_EXISTING);

            File fileItem = new File();
            fileItem.setFileName(file.getOriginalFilename());
            fileItem.setCreatedAt(Instant.now());
            fileItem.setBytes(file.getSize());
            FileOps.save(fileItem);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public Stream<Path> loadAll() {
        return Stream.empty();
    }

    @Override
    public Path load(String filename) {
        return null;
    }

    @Override
    public File loadAsResource(String fileId) {
        return FileOps.findById(fileId).orElseThrow(() -> new StorageException("File not found"));

    }

    @Override
    public void deleteAll() {

    }

}
