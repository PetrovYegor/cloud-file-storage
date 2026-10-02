package com.github.petrovyegor.cloudfilestorage.util;

import com.github.petrovyegor.cloudfilestorage.model.User;
import com.github.petrovyegor.cloudfilestorage.service.UserDetailsServiceImpl;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class UserValidator implements Validator {//для валидации данных в контроллере
    private final UserDetailsServiceImpl userDetailsServiceImpl;

    public UserValidator(UserDetailsServiceImpl userDetailsServiceImpl) {
        this.userDetailsServiceImpl = userDetailsServiceImpl;
    }

    @Override
    public boolean supports(Class<?> clazz) {
        return User.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        User user = (User) target;

        try {
            userDetailsServiceImpl.loadUserByUsername(user.getUsername());
        } catch (UsernameNotFoundException ex){
            return; //всё ок, пользователь не найден
        }
        errors.rejectValue("username","", "Человек с таким именем уже существует");

    }
}
