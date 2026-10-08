package com.github.petrovyegor.cloudfilestorage.repository;

import com.github.petrovyegor.cloudfilestorage.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {//тип сущности и тип её ид
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
