package edu.classproject.user;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    void save(User user);

    Optional<User> findById(String userId);

    List<User> findAll();

    List<User> findByRole(UserRole role);

    Optional<User> findByEmail(String email);
}

