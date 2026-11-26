//package com.github.petrovyegor.cloudfilestorage.repository;
//
//import com.github.petrovyegor.cloudfilestorage.dto.minio.ResourceEntry;
//import com.github.petrovyegor.cloudfilestorage.dto.minio.ResourceMetadata;
//
//import java.io.InputStream;
//import java.net.URI;
//import java.time.Duration;
//import java.util.List;
//import java.util.Optional;
//
///*
//ObjectStorage. Интерфейс: перечень операций, которые приложение умеет делать с хранилищем
//(put, get, getObjectMetaData, listChildren, hasObjects, delete, deletePrefix, presignedGetUrl).
//Это порт, граница между бизнес-логикой и внешней системой. Сервис знает только интерфейс и не знает про MinIO.
//В тестах можно подставить заглушку, а при переходе на другое S3-совместимое хранилище поменяется только адаптер.
//*/
//public interface ObjectStorage {
//    // Загрузка объекта. Ключ полный, с префиксом пользователя, например user-eff5629c-1809-457b-b671-f6cd081006a1-files/docs/test.txt,
//    void put(String path, InputStream content, long size, String ContentType);
//
//    // Поток тела объекта. Вызывающий обязан его закрыть
//    InputStream get(String path);
//
//    // Метаданные одного объекта. Пусто, если ключа нет
//    Optional<ResourceMetadata> getObjectMetaData(String path);//ObjectInfo. Record с размером, типом и ETag одного объекта. Это результат getObjectMetaData. Вместо StatObjectResponse из SDK сервис получает только нужные поля и не зависит от библиотеки.
//
//    // Только непосредственные дети папки: файлы и подпапки, без содержимого подпапок
//    List<ResourceEntry> listChildren(String prefix);//ObjectEntry. Record с элементом листинга: ключ, тип (FILE или DIRECTORY), размер. Листинг MinIO возвращает сырые объекты и префиксы подпапок в разной форме. ObjectEntry приводит их к одному виду.
//
//    // Есть ли под префиксом хотя бы один объект, включая маркер пустой папки
//    boolean hasObjects(String prefix);
//
//    void delete(String path);
//
//    // Удалить все объекты под префиксом, то есть папку вместе с содержимым
//    void deletePrefix(String prefix);
//
//    URI presignedGetUrl(String path, Duration ttl);
//}
