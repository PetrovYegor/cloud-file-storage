package com.github.petrovyegor.cloudfilestorage.mapper;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpRequestDto;
import com.github.petrovyegor.cloudfilestorage.model.User;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.security.crypto.bcrypt.BCrypt;

@Mapper(componentModel = "spring") // ← Создаст Spring bean
public interface UserMapper {
    // DTO → Entity
    @Mapping(target = "id", ignore = true) // id генерируется БД
    @Mapping(target = "password", ignore = true) // пароль хешируется отдельно
    User toEntity(SignUpRequestDto dto);

    // Кастомная логика после маппинга
    @AfterMapping
    default void hashPassword(@MappingTarget User user, SignUpRequestDto dto) {
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
    }
}

/*
Почему ignore = true:
id — генерируется БД, не берём из DTO
password — нужно хешировать BCrypt, а не копировать напрямую

Порядок:
MapStruct копирует поля (login и т.д.)
Вызывается @AfterMapping → хеширует пароль
Возвращается готовый User с захешированным паролем
* */