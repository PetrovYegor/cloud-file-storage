package com.github.petrovyegor.cloudfilestorage.service;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignInRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpResponseDto;
import com.github.petrovyegor.cloudfilestorage.mapper.SignUpResponseMapper;
import com.github.petrovyegor.cloudfilestorage.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthService {
    private final UserService userService;
    private final SignUpResponseMapper signUpResponseMapper;
    private final AuthenticationManager authenticationManager;

    public Authentication signIn(SignInRequestDto signInRequestDto) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(signInRequestDto.getUsername(), signInRequestDto.getPassword());
        return authenticationManager.authenticate(authToken);
    }

    public SignUpResponseDto signUp(SignUpRequestDto signUpRequestDto) {
        User user = userService.createUser(signUpRequestDto);
        return signUpResponseMapper.toDto(user);
    }

    //проверка, что запрос аутентифицированного пользователя, используется при логауте
    public boolean isAuthenticated(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        //есть объект Authentication, у него флаг isAuthenticated, а также запрос был не анонимный
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }
}
