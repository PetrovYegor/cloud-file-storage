package com.github.petrovyegor.cloudfilestorage.service;

import com.github.petrovyegor.cloudfilestorage.dto.ResourceUploadRequestDto;
import com.github.petrovyegor.cloudfilestorage.repository.MinioObjectStorage;
import com.github.petrovyegor.cloudfilestorage.repository.ObjectStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
public class ResourceService {
    private final ObjectStorage storage;

    @Autowired
    public ResourceService(MinioObjectStorage minioObjectStorage) {
        this.storage = minioObjectStorage;
    }

    public void uploadResource(ResourceUploadRequestDto dto) {
//        String path = dto.getResourcePath().getFullPath();
//        InputStream is = dto.g
//        storage.put();
    }
}
