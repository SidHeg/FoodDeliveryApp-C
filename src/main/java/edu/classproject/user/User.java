package edu.classproject.user;

import java.util.Objects;

public class User {
    private final String userId;
    private final String name;
    private final String email;
    private final UserRole role;
    private final UserStatus status;

    public User(String userId, String name, String email, UserRole role) {
        this(userId, name, email, role, UserStatus.ACTIVE);
    }

    public User(String userId, String name, String email, UserRole role, UserStatus status) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public String userId() {
        return userId;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public UserRole role() {
        return role;
    }

    public UserStatus status() {
        return status;
    }

    public User withProfile(String newName, String newEmail) {
        return new User(userId, newName, newEmail, role, status);
    }

    public User withStatus(UserStatus newStatus) {
        return new User(userId, name, email, role, newStatus);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
}
