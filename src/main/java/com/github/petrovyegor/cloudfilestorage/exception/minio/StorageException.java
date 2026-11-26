package com.github.petrovyegor.cloudfilestorage.exception.minio;

public class StorageException extends RuntimeException {
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
