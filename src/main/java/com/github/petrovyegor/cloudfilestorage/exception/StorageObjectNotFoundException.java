package com.github.petrovyegor.cloudfilestorage.exception;

public class StorageObjectNotFoundException extends RuntimeException {
    public StorageObjectNotFoundException(String path, Throwable cause) {
        super("Object not found: " + path, cause);
    }
}
