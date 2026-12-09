package com.github.petrovyegor.cloudfilestorage.model;

import lombok.Value;
import org.springframework.web.multipart.MultipartFile;

@Value
//заменяет все геттеры, equals, hashCode и toString. Она также делает поля private final, а класс final, то есть объект становится неизменяемым
public class StorageResource {
    MultipartFile file;
    ResourcePath resourcePath;
    long size;
}
