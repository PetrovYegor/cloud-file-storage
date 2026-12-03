package com.github.petrovyegor.cloudfilestorage.repository;

import com.github.petrovyegor.cloudfilestorage.dto.MinioProperties;
import com.github.petrovyegor.cloudfilestorage.exception.StorageException;
import com.github.petrovyegor.cloudfilestorage.model.ResourceMetadata;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.errors.ErrorResponseException;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Optional;

/*
ResourceService. Адаптер: реализация ObjectStorage через MinIO SDK. Здесь известны бакет, MinioClient и коды ошибок MinIO вроде NoSuchKey. Он переводит их в понятия приложения: Optional, ObjectInfo, StorageException. Без адаптера классы SDK попали бы в сервис.
*/
@Component
public class MinioObjectStorage implements ObjectStorage {
    private final MinioClient client;
    private final String bucket;
    private static final long UNKNOWN_SIZE = -1L;
    private static final long PART_SIZE_10_MIB = 10L * 1024 * 1024; // 10 МиБ
    //private final Duration presignedTtl;//TODO скорее всего не понадобится

    MinioObjectStorage(MinioClient client, MinioProperties props) {
        this.client = client;
        this.bucket = props.bucket();
        //this.presignedTtl = props.presignedTtl();
    }

    @Override
    //почему использую objectSize -1 смотреть в обсидиане "Загрузка файлов putObject, аргументы -1 и тд"
    public void put(String path, InputStream inputStream, long size) {
        // Upload unknown sized input stream.
        //MediaType.
        try {
            client.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(path) // полный ключ, например user-{id}-files/docs/test.txt
                            .stream(inputStream, size, PART_SIZE_10_MIB)
                            //.contentType(contentType)// MIME-тип, хранится как метаданные объекта
                            .build());
        } catch (Exception e) {
            throw new StorageException("Failed to save object " + path, e);
        }
    }

//    // 1. ЗАГРУЗКА. Также используется для маркера папки: ключ со слешем на конце и размер 0
//    @Override
//    public void put(String path, InputStream content, long size, String contentType) {
//        try {
//            client.putObject(
//                    PutObjectArgs.builder()
//                            .bucket(bucket) // бакет user-files
//                            .object(path) // полный ключ, например user-{id}-files/docs/test.txt
//                            .stream(content, size, -1) // поток, его размер в байтах, размер части (-1 = SDK выбирает сам)
//                            .contentType(contentType) // MIME-тип, хранится как метаданные объекта
//                            .build());
//        } catch (Exception e) {
//            throw new StorageException("Failed to save object " + path, e);
//        }
//    }
//
//    // 2. СКАЧИВАНИЕ (поток)
//    @Override
//    public InputStream get(String path) {
//        try {
//            return client.getObject(
//                    GetObjectArgs.builder()
//                            .bucket(bucket)
//                            .object(path)
//                            .build()
//            );
//        } catch (ErrorResponseException e) {
//            if (isNotFound(e)) {
//                throw new StorageObjectNotFoundException(path, e);
//            }
//            throw new StorageException("Object reading error " + path, e);
//        } catch (Exception e) {
//            throw new StorageException("Object reading error " + path, e);
//        }
//    }

    //

    @Override
    public Optional<ResourceMetadata> getObjectMetaData(String path) {
        try {
            StatObjectResponse response = client.statObject(StatObjectArgs.builder()
                    .bucket(bucket)
                    .object(path)
                    .build());
            return Optional.of(new ResourceMetadata(response.size(), response.contentType(), response.etag()));
        } catch (Exception e) {
            throw new StorageException("Metadata error " + path, e);
        }
    }

//    // 3. МЕТАДАННЫЕ (без скачивания тела)
//    @Override
//    public Optional<com.github.petrovyegor.cloudfilestorage.model.ResourceMetadata> getObjectMetaData(String path) {
//        try {
//            StatObjectResponse response = client.statObject(StatObjectArgs.builder()
//                    .bucket(bucket) //бакет
//                    .object(path) //ключ объекта
//                    .build());
//            return Optional.of(new com.github.petrovyegor.cloudfilestorage.model.ResourceMetadata(response.size(), response.contentType(), response.etag()));
//        } catch (ErrorResponseException e) {
//            if (isNotFound(e)) {
//                return Optional.empty();
//            }
//            throw new StorageException("Metadata error " + path, e);
//        } catch (Exception e) {
//            throw new StorageException("Metadata error " + path, e);
//        }
//    }
//
//    // 4. ЛИСТИНГ ПАПКИ (только первый уровень вложенности)
//    @Override
//    //TODO Тут проблема, нужно в конструктор ResourceEntry передавать родительскую папку, пока передаю пустоту
//    public List<ResourceEntry> listChildren(String prefix) {
//        List<ResourceEntry> result = new ArrayList<>();
//        try {
//            Iterable<Result<Item>> items = client.listObjects(
//                    ListObjectsArgs.builder()
//                            .bucket(bucket) //бакет
//                            .prefix(prefix) //показать содержимое только этой папки
//                            .recursive(false)  //не заходить во вложенные папки: они придут как элементы с isDir
//                            .build());
//            for(Result<Item> r : items){
//                Item item = r.get(); //сетевой запрос выполняется здесь, ошибки приходят исключением
//                if (item.objectName().equals(prefix)){
//                    continue; //сам маркер папки пропустить, он не является дочерним элементом
//                }
//                boolean dir = item.isDir();
//                ResourceType type = dir ? ResourceType.DIRECTORY : ResourceType.FILE;
//                result.add(new ResourceEntry("",item.objectName(), dir ? 0 : item.size(), type));
//            }
//            return result;
//        } catch (Exception e) {
//            throw new StorageException("An error occurred while defining child resources " + prefix, e);
//        }
//    }
//
//    @Override
//    public boolean hasObjects(String prefix) {
//        return false;
//    }
//
//    @Override
//    public void delete(String path) {
//
//    }
//
//    @Override
//    public void deletePrefix(String prefix) {
//
//    }
//
//    @Override
//    public URI presignedGetUrl(String path, Duration ttl) {
//        return null;
//    }
//
//    // Объекта с таким ключом нет. Для HEAD-запроса (statObject) MinIO не отдаёт тело ответа,
//    // поэтому код может быть NoSuchObject. Проверяем оба варианта
//    private static boolean isNotFound(ErrorResponseException e) {
//        String code = e.errorResponse().code();
//        return "NoSuchKey".equals(code) || "NoSuchObject".equals(code);
//    }
}
