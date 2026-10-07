package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignInRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignInResponseDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpResponseDto;
import com.github.petrovyegor.cloudfilestorage.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController//Контроллер, возвращающий данные (JSON), а не view
@RequestMapping("api/auth")//Базовый путь для всего контроллера
public class AuthContoller {
    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository;

    @Autowired
    public AuthContoller(AuthService authService, SecurityContextRepository securityContextRepository) {
        this.authService = authService;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/sign-up")
    //@Valid	Запускает валидацию (@NotBlank, @Size и т.д.)
    //@RequestBody Превращает JSON-тело запроса в Java-объект
    //@ResponseStatus Задаёт HTTP-статус по умолчанию для метода
    public ResponseEntity<SignUpResponseDto> processSignUp(@Valid @RequestBody SignUpRequestDto signUpRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signUp(signUpRequestDto));
    }

    @PostMapping("/sign-in")
    public ResponseEntity<SignInResponseDto> processSignIn(@Valid @RequestBody SignInRequestDto signInRequestDto
            , HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = authService.signIn(signInRequestDto);

        // Создаём контекст и кладём в него аутентификацию
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        // ЯВНО сохраняем в сессию — без этого следующий запрос будет анонимным
        securityContextRepository.saveContext(context, request, response);//Спринг перехватит создание сессии, создаст в служебных таблицах запись. После signIn будет кука SESSION, которая хранит закодированную в BASE64 ид сессии

        return ResponseEntity.ok(new SignInResponseDto(context.getAuthentication().getName()));
    }
}