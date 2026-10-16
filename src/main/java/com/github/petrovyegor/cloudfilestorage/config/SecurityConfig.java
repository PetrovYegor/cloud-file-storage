package com.github.petrovyegor.cloudfilestorage.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.session.jdbc.config.annotation.web.http.EnableJdbcHttpSession;

@Configuration//в курсе Наиля не было этой аннотации, но было наследование от класса. родитель содержал @Configuration
@EnableJdbcHttpSession//Без этой аннотации спринг не перехватывал создание сессий, не сохранял их в БД, они сохранялись в памяти томката, кука была JSESSIONID. EnableJdbcHttpSession создаёт бин springSessionRepositoryFilter, который подменяет стандартную HttpSession на JDBC-реализацию. После этого saveContext() начнёт писать в SPRING_SESSION, а cookie изменится с JSESSIONID на SESSION.
@EnableWebSecurity//Благодаря аннотации спринг понимает, что это конфигурационный класс для СС
public class SecurityConfig {//Главный класс по настройке секьюрити. Настройка аутентификации, авторизации
//    private final UserDetailsServiceImpl userDetailsServiceImpl;
//
//    @Autowired
//    public SecurityConfig(UserDetailsServiceImpl userDetailsServiceImpl) {
//        this.userDetailsServiceImpl = userDetailsServiceImpl;
//    }

    //Ключевое отличие от курса Наиля: не настраивем formLogin() для перехвата HTML-формы. Логин теперь — обычный REST-endpoint, который вручную вызывает AuthenticationManager.
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())//выклюячаем csrf, чтобы не реализовывать отправку и обработку csrf токена с вьюх
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/error").permitAll()
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)  // сессии создаются при логине
                )
                // Обработчики ошибок авторизации
                .exceptionHandling(ex -> ex
                        // 401 — не аутентифицирован
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType("application/json");
                            response.setStatus(401);
                            response.getWriter().write("{\"message\": \"Unauthorized\"}");
                        })

                        // 403 — нет прав доступа
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setContentType("application/json");
                            response.setStatus(403);
                            response.getWriter().write("{\"message\": \"Access Denied\"}");
                        }));
                //закомментил этот блок, т.к. сделал обработку логаута в контроллере
//                .logout(logout -> logout
//                        .logoutUrl("/api/auth/sign-out")//УРЛ для пост метода
//                        .logoutSuccessHandler((request, response, authentication) -> {
//                                    response.setStatus(HttpServletResponse.SC_NO_CONTENT);
//                                }
//                        )
//                        //.logoutSuccessUrl("/api/auth/sign-in")//куда перенаправлять после логаута
//                        //.logoutSuccessUrl("/error")//куда перенаправлять после логаута
//                        .invalidateHttpSession(true)//инвалидировать сессию
//                        .deleteCookies("SESSION")//удалить cookie сессии
//                );
        /*
Что произойдёт при POST /api/auth/sign-out
Spring Security автоматически выполнит:
Инвалидацию HTTP-сессии — SecurityContextLogoutHandler уничтожит сессию, и Spring Session JDBC удалит запись из SPRING_SESSION .
Очистку SecurityContext — контекст станет пустым .
Удаление cookie — deleteCookies("SESSION") уберёт куку с именем SESSION (именно так называется cookie в Spring Session JDBC
        * */
        return http.build();
    }


    @Bean
    public PasswordEncoder getPasswordEncoder() {
        return new BCryptPasswordEncoder();//Указываем шифрование, которое использует СС когда получает данные с фронта
    }

    @Bean//почему подключаем такой бин пометил себе в обсидиане в "Конфиг Спринг Секьюрити"
    //настраиваем какой UserDetailsService использовать.
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean//Бин нужен для сохранения секьюрити контекста в сессию, используется в Auth контроллере
    public SecurityContextRepository securityContextRepository(){
        return new HttpSessionSecurityContextRepository();
    }
}
