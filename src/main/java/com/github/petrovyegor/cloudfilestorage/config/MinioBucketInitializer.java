package com.github.petrovyegor.cloudfilestorage.config;

import com.github.petrovyegor.cloudfilestorage.dto.minio.MinioProperties;
import io.minio.BucketExistsArgs;

import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.errors.ErrorResponseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/*
Реализация ApplicationRunner в бине с @Component гарантирует, что логика проверки и создания сущности выполнится после полного запуска Spring Boot контекста, но до того, как приложение начнёт принимать трафик.
Что именно это даёт:
• Готовность окружения и БД. Все бины уже созданы, зависимости внедрены, а пул соединений и миграции схемы БД (например, Liquibase или Flyway) уже отработали. Создавать сущность через репозиторий или сервис безопасно.
• Порядок выполнения. Метод run(ApplicationArguments args) вызывается автоматически при старте приложения. Если таких раннеров несколько, порядок можно задать через @Order.
• Доступ к аргументам командной строки. В ApplicationArguments приходят аргументы запуска (например, --init-admin=true), что удобно для условной инициализации.
• Контроль над сбоями при старте. Если при создании сущности выбросится необработанное исключение, Spring Boot остановит запуск приложения — вы не получите «полуживой» сервис без нужных данных.
* */

@Component
@Slf4j
public class MinioBucketInitializer implements ApplicationRunner {//создание бакета минио, если он ещё не создан
    private final MinioClient client;//доступ к этому классу обеспечивается благодаря импорту implementation("io.minio:minio:8.5.17")
    private final MinioProperties props;//доступ к этому классу обеспечивается благодаря импорту implementation("io.minio:minio:8.5.17")


    MinioBucketInitializer(MinioClient client, MinioProperties props) {
        this.client = client;
        this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String bucket = props.bucket();

        // Проверка наличия бакета: HEAD-запрос к бакету - это метод протокола HTTP, который запрашивает у сервера только заголовки ответа (метаданные), без передачи тела страницы или файла
        // BucketExistsArgs — аргументы запроса:
        //   .bucket(bucket) — имя бакета, который проверяем
        boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());

        if (exists) {
            log.info("Bucket '{}' already exists", bucket);
            return;
        }

        // Бакета нет. Если создание запрещено (прод), падаем сразу с понятной ошибкой.
        // Лучше упасть на старте, чем получить NoSuchBucket при первой загрузке файла
        if (!props.createBucket()) {//флаг выставляется в проперти файле
            throw new IllegalStateException("Bucket '" + bucket + "' does not exists, unable to create new one (create-bucket=false)");
        }

        try {
            // Создание бакета
            // MakeBucketArgs — аргументы запроса:
            //   .bucket(bucket) — имя нового бакета. Правила: 3–63 символа,
            //                     строчные латинские буквы, цифры, дефис
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            log.info("Bucket '{}' created", bucket);
        } catch (ErrorResponseException e){
            // Два инстанса приложения могут стартовать одновременно и оба решить создать бакет.
            // Второй получит код BucketAlreadyOwnedByYou. Это не ошибка: бакет уже есть и принадлежит нам.
            // Код BucketAlreadyExists означает, что имя занято другим владельцем. Такую ошибку пробрасываем.
            if (!"BucketAlreadyOwnedByYou".equals(e.errorResponse().code())){
                throw e;
            }
            log.info("Bucket '{}' created by another instance", bucket);
        }
    }
}
