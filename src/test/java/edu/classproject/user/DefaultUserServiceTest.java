package edu.classproject.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultUserServiceTest {
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new DefaultUserService(new InMemoryUserRepository());
    }

    @Test
    void registerUser_shouldSetActiveStatusByDefault() {
        User user = userService.registerCustomer("Alice", "alice@example.com");

        assertEquals(UserStatus.ACTIVE, user.status());
    }

    @Test
    void suspendAndReactivate_shouldUpdateUserStatus() {
        User user = userService.registerCustomer("Bob", "bob@example.com");

        User suspended = userService.suspendUser(user.userId());
        assertEquals(UserStatus.SUSPENDED, suspended.status());

        User reactivated = userService.reactivateUser(user.userId());
        assertEquals(UserStatus.ACTIVE, reactivated.status());
    }

    @Test
    void updateProfile_shouldChangeNameAndEmail() {
        User user = userService.registerCustomer("Carol", "carol@old.com");

        User updated = userService.updateProfile(user.userId(), "Carolyn", "carol@new.com");

        assertEquals("Carolyn", updated.name());
        assertEquals("carol@new.com", updated.email());
    }

    @Test
    void updateProfile_shouldRejectDuplicateEmail() {
        User first = userService.registerCustomer("Dan", "dan@example.com");
        userService.registerCustomer("Eve", "eve@example.com");

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateProfile(first.userId(), "Dan", "eve@example.com"));
    }

    @Test
    void getUsersByRole_shouldReturnOnlyMatchingRole() {
        userService.registerUser("Admin 1", "admin1@example.com", UserRole.ADMIN);
        userService.registerUser("Driver 1", "driver1@example.com", UserRole.DRIVER);
        userService.registerUser("Admin 2", "admin2@example.com", UserRole.ADMIN);

        List<User> admins = userService.getUsersByRole(UserRole.ADMIN);

        assertEquals(2, admins.size());
        assertEquals(true, admins.stream().allMatch(user -> user.role() == UserRole.ADMIN));
    }
}
