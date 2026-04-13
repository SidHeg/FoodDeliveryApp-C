package edu.classproject.user;

import edu.classproject.common.IdGenerator;

import java.util.List;
import java.util.Locale;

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
    public List<User> getUsersByRole(UserRole role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }
        return userRepository.findByRole(role);
    }

    @Override
    public User updateProfile(String userId, String name, String email) {
        User existing = getUser(userId);
        String normalizedName = validateAndNormalizeName(name);
        String normalizedEmail = validateAndNormalizeEmail(email);

        userRepository.findByEmail(normalizedEmail)
                .filter(found -> !found.userId().equals(existing.userId()))
                .ifPresent(found -> {
                    throw new IllegalArgumentException("Email already exists: " + normalizedEmail);
                });

        User updated = existing.withProfile(normalizedName, normalizedEmail);
        userRepository.save(updated);
        return updated;
    }

    @Override
    public User suspendUser(String userId) {
        User existing = getUser(userId);
        User updated = existing.withStatus(UserStatus.SUSPENDED);
        userRepository.save(updated);
        return updated;
    }

    @Override
    public User reactivateUser(String userId) {
        User existing = getUser(userId);
        User updated = existing.withStatus(UserStatus.ACTIVE);
        userRepository.save(updated);
        return updated;
    }

    @Override
    public User registerUser(String name, String email, UserRole role) {
        String normalizedName = validateAndNormalizeName(name);
        String normalizedEmail = validateAndNormalizeEmail(email);
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }

        userRepository.findByEmail(normalizedEmail)
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Email already exists: " + normalizedEmail);
                });

        User user = new User(IdGenerator.nextId("USR"), normalizedName, normalizedEmail, role, UserStatus.ACTIVE);
        userRepository.save(user);
        return user;
    }

    private String validateAndNormalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        return name.trim();
    }

    private String validateAndNormalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
