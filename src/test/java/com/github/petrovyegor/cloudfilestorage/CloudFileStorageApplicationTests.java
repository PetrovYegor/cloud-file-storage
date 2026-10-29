package com.github.petrovyegor.cloudfilestorage;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest// поднимает полный контекст Spring
class CloudFileStorageApplicationTests {

    @Test
/*
Тест ловит:
Ошибки в конфигурации бинов.
Несовместимость версий зависимостей.
Проблемы с Liquibase-миграциями.
Неправильные настройки Security.
Это дешёвый тест, который выполняется быстро и сразу говорит: «приложение вообще стартует или нет».
* */
    void contextLoads() {
    }

}
