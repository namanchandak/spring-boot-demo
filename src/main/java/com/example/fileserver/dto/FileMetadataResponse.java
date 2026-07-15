package com.example.fileserver.dto;

import java.time.Instant;

public record FileMetadataResponse(
        String id,
        String fileName,
        long sizeInBytes,
        Instant uploadedAt
) {}
