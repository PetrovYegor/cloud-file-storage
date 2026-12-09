package com.github.petrovyegor.cloudfilestorage.model;

import com.github.petrovyegor.cloudfilestorage.exception.InvalidResourcePathException;
import lombok.Value;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Value
//заменяет все геттеры, equals, hashCode и toString. Она также делает поля private final, а класс final, то есть объект становится неизменяемым
public class ResourcePath {
    String rootPath;
    String relativePath;
    String name;
    //ResourceType type;
    private static final int MAX_LENGTH = 512;//лимит длины пути
    private static final String EMPTY_PATH = "";
    private static final String FORBIDDEN_SYMBOLS = ":|<>*?\\;\"";
    private static final String SLASH = "/";
    private static final String DOUBLE_SLASH = "//";

    //конструктора нет, потому что @Value его сделает со всеми полями

    public static ResourcePath parseUserDirectory(UUID userId, String pathFromUrl) {
        String rootPrefix = ownerPrefix(userId);//рут адрес

        //проверяем, что не пустая строка, либо не содержит одни пробелы
        //Так мы сразу пресекаем невалидные урлы типа path="            ", а если после пробелов влепят слеш, то на этапе валидации будет ошибка как наличие ведущего слеша
        if (pathFromUrl.isBlank()) {//возвращаем объект с рут адресом
            //return new ResourcePath(rootPrefix, EMPTY_PATH, EMPTY_PATH, ResourceType.DIRECTORY);
            return new ResourcePath(rootPrefix, EMPTY_PATH, EMPTY_PATH);
        }

        //требование ТЗ: Путь к папке должен заканчиваться на /.
        // Это необходимо, чтобы отличить папку и файл с одинаковым названием, которые могут сосуществовать вместе в одной корневой директории

        validate(pathFromUrl.trim());

        //если есть слеш в конце - он обрежется, иначе строка как есть попадёт в метод getLastSegment
        //метод берёт подстроку от последнего слеша и до конца (если не находится слеш, возвращается -1), если слеша нет, тогда берёт всё подстроку (например параметр "d" будет "d")
        //ResourceType type = pathFromUrl.endsWith("/") ? ResourceType.DIRECTORY : ResourceType.FILE;
        //String resourceName = getLastSegment(cutTrailingSlash(pathFromUrl));
        String resourceName = getLastSegment(pathFromUrl);//решил пока убрать обрезание конечного слеша

        //return new ResourcePath(rootPrefix, pathFromUrl, resourceName, type);
        return new ResourcePath(rootPrefix, pathFromUrl, resourceName);
    }

    public String getFullPath() {
        return rootPath + relativePath;
    }

    private String getParentPath(){
        int lastSlashIndex = getFullPath().lastIndexOf(SLASH);
        return getFullPath().substring(0, lastSlashIndex + 1);
    }

    public List<String> getParentFolders(){
        return Arrays.asList(getParentPath().split(SLASH));
    }

//    public boolean isDirectory() {
//        return type == ResourceType.DIRECTORY;
//    }

    public boolean isRoot() {
        return relativePath.isEmpty();
    }

    private static String ownerPrefix(UUID userId) {
        return "user-" + userId + "-files/";
    }

    // Путь родительской папки от корня пользователя.
    // Для docs/sub/a.txt это docs/sub/, для a.txt это пустая строка
    public String parentPath() {
        String body = cutTrailingSlash(relativePath);
        int idx = body.lastIndexOf(SLASH);
        return idx < 0 ? EMPTY_PATH : body.substring(0, idx + 1);
    }

    private static void validate(String path) {
        if (!isLengthValid(path)) {
            throw new InvalidResourcePathException("Invalid path length: " + path);
        }
        if (hasLeadingOrMultipleSlashes(path.trim())) {
            throw new InvalidResourcePathException("The \"/\" character appears at the beginning or occurs more than once in a row: " + path);
        }
        if (hasForbiddenSymbols(path)){
            throw new InvalidResourcePathException("The path to the resource contains invalid characters :|<>*?\\;\" .Received path  " + path);
        }
    }

    private static String cutTrailingSlash(String path) {//если заканчиваеется на слеш на конце, то он обрезается, иначе строка возвращается как есть
        return path.endsWith(SLASH) ? path.substring(0, path.length() - 1) : path;
    }

    private static String getLastSegment(String path) {//находим индекс последнего слеша, прибавляем 1 и берём подстроку до конца
        return path.substring(path.lastIndexOf(SLASH) + 1);
    }

    private static boolean isLengthValid(String path) {
        return path != null && path.length() <= MAX_LENGTH;
    }

    private static boolean hasLeadingOrMultipleSlashes(String source) {
        return source.startsWith(SLASH) || source.contains(DOUBLE_SLASH);
    }

    private static boolean hasForbiddenSymbols(String path) {
        for (int i = 0; i < path.length(); i++) {
            if (FORBIDDEN_SYMBOLS.indexOf(path.charAt(i)) >= 0) return true;
        }
        return false;
    }
}