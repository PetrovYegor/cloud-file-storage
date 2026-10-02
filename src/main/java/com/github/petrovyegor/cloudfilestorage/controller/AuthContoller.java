package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpRequestDto;
import com.github.petrovyegor.cloudfilestorage.dto.auth.SignUpResponseDto;
import com.github.petrovyegor.cloudfilestorage.model.User;
import com.github.petrovyegor.cloudfilestorage.service.RegistrationService;
import com.github.petrovyegor.cloudfilestorage.util.UserValidator;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController//Контроллер, возвращающий данные (JSON), а не view
@RequestMapping("api/auth")//Базовый путь для всего контроллера
public class AuthContoller {
    private final UserValidator userValidator;
    private final RegistrationService registrationService;

    @Autowired
    public AuthContoller(UserValidator userValidator, RegistrationService registrationService) {
        this.userValidator = userValidator;
        this.registrationService = registrationService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

//    @GetMapping("/registration")
//    public String registrationPage(@ModelAttribute("user") User user) {
//        return "auth/registration";
//    }
//
//    @PostMapping("/registration")
//    public String performRegistration(@ModelAttribute("user") @Valid User user,
//                                      BindingResult bindingResult) {
//        userValidator.validate(user, bindingResult);
//        if (bindingResult.hasErrors()) {
//            return "/auth/registration";
//        }
//        registrationService.register(user);
//        return "redirect:/auth/login";
//    }

    @PostMapping("/sign-up")
    //@Valid	Запускает валидацию (@NotBlank, @Size и т.д.)
    //@RequestBody Превращает JSON-тело запроса в Java-объект
    //@ResponseStatus Задаёт HTTP-статус по умолчанию для метода
    public ResponseEntity<SignUpResponseDto> processSignUp(@Valid @RequestBody SignUpRequestDto signUpRequestDto){
            //, BindingResult bindingResult, HttpServletResponse response) {
        return ResponseEntity.ok(registrationService.register(signUpRequestDto));
        /*if (bindingResult.hasErrors()) {
            return "sign-up";
        }

        if (!signUpRequestDto.getPassword().equals(signUpRequestDto.getRepeatedPassword())) {
            bindingResult.rejectValue("repeatedPassword", "repeatedPassword", "Passwords do not match");
            return "sign-up";
        }
        try {
            Session session = authService.signUp(signUpRequestDto);
            CookieUtil.setSessionIdCookie(response, session.getId().toString());
            return "redirect:/home";
        } catch (LoginAlreadyExistsException e) {
            bindingResult.rejectValue("login", "login", e.getMessage());
            return "sign-up";
        }*/
    }
}