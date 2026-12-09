package com.github.petrovyegor.cloudfilestorage.service;

import com.github.petrovyegor.cloudfilestorage.dto.ResourceUploadRequestDto;
import com.github.petrovyegor.cloudfilestorage.exception.ResourceConflictException;
import com.github.petrovyegor.cloudfilestorage.exception.StorageException;
import com.github.petrovyegor.cloudfilestorage.model.StorageResource;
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
/*
	в сервисе проверять фул пути каждого мультипарта, если есть - бросать исключение и возвращать 409
		на этот моменте стопнуться
		либо отдельный хендлер для ресурсов сделать, либо доработать текущий
			тестировать отлов исключения из сервиса (создать исключение если надо) и смотреть, что 409 пуляется
				если один файл посылаю и он уже есть,
				если три файла посылаю, но один из них есть
	если файлов не существует, то итерируясь по каждому файлу создать подпапки, подгрузить файл
*/

        List<StorageResource> resources = dto.getFiles();
        for (StorageResource resource : resources) {
            String fullPath = resource.getResourcePath().getFullPath();
            ensureNotExists(fullPath);
            long size = resource.getSize();
            List<String> pathSegments = resource.getResourcePath().getParentFolders();
            try (InputStream is = resource.getFile().getInputStream()) {
                createFoldersIfMissing(pathSegments);
                storage.put(fullPath, is, size);
            } catch (IOException e) {
                throw new StorageException("File write error", e);
            }
        }
        //вернуть return дто для фронта
    }

    private void ensureNotExists(String relativePath) {
        if (storage.getObjectMetaData(relativePath).isPresent()) {
            throw new ResourceConflictException("Upload aborted: target path already exists (%s) ".formatted(relativePath));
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
