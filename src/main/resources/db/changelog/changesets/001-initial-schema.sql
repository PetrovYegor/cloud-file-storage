--changeset yegor:001-create-stored-file
CREATE TABLE Users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       username varchar(30) NOT NULL,
                       password varchar(60) NOT NULL

);

CREATE UNIQUE INDEX IF NOT EXISTS idx_unique_login ON users (lower(username));

INSERT INTO Users (username, password) VALUES ('test1','test');
INSERT INTO Users (username, password) VALUES ('test2','test');

--Создание служебных таблиц для Спринг Сессий
CREATE TABLE SPRING_SESSION (
                                PRIMARY_ID CHAR(36) NOT NULL,
                                SESSION_ID CHAR(36) NOT NULL,
                                CREATION_TIME BIGINT NOT NULL,
                                LAST_ACCESS_TIME BIGINT NOT NULL,
                                MAX_INACTIVE_INTERVAL INT NOT NULL,
                                EXPIRY_TIME BIGINT NOT NULL,
                                PRINCIPAL_NAME VARCHAR(100),
                                CONSTRAINT SPRING_SESSION_PK PRIMARY KEY (PRIMARY_ID)
);
CREATE UNIQUE INDEX SPRING_SESSION_IX1 ON SPRING_SESSION (SESSION_ID);
CREATE INDEX SPRING_SESSION_IX2 ON SPRING_SESSION (EXPIRY_TIME);
CREATE INDEX SPRING_SESSION_IX3 ON SPRING_SESSION (PRINCIPAL_NAME);
CREATE TABLE SPRING_SESSION_ATTRIBUTES (
                                           SESSION_PRIMARY_ID CHAR(36) NOT NULL,
                                           ATTRIBUTE_NAME VARCHAR(200) NOT NULL,
                                           ATTRIBUTE_BYTES BYTEA NOT NULL,
                                           CONSTRAINT SPRING_SESSION_ATTRIBUTES_PK PRIMARY KEY (SESSION_PRIMARY_ID, ATTRIBUTE_NAME),
                                           CONSTRAINT SPRING_SESSION_ATTRIBUTES_FK FOREIGN KEY (SESSION_PRIMARY_ID) REFERENCES
                                               SPRING_SESSION(PRIMARY_ID) ON DELETE CASCADE
);

--liquibase formatted sql
-- Обязательная первая строка: без неё Liquibase не разберёт файл как миграцию

--changeset yegor:001-create-stored-file
-- --changeset автор:идентификатор
-- Пара автор и идентификатор однозначно обозначает изменение в журнале Liquibase.
-- Автор может быть любым именем, главное не менять его после первого запуска.

CREATE TABLE stored_file (
                             id            UUID PRIMARY KEY,
                             owner_id      UUID          NOT NULL,
                             original_name VARCHAR(255)  NOT NULL,
                             content_type  VARCHAR(127)  NOT NULL,
                             size_bytes    BIGINT        NOT NULL,
                             object_key    VARCHAR(512)  NOT NULL UNIQUE,
                             created_at    TIMESTAMPTZ   NOT NULL
);

CREATE INDEX idx_stored_file_owner ON stored_file (owner_id);

--rollback DROP TABLE stored_file;
-- Команда отката. Используется только при ручном откате через Liquibase, при обычном запуске не выполняется.