package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.dto.CurrentUserResponseDto;
import com.github.petrovyegor.cloudfilestorage.security.UserDetailsImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController//Контроллер, возвращающий данные (JSON), а не view
@RequestMapping("api/user")//Базовый путь для всего контроллера
public class UserController {
    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponseDto> getCurrentUser(@AuthenticationPrincipal UserDetailsImpl user) {//Про аннотацию @AuthenticationPrincipal можно почитать в обсидиане "Немного про Principal и как с ним работать"
        return ResponseEntity.ok(new CurrentUserResponseDto(user.getUsername()));
    }
}
