package com.github.petrovyegor.cloudfilestorage.exception.minio;

public class StorageObjectNotFoundException extends RuntimeException {
    public StorageObjectNotFoundException(String path, Throwable cause) {
        super("Object not found: " + path, cause);
    }
}
