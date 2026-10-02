package com.github.petrovyegor.cloudfilestorage.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)//какой GeneratedValue выбирать можно посмотреть в шпоргалке в обсидиане
    @Column(name = "id")
    private UUID id;

    @Column(name = "username", unique = true, nullable = false, length = 30)
    private String username;

    @Column(name = "password", nullable = false, length = 60)
    private String password;

    public User(String login) {
        this.username = login;
    }
}
