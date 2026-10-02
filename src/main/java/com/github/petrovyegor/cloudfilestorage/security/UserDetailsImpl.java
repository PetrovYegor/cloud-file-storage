package com.github.petrovyegor.cloudfilestorage.security;

import com.github.petrovyegor.cloudfilestorage.model.User;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserDetailsImpl implements UserDetails {//обёртка над сущностью, которая имеет методы получения логина, пароля и самой сущности. Обязательно имплементирвоать интерфейс СС и методы
    private final User user;

    public UserDetailsImpl(User user){
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return this.user.getPassword();
    }

    @Override
    public String getUsername() {
        return this.user.getUsername();
    }

    public User getUser(){
        return this.user;
    }
}
