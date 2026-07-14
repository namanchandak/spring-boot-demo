package com.example.fileserver.repository;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "MyFiles")


public class File {
    @Id
    private String id;
    private String fileName;
    private Instant createdAt;
    private long bytes;
}
