package com.github.petrovyegor.cloudfilestorage;

import com.github.petrovyegor.cloudfilestorage.model.User;
import com.github.petrovyegor.cloudfilestorage.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest                    // поднимает полный контекст Spring
@AutoConfigureMockMvc              //Она включает и настраивает бин MockMvc в тестах Spring Boot .//Без неё @SpringBootTest поднимет контекст, но не создаст MockMvc. Именно эта аннотация говорит Spring Boot: «собери для меня MockMvc, который умеет имитировать HTTP-запросы к моим контроллерам без запуска реального сервера».
public class BaseIntegrationTest {
//    @Autowired
//    private MockMvc mockMvc;        // для отправки HTTP запросов
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//
//    @Container
//    @ServiceConnection
//    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");
//
//    @BeforeEach
//    void setUp() {
//        // Создаём тестового пользователя в БД
//        User user = new User();
//        user.setUsername("testuser");
//        user.setPassword(passwordEncoder.encode("password123"));
//        //user.setRoles(Set.of(userRole));
//        userRepository.save(user);
//    }

//    @Test
//    @WithUserDetails("testuser")
//        // вызывает loadUserByUsername("testuser")
//    void userCanAccessOwnProfile() throws Exception {
//        mockMvc.perform(get("/api/users/me"))
//                .andExpect(status().isOk());
//    }
//@Test
//void signIn_whenCredentialsAreValid_returnsOkAndSessionCookie() throws Exception {
//    String requestBody = """
//            {
//                "username": "testuser",
//                "password": "password123"
//            }
//            """;
//
//    mockMvc.perform(post("/api/auth/sign-in")
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(requestBody))
//            .andExpect(status().isOk())
//            .andExpect(cookie().exists("SESSION")); // Проверяем, что Spring Session выдал куку
//}

//    @Autowired
//    protected SessionService sessionService;
//    @Autowired
//    protected UserService userService;
//    @Autowired
//    protected AuthService authService;
//    @Autowired
//    protected BaseDao<Session, UUID> sessionDao;
//
//    protected User createValidUser() {
//        return userService.createUser(createValidSignUpRequestDto());
//    }
//
//    protected SignUpRequestDto createValidSignUpRequestDto() {
//        SignUpRequestDto dto = new SignUpRequestDto();
//        dto.setLogin("maria_login_" + System.currentTimeMillis());
//        dto.setPassword("password123");
//        dto.setRepeatedPassword("password123");
//        return dto;
//    }
//
//    protected SignUpRequestDto createValidSignUpRequestDto(String login) {
//        SignUpRequestDto dto = new SignUpRequestDto();
//        dto.setLogin(login);
//        dto.setPassword("password123");
//        dto.setRepeatedPassword("password123");
//        return dto;
//    }
//
//    protected SignInRequestDto createValidSignInRequestDto() {
//        SignUpRequestDto signUpRequestDto = createValidSignUpRequestDto();
//        authService.signUp(signUpRequestDto);
//
//        SignInRequestDto signInRequestDto = new SignInRequestDto();
//        signInRequestDto.setLogin(signUpRequestDto.getLogin());
//        signInRequestDto.setPassword(signUpRequestDto.getPassword());
//        return signInRequestDto;
//    }
//
//    protected SignInRequestDto createWrongSignInRequestDto() {
//        SignInRequestDto signInRequestDto = new SignInRequestDto();
//        signInRequestDto.setLogin("wrong_login");
//        signInRequestDto.setPassword("wrong_password");
//        return signInRequestDto;
//    }
//
//    protected Session createValidSession() {
//        User user = createValidUser();
//        return sessionService.createSession(user);
//    }
}
