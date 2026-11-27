package com.github.petrovyegor.cloudfilestorage.util;

import com.github.petrovyegor.cloudfilestorage.model.ResourceType;

import java.util.UUID;

//fullPath(), parentPath(), name(), type(), parentDirectories()
//user-files
//Написал вспомогательный класс ResourcePathResolver
// который получает path и возвращает record, содержащий
// parentPath, resourceName, resourceType,  objectKey
public class PathResolver {
    public static ResourceType getResourceType(String path) {
        return path.endsWith("/") ? ResourceType.DIRECTORY : ResourceType.FILE;
    }

    // Префикс папки пользователя в бакете: user-{id}-files/
    public static String ownerPrefix(UUID userId) {
        return "user-" + userId + "-files/";
    }

    public static String getFullPath(String path, UUID userId){
        return ownerPrefix(userId) + path;
    }

}

