package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignInRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignInResponseDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpResponseDto;
import com.github.petrovyegor.cloudfilestorage.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController//Контроллер, возвращающий данные (JSON), а не view
@RequestMapping("api/auth")//Базовый путь для всего контроллера
public class AuthController {
    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository;

    @Autowired
    public AuthController(AuthService authService, SecurityContextRepository securityContextRepository) {
        this.authService = authService;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/sign-up")
    //@Valid	Запускает валидацию (@NotBlank, @Size и т.д.)
    //@RequestBody Превращает JSON-тело запроса в Java-объект
    //@ResponseStatus Задаёт HTTP-статус по умолчанию для метода
    public ResponseEntity<SignUpResponseDto> processSignUp(@Valid @RequestBody SignUpRequestDto signUpRequestDto
    , HttpServletRequest request, HttpServletResponse response) {
        SignUpResponseDto signUpResponseDto = authService.signUp(signUpRequestDto);

        //вход после регистрации, чтобы отдельно не пришлось дёргать ручку /sign-in
        SignInRequestDto signInRequestDto = new SignInRequestDto(signUpRequestDto.getUsername(), signUpRequestDto.getPassword());
        Authentication auth = authService.signIn(signInRequestDto);
        createAndSaveContext(auth, request, response);

        return ResponseEntity.status(HttpStatus.CREATED).body(signUpResponseDto);
    }

    @PostMapping("/sign-in")
    public ResponseEntity<SignInResponseDto> processSignIn(@Valid @RequestBody SignInRequestDto signInRequestDto
            , HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = authService.signIn(signInRequestDto);

        SecurityContext context =  createAndSaveContext(auth, request, response);

        return ResponseEntity.ok(new SignInResponseDto(context.getAuthentication().getName()));
    }

    @PostMapping("/sign-out")
    public ResponseEntity<Map<String, String>> processSignOut(HttpServletRequest request, HttpServletResponse response){
        if (!authService.isAuthenticated()){
            //return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();//вовзращается 401 код
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Unauthorized"));//вовзращается 401 код и жсон с ответом
        }

        //получить сессию из реквеста
        HttpSession session = request.getSession();
        //удалить спринг сессию
        if (session != null) {
            session.invalidate();
        }


        /*
SecurityContextHolder хранит SecurityContext — объект, внутри которого лежит Authentication (текущий аутентифицированный пользователь: его principal, credentials, authorities).
clearContext() очищает ThreadLocal — то есть убирает SecurityContext из памяти текущего потока. После этого SecurityContextHolder.getContext().getAuthentication() вернёт null.
Даже если ты инвалидировал сессию, в текущем потоке (в рамках этого HTTP-запроса) SecurityContext всё ещё лежит в ThreadLocal. Если не очистить — он может «протечь» в следующий запрос, который обработает этот же поток из пула Tomcat. clearContext() это предотвращает.
На диск/в БД clearContext() не влияет — сессию из SPRING_SESSION удаляет session.invalidate(), а не этот вызов.
        * */
        SecurityContextHolder.clearContext();

        Cookie cookie = new Cookie("SESSION", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return ResponseEntity.noContent().build();
    }

    private SecurityContext createAndSaveContext(Authentication auth, HttpServletRequest request, HttpServletResponse response){
        // Создаём контекст и кладём в него аутентификацию
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
/*
SecurityContextHolder и securityContextRepository - это два разных хранилища с разным временем жизни.
SecurityContextHolder.setContext(context) — кладёт контекст в ThreadLocal. Он живёт только пока обрабатывается текущий HTTP-запрос, то есть миллисекунды. После того как Tomcat вернул ответ, поток уходит обратно в пул, и контекст из ThreadLocal исчезает.
securityContextRepository.saveContext(context, request, response) — кладёт контекст в HttpSession (а Spring Session JDBC сохраняет её в БД). Он живёт между запросами, пока сессия не истечёт или её не инвалидируют.

setContext нужен, чтобы внутри этого же запроса (например, в логах, в других бинах, которые дёрнут SecurityContextHolder) Spring Security видел, кто аутентифицирован.
saveContext нужен, чтобы следующий запрос с той же cookie SESSION снова получил аутентификацию. Без него SecurityContext умрёт вместе с потоком, и следующий запрос придёт анонимным.
Аналогия: setContext — это «положить документ на стол, пока работаешь». saveContext — это «убрать документ в сейф, чтобы он был там и завтра».
* */
        // ЯВНО сохраняем в сессию — без этого следующий запрос будет анонимным
        securityContextRepository.saveContext(context, request, response);//Спринг перехватит создание сессии, создаст в служебных таблицах запись. После signIn будет кука SESSION, которая хранит закодированную в BASE64 ид сессии
        return context;
    }
}