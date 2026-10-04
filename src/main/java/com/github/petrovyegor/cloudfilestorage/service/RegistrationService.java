package com.github.petrovyegor.cloudfilestorage.service;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpResponseDto;
import com.github.petrovyegor.cloudfilestorage.model.User;
import com.github.petrovyegor.cloudfilestorage.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncodder;

    @Autowired
    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncodder) {
        this.userRepository = userRepository;
        this.passwordEncodder = passwordEncodder;
    }

    @Transactional
    public SignUpResponseDto register(SignUpRequestDto signUpRequestDto) {
        try {
            //TODO проверка, что если пользователь по логину существует, то бросать кастомный UserNameAlreadyExistsException
            //TODO добавить конвертер signUpRequestDto в User
            //TODO добавить конвертер User в signUpResponseDto
            User user = new User();
            user.setUsername(signUpRequestDto.getUsername());
            user.setPassword(passwordEncodder.encode(signUpRequestDto.getPassword()));
            User savedUser =  userRepository.save(user);

            return new SignUpResponseDto(savedUser.getUsername());
        } catch (Exception e){
            System.out.println(e);
        }
        throw new RuntimeException();
    }
}
