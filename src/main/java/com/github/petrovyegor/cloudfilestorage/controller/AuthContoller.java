package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.model.User;
import com.github.petrovyegor.cloudfilestorage.service.RegistrationService;
import com.github.petrovyegor.cloudfilestorage.util.UserValidator;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController//Контроллер, возвращающий данные (JSON), а не view
@RequestMapping("api/auth")
public class AuthContoller {
    private final UserValidator userValidator;
    private final RegistrationService registrationService;

    @Autowired
    public AuthContoller(UserValidator userValidator, RegistrationService registrationService) {
        this.userValidator = userValidator;
        this.registrationService = registrationService;
    }

    @GetMapping("/login")
    public String loginPage(){
        return "auth/login";
    }

    @GetMapping("/registration")
    public String registrationPage(@ModelAttribute("user") User user){
        return "auth/registration";
    }

    @PostMapping("/registration")
    public String performRegistration(@ModelAttribute("user") @Valid User user,
                                      BindingResult bindingResult){
        userValidator.validate(user, bindingResult);
        if (bindingResult.hasErrors()){
            return "/auth/registration";
        }
        registrationService.register(user);
        return "redirect:/auth/login";
    }
}