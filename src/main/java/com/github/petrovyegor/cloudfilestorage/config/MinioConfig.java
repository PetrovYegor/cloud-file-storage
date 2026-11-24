package com.github.petrovyegor.cloudfilestorage.config;

import com.github.petrovyegor.cloudfilestorage.dto.minio.MinioProperties;
import io.minio.MinioClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MinioProperties.class)// регистрирует MinioProperties как бин, там описаны свойства минио из апп проперти файла
public class MinioConfig {

    @Bean
    MinioClient minioClient(MinioProperties p) {
        return MinioClient.builder()
                // Адрес S3 API. Для локального запуска это http://localhost:9000
                .endpoint(p.endpoint())
                // Учётные данные: запросы подписываются по схеме AWS Signature V4
                .credentials(p.accessKey(), p.secretKey())
                // Регион. MinIO по умолчанию использует us-east-1.
                // Явное указание экономит запрос GetBucketLocation при обращении к бакету
                .region("us-east-1")
                .build();
    }
}
