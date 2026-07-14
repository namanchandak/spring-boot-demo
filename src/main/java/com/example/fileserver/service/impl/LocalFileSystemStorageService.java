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
import java.util.stream.Stream;
import org.springframework.core.io.Resource;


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
    public Resource loadAsResource(String fileId) {

        File Myfile = FileOps.findById(fileId).orElseThrow(() -> new StorageException("File not found"));
        String fileName = Myfile.getFileName();
        try {
            System.out.println("Reached here "+ fileName);

            Path file = load(fileName);


            System.out.println("Exists = " + Files.exists(file));

            System.out.println(file+ " -------file");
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
        return FileOps.findById(fileId).orElseThrow(() -> new StorageException("File not found"));

    }

    @Override
    public void deleteAll() {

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
        return;
    }

}
