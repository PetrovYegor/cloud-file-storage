package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.dto.CurrentUserResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController//Контроллер, возвращающий данные (JSON), а не view
@RequestMapping("api/user")//Базовый путь для всего контроллера
public class UserController {
    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponseDto> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        return ResponseEntity.ok(new CurrentUserResponseDto(auth.getName()));
    }
}
