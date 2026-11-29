package com.github.petrovyegor.cloudfilestorage.exception;

public class InvalidResourcePathException extends RuntimeException {
    public InvalidResourcePathException(String path) {
        super("Invalid path: " + path);
    }
}