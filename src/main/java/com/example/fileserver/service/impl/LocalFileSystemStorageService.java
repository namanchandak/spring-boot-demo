package com.example.fileserver.service.impl;

import com.example.fileserver.exception.StorageException;
import com.example.fileserver.exception.StorageFileNotFoundException;
import com.example.fileserver.repository.File;
import com.example.fileserver.repository.FileRepository;
import com.example.fileserver.service.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import org.springframework.core.io.Resource;

@Service
public class LocalFileSystemStorageService implements StorageService {

    @Autowired
    private FileRepository FileOps;

    private final Path rootLocation = Paths.get("files");

    @Override
    public File store(MultipartFile file) {

        if (file.isEmpty()) {
            throw new StorageException("Failed to store empty file.");
        }

        Path destinationFile = this.rootLocation.resolve(
                        Paths.get(file.getOriginalFilename()))
                .normalize().toAbsolutePath();

        if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())) {
            throw new StorageException("Cannot store file outside current directory.");
        }

        if (file.getSize() > 100_000) {
            throw new StorageException("Large files are not allowed (max 100 KB).");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);

            File fileItem = new File();
            fileItem.setFileName(file.getOriginalFilename());
            fileItem.setCreatedAt(Instant.now());
            fileItem.setBytes(file.getSize());
            return FileOps.save(fileItem);

        } catch (IOException e) {
            throw new StorageException("Failed to store file: " + e.getMessage(), e);
        }
    }

    @Override
    public Resource loadAsResource(String fileId) {

        File Myfile = FileOps.findById(fileId).orElseThrow(() -> new StorageFileNotFoundException("No file with id " + fileId));

        String fileName = Myfile.getFileName();
        try {
//            System.out.println("Reached here "+ fileName);

            Path file = load(fileName);

            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            }
            else {
                throw new StorageFileNotFoundException(
                        "Could not read file: " + fileName);

            }
        }
        catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file: " + fileName, e);
        }
    }

    @Override
    public File fileMetaData(String fileId) {
        return FileOps.findById(fileId).orElseThrow(() -> new StorageFileNotFoundException("File not found"));

    }

    @Override
    public Path load(String filename) {
        return rootLocation.resolve(filename);
    }

    @Override
    public void deleteById(String fileId)
    {
        fileMetaData(fileId);

        FileOps.deleteById(fileId);
    }

}
