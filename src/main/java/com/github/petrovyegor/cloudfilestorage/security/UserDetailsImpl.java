package com.github.petrovyegor.cloudfilestorage.security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

//методы из этого класса будут доступны у объекта Authentication, который получаем из ecurityContextHolder.getContext().getAuthentication()
public class UserDetailsImpl implements UserDetails {//обёртка над сущностью, которая имеет методы получения логина, пароля и самой сущности. Обязательно имплементирвоать интерфейс СС и методы
    private final UUID id;//TODO потенциально лишнее поле, можно удалить потом. Кроме онструктора нигде не используется
    private final String username;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(UUID id, String username, String password, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.authorities = authorities;
    }

//    public UserDetailsImpl(String username, String password, Collection<? extends GrantedAuthority> authorities) {
//        this.username = username;
//        this.password = password;
//        this.authorities = authorities;
//    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    public UUID getId() {
        return id;
    }
}
