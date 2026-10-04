package com.github.petrovyegor.cloudfilestorage.config;

import com.github.petrovyegor.cloudfilestorage.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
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

@Configuration//в курсе Наиля не было этой аннотации, но было наследование от класса. родитель содержал @Configuration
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
                );

        return http.build();
    }

    /* конфиг ниже был для контроллера и вьюх, а сейчас рест, поэтому не подходит
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Конфигурируем сам Spring Security
        // Конфигурируем авторизацию
        http
                .csrf(csrf -> csrf.disable())//выклюячаем csrf, чтобы не реализовывать отправку и обработку csrf токена с вьюх
                .authorizeHttpRequests(auth -> auth//помечаем, кому доступны адреса, если не авторизован
                        .requestMatchers("/auth/login", "/auth/registration" , "/error").permitAll()  //на какие адреса могут заходить все
                        .anyRequest().authenticated()// остальные адреса должны быть аутентифицированы
                )
                .formLogin(form -> form//настраиваем кастомную форму логина
                        .loginPage("/auth/login")//путь до формы
                        .loginProcessingUrl("/process_login")//адрес, куда посылаются креденшенелы с формы входа
                        .defaultSuccessUrl("/hello", true)//на какой адрес переправлять после успешного входа
                        .failureUrl("/auth/login?error")//куда перенаправлять в случае ошибки
                )
                .logout(logout -> logout//настройка логаута
                        .logoutUrl("/logout")//на какой адрес отправляется запрос при логауте
                        .logoutSuccessUrl("/auth/login")//на какую форму перенапрвлять в случае успешного логаута
                );

        return http.build();// обязательно вернуть билд
    } */

    //в старом СС код был такой, но теперь наследования нет, методы поменялись, теперь код такой, как изображено выше

    /*@Override
    protected void configure(HttpSecurity http) throws Exception {
        // Конфигурируем сам Spring Security
        // Конфигурируем авторизацию
        http.csrf().disable
                .authorizeRequests()
                .antMatchers("/auth/login", "/error").permitAll()
                .anyRequest().authenticated
                .and
                .formLogin().loginPage("/auth/login")
                .loginProcessingUrl("/process_login")
                .defaultSuccessUrl("/hello", true)
                .failureUrl("/auth/login?error");
    }*/

    @Bean
    public PasswordEncoder getPasswordEncoder() {
        return new BCryptPasswordEncoder();//Указываем шифрование, которое использует СС когда получает данные с фронта
    }

    @Bean//почему подключаем такой бин пометил себе в обсидиане в "Конфиг Спринг Секьюрити"
    //настраиваем какой UserDetailsService использовать.
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
