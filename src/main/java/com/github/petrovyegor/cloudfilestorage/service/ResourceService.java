package com.github.petrovyegor.cloudfilestorage.service;

import com.github.petrovyegor.cloudfilestorage.dto.ResourceUploadRequestDto;
import com.github.petrovyegor.cloudfilestorage.exception.ResourceConflictException;
import com.github.petrovyegor.cloudfilestorage.exception.ResourceTypeException;
import com.github.petrovyegor.cloudfilestorage.exception.StorageException;
import com.github.petrovyegor.cloudfilestorage.repository.ObjectStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor // создаёт конструктор для final-полей, @Autowired не нужен
public class ResourceService {
    private final ObjectStorage storage;
    private final static String SLASH = "/";


    public void uploadResource(ResourceUploadRequestDto dto) {
        String fullPath = dto.getResourcePath().getFullPath();
        ensureNotExists(fullPath);
        long size = dto.getSize();

        if (dto.getResourcePath().isDirectory()) { // файл со слешем на конце записался бы как маркер папки
            throw new ResourceTypeException("Путь файла не должен заканчиваться слешем");
        }

        List<String> pathSegments = dto.getResourcePath().getParentFolders();
        try (InputStream is = dto.getFile().getInputStream()) {
            createFoldersIfMissing(pathSegments);
            storage.put(fullPath, is, size);
        } catch (IOException e) {
            throw new StorageException("File write error", e);
        }
        //вернуть return дто для фронта
    }

    private void ensureNotExists(String fullPath) {
        if (storage.getObjectMetaData(fullPath).isPresent()) {
            throw new ResourceConflictException("A file at this path already exists: " + fullPath);
        }
    }

    private boolean isPathExists(String pathWithSlash) {
        int lastSlashIndex = pathWithSlash.lastIndexOf(SLASH);
        String pathWithoutSlash = pathWithSlash.substring(0, lastSlashIndex);
        return storage.getObjectMetaData(pathWithoutSlash).isPresent() || storage.getObjectMetaData(pathWithSlash).isPresent();
    }

    //папки будет всегда создаваться со слешем в конце, не будет ни одной папки без слеша в конце
    private void createFoldersIfMissing(List<String> folders) {
        StringBuilder path = new StringBuilder();
        for (String folder : folders) {
            path.append(folder).append(SLASH);
            if (!isPathExists(path.toString())) {
                storage.createFolder(path.toString());
            }
        }
    }
}
