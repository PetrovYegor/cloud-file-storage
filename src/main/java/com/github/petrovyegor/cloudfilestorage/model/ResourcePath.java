package com.github.petrovyegor.cloudfilestorage.model;

import com.github.petrovyegor.cloudfilestorage.exception.InvalidResourcePathException;

import java.util.UUID;

public class ResourcePath {
    private final String fullPath;
    private final ResourceType type;
    private static final int MAX_LENGTH = 512;//лимит длины пути

    public ResourcePath(String fullPath, ResourceType type) {
        this.fullPath = fullPath;
        this.type = type;
    }

    private static String ownerPrefix(UUID userId) {
        return "user-" + userId + "files/";
    }

    public static ResourcePath parseUserDirectory(UUID userId, String pathFromUrl) {
        if (!isPathInvalid(pathFromUrl)) {
            throw new InvalidResourcePathException(pathFromUrl);
        }
        //корень пользователя
        if (pathFromUrl.isEmpty()) {
            return new ResourcePath(pathFromUrl, ResourceType.DIRECTORY);
        }

        boolean isDirectory = pathFromUrl.endsWith("/");
        String fullPath = normalizePath(userId, pathFromUrl, isDirectory);
        ResourceType type = isDirectory ? ResourceType.DIRECTORY : ResourceType.FILE;
        return new ResourcePath(fullPath, type);
    }

    private static String normalizePath(UUID userId, String pathFromUrl, boolean isDirectory) {
        String prefix = ownerPrefix(userId);
        String postfix = isDirectory ? cutTrailingSlash(pathFromUrl) : pathFromUrl;
        return prefix + postfix;
    }

    private static String cutTrailingSlash(String source) {
        return source.substring(0, source.length() - 1);
    }

    private static boolean isLengthValid(String path) {
        return path == null || path.length() > MAX_LENGTH;
    }

    private static boolean hasLeadingOrMultipleSlashes(String source) {
        return source.startsWith("/") || source.contains("//");
    }

    private static boolean isPathInvalid(String path) {
        return isLengthValid(path) && !hasLeadingOrMultipleSlashes(path);
    }

    public String getFullPath() {
        return fullPath;
    }

    public ResourceType getType() {
        return type;
    }

    public String getResourceName(){
        return fullPath.substring(fullPath.lastIndexOf('/') + 1);
    }
}
//++fullPath()
// , parentPath()
//++ , name()
//+++ , type()
// , parentDirectories()

//user-{id}-files/popa/golopopa/docs/test.txt