//package com.github.petrovyegor.cloudfilestorage.dto.minio;
////ObjectEntry. Record с элементом листинга: ключ, тип (FILE или DIRECTORY), размер. Листинг MinIO возвращает сырые объекты и префиксы подпапок в разной форме. ObjectEntry приводит их к одному виду.
//
//import com.github.petrovyegor.cloudfilestorage.model.ResourceType;
//
////Своими словами - это либо папка, либо файл в текущей директории, возвращаться на фронт будет массив таких объектов.
////Минио может вернуть инфу, но не в нужном формате, а этот рекорд делает нужный формат
//public record ResourceEntry(String path, String name, long size, ResourceType type) {
//}
