package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignInRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpRequestDto;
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
        createUser("test_user", "password123");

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
    @DisplayName("Returns HTTP 401 on sign in with invalid credentials: empty username")
    void testSignInWithEmptyUsername() throws Exception {
        SignInRequestDto request = new SignInRequestDto("", "password123");

        mockMvc.perform(post("/api/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Incorrect username or password"));//"message": "Incorrect username or password"
    }

    @Test
    @DisplayName("Returns HTTP 401 on sign in with invalid credentials: empty password")
    void testSignInWithEmptyPassword() throws Exception {
        SignInRequestDto request = new SignInRequestDto("abc", "");

        mockMvc.perform(post("/api/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Incorrect username or password"));//"message": "Incorrect username or password"
    }

    @Test
    @DisplayName("Returns HTTP 401 on sign in with incorrect credentials: wrong username")
    void testSignInWithWrongUsername() throws Exception {
        SignInRequestDto request = new SignInRequestDto("wrong_user", "password123");

        mockMvc.perform(post("/api/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Incorrect username or password"));//"message": "Incorrect username or password"
    }

    @Test
    @DisplayName("Returns HTTP 401 on sign in with incorrect credentials: wrong password")
    void testSignInWithWrongPassword() throws Exception {
        createUser("test_user3", "password123");

        SignInRequestDto request = new SignInRequestDto("test_user3", "wrong_password");

        mockMvc.perform(post("/api/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Incorrect username or password"));//"message": "Incorrect username or password"
    }



    @Test
    @DisplayName("Returns HTTP 400 on sign up with invalid credentials: empty username")
    void testSignUpWithEmptyUsername() throws Exception {
        SignUpRequestDto request = new SignUpRequestDto("", "password123");

        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message.username").exists());
    }

    @Test
    @DisplayName("Returns HTTP 400 on sign up with invalid credentials: empty password")
    void testSignUpWithEmptyPassword() throws Exception {
        SignUpRequestDto request = new SignUpRequestDto("test_user", "");

        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message.password").exists());
    }

    @Test
    @DisplayName("Returns HTTP 400 on sign up with invalid credentials: short username")
    void testSignUpWithShortUsername() throws Exception {
        SignUpRequestDto request = new SignUpRequestDto("abc", "password123");

        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message.username").value("Username should be between 4 and 30 characters"));
    }

    @Test
    @DisplayName("Returns HTTP 400 on sign up with invalid credentials: too long username")
    void testSignUpWithLongUsername() throws Exception {
        SignUpRequestDto request = new SignUpRequestDto("a012345678901234567890123456789", "password123");

        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message.username").value("Username should be between 4 and 30 characters"));
    }

    @Test
    @DisplayName("Returns HTTP 400 on sign up with invalid credentials: too long password")
    void testSignUpWithLongPassword() throws Exception {
        SignUpRequestDto request = new SignUpRequestDto("test_user4", "012345678901234567890123456789a");

        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message.password").value("The password must be between 4 and 20 characters"));
    }

    @Test
    @DisplayName("Returns HTTP 400 on sign up with invalid json")
    void testSignUpWithInvalidJson() throws Exception {
        String json = """
                {
                	"username "aaaa",
                    "password "test"
                }
                """;

        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid JSON format"));
    }

    @Test
    @DisplayName("Returns HTTP 409 on sign up with existing username")
    void testSignUpWithExistingUsername() throws Exception {
        createUser("test_user5", "password123");

        SignUpRequestDto request = new SignUpRequestDto("test_user5", "password123");

        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username already taken"));
    }

    private User createUser(String username, String rawPassword) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }
}

