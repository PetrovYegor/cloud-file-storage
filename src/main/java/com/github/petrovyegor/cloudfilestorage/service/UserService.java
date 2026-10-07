package com.github.petrovyegor.cloudfilestorage.service;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpResponseDto;
import com.github.petrovyegor.cloudfilestorage.exception.UserNameAlreadyExistsException;
import com.github.petrovyegor.cloudfilestorage.mapper.SignUpResponseMapper;
import com.github.petrovyegor.cloudfilestorage.mapper.UserMapper;
import com.github.petrovyegor.cloudfilestorage.model.User;
import com.github.petrovyegor.cloudfilestorage.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public User createUser(SignUpRequestDto signUpRequestDto) {
        String username = signUpRequestDto.getUsername();
        try {
            if (isUserExists(username)) {
                log.warn("Registration attempt with an existing username: {}", username);
                throw new UserNameAlreadyExistsException("Username '%s' already exists".formatted(username));
            }
            return userRepository.save(userMapper.toEntity(signUpRequestDto));
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException) {
                log.warn("Race condition: user already added concurrently");
            }
            throw new UserNameAlreadyExistsException("Username '%s' already exists".formatted(username));
        }
    }

    private boolean isUserExists(String username) {
        return userRepository.findByUsername(username).isPresent();
    }
}