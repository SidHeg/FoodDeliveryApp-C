package edu.classproject.user;

import java.util.List;

public interface UserService {
    User registerCustomer(String name, String email);

    User registerUser(String name, String email, UserRole role);

    User getUser(String userId);

    List<User> getAllUsers();

    List<User> getUsersByRole(UserRole role);

    User updateProfile(String userId, String name, String email);

    User suspendUser(String userId);

    User reactivateUser(String userId);
}
