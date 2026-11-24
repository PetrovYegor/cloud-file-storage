package com.github.petrovyegor.cloudfilestorage.dto.minio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated// включает проверку ограничений при старте приложения
@ConfigurationProperties(prefix = "app.storage.minio")  // связывает свойства с префиксом
public record MinioProperties (
        @NotBlank String endpoint, // адрес MinIO, не может быть пустым
        @NotBlank String accessKey, // логин, не может быть пустым
        @NotBlank String secretKey, // пароль, не может быть пустым
        @NotBlank @Size(min = 3, max = 63) String bucket, // имя бакета по правилам S3
        @DefaultValue("true") boolean createBucket,// создавать ли бакет при отсутствии, спросить ГПТ почему в проде должно быть false
        @DefaultValue("PT10M") Duration presignedTtl// срок presigned-ссылки по умолчанию, удалить поле, если не будет использоваться
){}

/*
Если значение не проходит проверку, приложение не стартует и сообщает, какое свойство неверно. Это лучше, чем ошибка при первом запросе.
* */