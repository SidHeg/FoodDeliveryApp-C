package edu.classproject.user;

import edu.classproject.common.IdGenerator;

import java.util.List;

public class DefaultUserService implements UserService {
    private final UserRepository userRepository;

    public DefaultUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User registerCustomer(String name, String email) {
        return registerUser(name, email, UserRole.CUSTOMER);
    }

    @Override
    public User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User registerUser(String name, String email, UserRole role) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }

        String normalizedEmail = email.trim();
        userRepository.findByEmail(normalizedEmail)
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Email already exists: " + normalizedEmail);
                });

        User user = new User(IdGenerator.nextId("USR"), name.trim(), normalizedEmail, role);
        userRepository.save(user);
        return user;
    }
}
