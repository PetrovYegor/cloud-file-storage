package com.github.petrovyegor.cloudfilestorage.service.minio;

import io.minio.MinioClient;
import io.minio.RemoveBucketArgs;
import io.minio.messages.Bucket;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BucketAdminService {//возможно класс не нужен и его можно удалить
    private final MinioClient client;

    public BucketAdminService(MinioClient client) {
        this.client = client;
    }

    // Список всех бакетов, видимых учётной записи приложения
    // listBuckets() возвращает List<Bucket>; Bucket.name() — имя бакета
    public List<String> listBuckets() throws Exception {
        return client.listBuckets().stream()
                .map(Bucket::name)
                .toList();
    }

    // Удаление пустого бакета
    // RemoveBucketArgs — аргументы:
    //   .bucket(name) — имя бакета для удаления
    // Важно: MinIO удаляет только пустой бакет. Сначала удали объекты.
    // Операция необратима, используй осторожно
    public void removeBucket(String name) throws Exception {
        client.removeBucket(RemoveBucketArgs.builder().bucket(name).build());
    }
}
