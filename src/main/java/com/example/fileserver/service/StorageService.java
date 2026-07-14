package com.example.fileserver.service;

import com.example.fileserver.repository.File;
import org.apache.tomcat.util.http.fileupload.FileItem;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.core.io.Resource;

public interface StorageService{

//    void init();

    void store(MultipartFile file);

//    Stream<Path> loadAll();

    Path load(String filename);

    Resource loadAsResource(String filename);

    File fileMetaData(String fileId);

//    void deleteAll();

    void deleteById(String fileId);

}