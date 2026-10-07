package com.github.petrovyegor.cloudfilestorage.mapper;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpResponseDto;
import com.github.petrovyegor.cloudfilestorage.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring") // ← Создаст Spring bean
public interface SignUpResponseMapper {
    SignUpResponseDto toDto(User user);
}
