package com.github.petrovyegor.cloudfilestorage.service;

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
    public void register(User user) {
        user.setPassword(passwordEncodder.encode(user.getPassword()));
        userRepository.save(user);
    }
}
