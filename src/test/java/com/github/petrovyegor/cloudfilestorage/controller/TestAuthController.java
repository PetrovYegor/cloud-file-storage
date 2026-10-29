package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignInRequestDto;
import com.github.petrovyegor.cloudfilestorage.model.User;
import com.github.petrovyegor.cloudfilestorage.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
//@SpringBootTest(webEnvironment = MOCK) — поднимает полноценный Spring-контекст (бины, Security filter chain, JPA, Liquibase), но не открывает реальный сетевой порт — вместо этого эмулируется сервлетное окружение, что и нужно для MockMvc.
@AutoConfigureMockMvc
// конфигурирует и инжектит MockMvc, который прогоняет запрос через те же фильтры (включая Spring Security), что и в реальном приложении.
@Testcontainers
//(из org.testcontainers.junit.jupiter) — JUnit 5 extension, который находит поля с @Container и управляет их жизненным циклом.
//@ActiveProfiles("test")//т.к. нет application-test.yml, то аннотация не нужна
public class TestAuthController {
    @Container
//@Container — помечает контейнер, которым нужно управлять. Поле обязательно static — иначе контейнер будет пересоздаваться перед каждым тестовым методом (это очень дорого по времени, Docker-контейнер стартует не мгновенно)
    @ServiceConnection
// — современный способ (Spring Boot 3.1+) автоматически прокинуть spring.datasource.url/username/password из контейнера в контекст Spring. Это заменяет собой ручной @DynamicPropertySource. Это и есть актуальная норма, а не legacy-подход.
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    //в обсидиане, в теме про тесты расписано, что такое тестовый контейнер, жизненный цикл

    @Autowired
    MockMvc mockMvc;// * MockMvc отправляет HTTP-запросы напрямую в DispatcherServlet, * минуя реальный HTTP-сервер.

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UserRepository userRepository;
    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Returns HTTP 200 on sign in with valid credentials")
    void testSignInWithValidDataSuccess() throws Exception {
        //Подготовка, сохранить пользователя в реальную БД
        User user = new User();
        user.setUsername("test_user");
        user.setPassword(passwordEncoder.encode("password123"));
        userRepository.save(user);

        SignInRequestDto request = new SignInRequestDto("test_user", "password123");

        mockMvc.perform(post("/api/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("SESSION")) //кука создана
                .andExpect(cookie().httpOnly("SESSION", true))//• проверяет конкретную куку с именем "SESSION". Второй параметр true означает, что у этой куки должен быть установлен флаг HttpOnly.
                .andExpect(jsonPath("$.username").value("test_user"));//"username": "test_user"
    }

    @Test
    @DisplayName("Returns HTTP 2 409 sign in with valid credentials")
    void a(){

    }
}
