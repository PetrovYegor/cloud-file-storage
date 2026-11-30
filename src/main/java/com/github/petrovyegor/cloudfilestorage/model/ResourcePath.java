package com.github.petrovyegor.cloudfilestorage.model;

import com.github.petrovyegor.cloudfilestorage.exception.InvalidResourcePathException;
import lombok.Value;

import java.util.UUID;

@Value
//заменяет все геттеры, equals, hashCode и toString. Она также делает поля private final, а класс final, то есть объект становится неизменяемым
public class ResourcePath {
    String rootPath;
    String relativePath;
    String name;
    ResourceType type;
    private static final int MAX_LENGTH = 512;//лимит длины пути
    private static final String EMPTY_PATH = "";

    //конструктора нет, потому что @Value его сделает со всеми полями

    public static ResourcePath parseUserDirectory(UUID userId, String pathFromUrl) {
        validate(pathFromUrl);

        String rootPrefix = ownerPrefix(userId);

        if (pathFromUrl.isEmpty()) {
            return new ResourcePath(rootPrefix, EMPTY_PATH, EMPTY_PATH, ResourceType.DIRECTORY);
        }

        String resourceName = getLastSegment(cutTrailingSlash(pathFromUrl));
        ResourceType type = pathFromUrl.endsWith("/") ? ResourceType.DIRECTORY : ResourceType.FILE;

        return new ResourcePath(rootPrefix, pathFromUrl, resourceName, type);
    }

    public String getFullPath() {
        return rootPath + relativePath;
    }

    public boolean isDirectory() {
        return type == ResourceType.DIRECTORY;
    }

    public boolean isRoot() {
        return relativePath.isEmpty();
    }

    private static String ownerPrefix(UUID userId) {
        return "user-" + userId + "-files/";
    }

    //TODO возможно реализовать метод разбивающий relaticePath на сегменты

    // Путь родительской папки от корня пользователя.
    // Для docs/sub/a.txt это docs/sub/, для a.txt это пустая строка
    public String parentPath() {
        String body = cutTrailingSlash(relativePath);
        int idx = body.lastIndexOf('/');
        return idx < 0 ? EMPTY_PATH : body.substring(0, idx + 1);
    }

    private static void validate(String path) {
        if (!isLengthValid(path)) {
            throw new InvalidResourcePathException("Invalid path length: " + path);
        }
        if (hasLeadingOrMultipleSlashes(path)) {
            throw new InvalidResourcePathException("The \"/\" character appears at the beginning or occurs more than once in a row: " + path);
        }
    }

    private static String cutTrailingSlash(String path) {
        return path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
    }

    private static String getLastSegment(String path) {
        return path.substring(path.lastIndexOf("/") + 1);
    }

    private static boolean isLengthValid(String path) {
        return path != null && path.length() <= MAX_LENGTH;
    }

    private static boolean hasLeadingOrMultipleSlashes(String source) {
        return source.startsWith("/") || source.contains("//");
    }
}